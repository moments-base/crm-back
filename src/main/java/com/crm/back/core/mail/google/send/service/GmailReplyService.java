package com.crm.back.core.mail.google.send.service;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.auth.service.GmailTeamMemberService;
import com.crm.back.core.mail.google.GmailQuotedMessageTrimmer;
import com.crm.back.core.mail.google.send.service.client.GmailSendClient;
import com.crm.back.core.mail.google.send.service.client.GmailSendClient.SentMessage;
import com.crm.back.core.mail.google.send.service.client.GmailThreadClient;
import com.crm.back.core.mail.google.send.service.client.GmailThreadClient.Header;
import com.crm.back.core.mail.google.send.service.client.GmailThreadClient.MessagePart;
import com.crm.back.core.mail.google.send.service.client.GmailThreadClient.MessagePayload;
import com.crm.back.core.mail.google.send.service.client.GmailThreadClient.ThreadPayload;
import com.crm.back.core.mail.google.send.controller.dto.GmailConversationResponse;
import com.crm.back.core.mail.google.send.controller.dto.GmailConversationResponse.Direction;
import com.crm.back.core.mail.google.send.controller.dto.GmailReplySendRequest;
import com.crm.back.core.mail.google.send.controller.dto.GmailReplySendResponse;
import com.crm.back.core.mail.google.send.service.mime.GmailMimeMessageFactory;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.entity.mail.GmailMessageDirection;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.mail.GmailMessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GmailReplyService {

    private static final Pattern EMAIL_ADDRESS = Pattern.compile(
            "[A-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Z0-9](?:[A-Z0-9-]{0,61}[A-Z0-9])?"
                    + "(?:\\.[A-Z0-9](?:[A-Z0-9-]{0,61}[A-Z0-9])?)+",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern CHARSET = Pattern.compile(
            "charset\\s*=\\s*[\\\"']?([^;\\\"'\\s]+)",
            Pattern.CASE_INSENSITIVE
    );

    private final GmailMessageRepository messageRepository;
    private final GmailAccessTokenService accessTokenService;
    private final GmailTeamMemberService teamMemberService;
    private final GmailThreadClient threadClient;
    private final GmailSendClient sendClient;
    private final GmailMimeMessageFactory mimeMessageFactory;
    private final CustomerReplyPromotionService customerReplyPromotionService;
    private final GmailDailySendLimitService dailySendLimitService;

    @Transactional
    public GmailConversationResponse getConversation(UUID teamId, UUID memberId, UUID messageId) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        GmailMessage sentMessage = findMessage(teamMember.getId(), messageId);
        if (!hasThread(sentMessage)) {
            return storedConversation(sentMessage, storedMessages(sentMessage), List.of());
        }

        AccessCredential credential = accessTokenService.getValidCredential(teamMember.getId());
        ThreadPayload thread = threadClient.getThread(credential.accessToken(), sentMessage.getThreadId());
        synchronizeThread(thread, sentMessage, credential.email());
        List<GmailMessage> storedMessages = storedMessages(sentMessage);
        List<GmailConversationResponse.Message> liveMessages = thread.messages() == null
                ? List.of()
                : thread.messages().stream()
                        .map(message -> conversationMessage(message, sentMessage, credential.email()))
                        .sorted(Comparator.comparing(
                                GmailConversationResponse.Message::sentAt,
                                Comparator.nullsLast(Comparator.naturalOrder())
                        ))
                        .toList();
        return storedConversation(sentMessage, storedMessages, liveMessages);
    }

    @Transactional
    public List<GmailReplySendResponse> sendReply(
            UUID teamId,
            UUID memberId,
            UUID messageId,
            GmailReplySendRequest request
    ) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        GmailMessage sentMessage = findMessage(teamMember.getId(), messageId);
        if (!hasThread(sentMessage)) {
            throw new IllegalArgumentException("Gmail 스레드 ID가 없어 답장을 보낼 수 없습니다.");
        }

        AccessCredential credential = accessTokenService.getValidCredential(teamMember.getId());
        ThreadPayload thread = threadClient.getThread(credential.accessToken(), sentMessage.getThreadId());
        synchronizeThread(thread, sentMessage, credential.email());
        MessagePayload target = replyTarget(thread, sentMessage, credential.email());
        ReplyRecipients recipients = replyRecipients(target, sentMessage, credential.email(), request.replyAll());
        if (recipients.to().isEmpty()) {
            throw new IllegalArgumentException("답장을 받을 이메일 주소를 찾을 수 없습니다.");
        }

        String targetMessageId = target == null ? "" : header(target.payload(), "Message-ID");
        String references = target == null ? "" : header(target.payload(), "References");
        String subject = replySubject(target == null
                ? sentMessage.getSubject()
                : header(target.payload(), "Subject"));
        Set<String> individualRecipients = new LinkedHashSet<>(recipients.to());
        individualRecipients.addAll(recipients.cc());
        dailySendLimitService.validate(teamMember.getId(), individualRecipients.size());

        List<GmailReplySendResponse> responses = new ArrayList<>();
        for (String recipient : individualRecipients) {
            String rawMessage = mimeMessageFactory.createReply(
                    credential.email(),
                    recipient,
                    subject,
                    request.body(),
                    request.html(),
                    targetMessageId,
                    appendReference(references, targetMessageId)
            );
            SentMessage sent = sendClient.sendMessage(
                    credential.accessToken(),
                    rawMessage,
                    sentMessage.getThreadId()
            );
            recordOutgoingReply(
                    sentMessage,
                    credential.email(),
                    sent,
                    new ReplyRecipients(List.of(recipient), List.of()),
                    subject,
                    request,
                    targetMessageId
            );
            responses.add(GmailReplySendResponse.builder()
                    .messageId(messageId)
                    .recipientEmail(recipient)
                    .googleMessageId(sent.id())
                    .threadId(sent.threadId() == null ? sentMessage.getThreadId() : sent.threadId())
                    .labelIds(sent.labelIds())
                    .build());
        }
        return List.copyOf(responses);
    }

    private void synchronizeThread(
            ThreadPayload thread,
            GmailMessage rootMessage,
            String connectedEmail
    ) {
        if (thread.messages() == null) {
            return;
        }
        int replyOrder = 0;
        for (MessagePayload message : thread.messages()) {
            if (message.id() == null || message.id().isBlank()) {
                continue;
            }
            Integer currentOrder = rootMessage.getGmailMessageId().equals(message.id())
                    ? null
                    : ++replyOrder;
            synchronizeMessage(rootMessage, connectedEmail, message, currentOrder);
        }
    }

    private void synchronizeMessage(
            GmailMessage rootMessage,
            String connectedEmail,
            MessagePayload message,
            Integer replyOrder
    ) {
        String from = header(message.payload(), "From");
        GmailMessageDirection direction = isOutgoing(
                message,
                from,
                connectedEmail,
                rootMessage.getSenderEmail()
        ) ? GmailMessageDirection.OUTGOING : GmailMessageDirection.INCOMING;
        String senderEmail = senderEmail(from);
        Customer customer = direction == GmailMessageDirection.INCOMING
                ? customerReplyPromotionService
                        .findRegisteredCustomer(rootMessage.getTeam(), senderEmail)
                        .orElse(null)
                : rootMessage.getCustomer();
        if (direction == GmailMessageDirection.INCOMING && customer == null) {
            return;
        }
        if (direction == GmailMessageDirection.INCOMING) {
            customerReplyPromotionService.promote(
                    rootMessage.getTeam(),
                    senderEmail,
                    senderName(from)
            );
        }
        DecodedBody decodedBody = decodeBody(message.payload());
        String messageIdHeader = header(message.payload(), "Message-ID");
        String inReplyToHeader = header(message.payload(), "In-Reply-To");
        LocalDateTime sentAt = receivedAt(message.internalDate());
        if (replyOrder == null) {
            rootMessage.synchronizeRemoteMetadata(
                    null,
                    null,
                    messageIdHeader,
                    inReplyToHeader,
                    sentAt
            );
            return;
        }

        GmailMessage threadRoot = rootMessage;
        messageRepository.findByTeamMemberIdAndGmailMessageIdAndDeletedFalse(
                        rootMessage.getTeamMember().getId(),
                        message.id()
                )
                .map(existing -> {
                    if (existing.getDirection() == GmailMessageDirection.OUTGOING) {
                        existing.synchronizeRemoteMetadata(
                                threadRoot,
                                replyOrder,
                                messageIdHeader,
                                inReplyToHeader,
                                sentAt
                        );
                        return existing;
                    }
                    existing.synchronize(
                            customer,
                            threadRoot,
                            replyOrder,
                            direction,
                            message.threadId(),
                            senderEmail,
                            serializeRecipients(emailAddresses(header(message.payload(), "To"))),
                            serializeRecipients(emailAddresses(header(message.payload(), "Cc"))),
                            header(message.payload(), "Subject"),
                            decodedBody.value(),
                            decodedBody.html(),
                            messageIdHeader,
                            inReplyToHeader,
                            sentAt
                    );
                    return existing;
                })
                .orElseGet(() -> {
                    GmailMessage synchronizedMessage = GmailMessage.builder()
                            .id(UUID.randomUUID())
                            .team(rootMessage.getTeam())
                            .teamMember(rootMessage.getTeamMember())
                            .customer(customer)
                            .gmailMessageId(message.id())
                            .threadId(message.threadId() == null
                                    ? rootMessage.getThreadId()
                                    : message.threadId())
                            .threadRoot(threadRoot)
                            .replyOrder(replyOrder)
                            .direction(direction)
                            .senderEmail(senderEmail)
                            .toRecipients(serializeRecipients(emailAddresses(header(message.payload(), "To"))))
                            .ccRecipients(serializeRecipients(emailAddresses(header(message.payload(), "Cc"))))
                            .bccRecipients("")
                            .subject(header(message.payload(), "Subject"))
                            .body(decodedBody.value())
                            .html(decodedBody.html())
                            .messageIdHeader(messageIdHeader)
                            .inReplyToHeader(inReplyToHeader)
                            .sentAt(sentAt)
                            .build();
                    messageRepository.save(synchronizedMessage);
                    return synchronizedMessage;
                });
    }

    private void recordOutgoingReply(
            GmailMessage rootMessage,
            String senderEmail,
            SentMessage sent,
            ReplyRecipients recipients,
            String subject,
            GmailReplySendRequest request,
            String inReplyToHeader
    ) {
        GmailMessage outgoing = GmailMessage.builder()
                .id(UUID.randomUUID())
                .team(rootMessage.getTeam())
                .teamMember(rootMessage.getTeamMember())
                .customer(rootMessage.getCustomer())
                .gmailMessageId(sent.id())
                .threadId(sent.threadId() == null ? rootMessage.getThreadId() : sent.threadId())
                .threadRoot(rootMessage)
                .replyOrder(nextReplyOrder(rootMessage))
                .direction(GmailMessageDirection.OUTGOING)
                .senderEmail(senderEmail)
                .toRecipients(serializeRecipients(recipients.to()))
                .ccRecipients(serializeRecipients(recipients.cc()))
                .bccRecipients("")
                .subject(subject)
                .body(request.body())
                .html(request.html())
                .inReplyToHeader(inReplyToHeader)
                .sentAt(LocalDateTime.now())
                .build();
        messageRepository.save(outgoing);
    }

    private GmailMessage findMessage(UUID teamMemberId, UUID messageId) {
        return messageRepository.findByIdAndTeamMemberIdAndDeletedFalse(
                        messageId,
                        teamMemberId
                )
                .orElseThrow(() -> new EntityNotFoundException("보낸 Gmail 메시지를 찾을 수 없습니다."));
    }

    private boolean hasThread(GmailMessage message) {
        return message.getThreadId() != null && !message.getThreadId().isBlank();
    }

    private List<GmailMessage> storedMessages(GmailMessage rootMessage) {
        if (!hasThread(rootMessage)) {
            return List.of(rootMessage);
        }
        return messageRepository
                .findAllByTeamMemberIdAndThreadIdAndDeletedFalse(
                        rootMessage.getTeamMember().getId(),
                        rootMessage.getThreadId()
                )
                .stream()
                .sorted(Comparator.comparingInt(message -> message.getReplyOrder() == null
                        ? 0
                        : message.getReplyOrder()))
                .toList();
    }

    private int nextReplyOrder(GmailMessage rootMessage) {
        return storedMessages(rootMessage).stream()
                .map(GmailMessage::getReplyOrder)
                .filter(java.util.Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }

    private GmailConversationResponse storedConversation(
            GmailMessage rootMessage,
            List<GmailMessage> storedMessages,
            List<GmailConversationResponse.Message> liveFallback
    ) {
        List<GmailConversationResponse.Message> messages = storedMessages.isEmpty()
                ? liveFallback
                : storedMessages.stream().map(this::storedConversationMessage).toList();
        if (messages.isEmpty()) {
            messages = List.of(localOriginal(rootMessage));
        }
        return GmailConversationResponse.builder()
                .messageId(rootMessage.getId())
                .threadId(rootMessage.getThreadId())
                .messages(messages)
                .build();
    }

    private GmailConversationResponse.Message storedConversationMessage(
            GmailMessage message
    ) {
        Direction direction = message.getDirection() == GmailMessageDirection.OUTGOING
                ? Direction.OUTGOING
                : Direction.INCOMING;
        return GmailConversationResponse.Message.builder()
                .id(message.getId())
                .threadRootMessageId(message.getThreadRoot() == null
                        ? null
                        : message.getThreadRoot().getId())
                .replyOrder(message.getReplyOrder())
                .googleMessageId(message.getGmailMessageId())
                .direction(direction)
                .from(message.getSenderEmail())
                .to(storedRecipients(message.getToRecipients()))
                .cc(storedRecipients(message.getCcRecipients()))
                .subject(message.getSubject())
                .sentAt(message.getSentAt())
                .body(message.getBody())
                .html(message.isHtml())
                .build();
    }

    private GmailConversationResponse.Message conversationMessage(
            MessagePayload message,
            GmailMessage sentMessage,
            String connectedEmail
    ) {
        String from = header(message.payload(), "From");
        DecodedBody decodedBody = decodeBody(message.payload());
        Direction direction = isOutgoing(message, from, connectedEmail, sentMessage.getSenderEmail())
                ? Direction.OUTGOING
                : Direction.INCOMING;
        return GmailConversationResponse.Message.builder()
                .googleMessageId(message.id())
                .direction(direction)
                .from(from)
                .to(emailAddresses(header(message.payload(), "To")))
                .cc(emailAddresses(header(message.payload(), "Cc")))
                .subject(header(message.payload(), "Subject"))
                .sentAt(receivedAt(message.internalDate()))
                .body(decodedBody.value())
                .html(decodedBody.html())
                .build();
    }

    private GmailConversationResponse.Message localOriginal(GmailMessage message) {
        return GmailConversationResponse.Message.builder()
                .id(message.getId())
                .googleMessageId(message.getGmailMessageId())
                .direction(Direction.OUTGOING)
                .from(message.getSenderEmail())
                .to(storedRecipients(message.getToRecipients()))
                .cc(storedRecipients(message.getCcRecipients()))
                .subject(message.getSubject())
                .sentAt(message.getCreatedAt())
                .body(message.getBody())
                .html(message.isHtml())
                .build();
    }

    private MessagePayload replyTarget(
            ThreadPayload thread,
            GmailMessage sentMessage,
            String connectedEmail
    ) {
        List<MessagePayload> messages = thread.messages() == null ? List.of() : thread.messages();
        for (int index = messages.size() - 1; index >= 0; index--) {
            MessagePayload message = messages.get(index);
            String from = header(message.payload(), "From");
            if (!isOutgoing(message, from, connectedEmail, sentMessage.getSenderEmail())) {
                return message;
            }
        }
        return messages.stream()
                .filter(message -> sentMessage.getGmailMessageId().equals(message.id()))
                .findFirst()
                .orElse(null);
    }

    private ReplyRecipients replyRecipients(
            MessagePayload target,
            GmailMessage sentMessage,
            String connectedEmail,
            boolean replyAll
    ) {
        if (target == null || isOutgoing(
                target,
                header(target.payload(), "From"),
                connectedEmail,
                sentMessage.getSenderEmail()
        )) {
            return new ReplyRecipients(
                    storedRecipients(sentMessage.getToRecipients()),
                    replyAll ? storedRecipients(sentMessage.getCcRecipients()) : List.of()
            );
        }

        List<String> primary = emailAddresses(firstNonBlank(
                header(target.payload(), "Reply-To"),
                header(target.payload(), "From")
        ));
        Set<String> to = new LinkedHashSet<>(withoutSelf(primary, connectedEmail));
        Set<String> cc = new LinkedHashSet<>();
        if (replyAll) {
            emailAddresses(header(target.payload(), "To")).stream()
                    .filter(address -> !sameEmail(address, connectedEmail))
                    .forEach(to::add);
            emailAddresses(header(target.payload(), "Cc")).stream()
                    .filter(address -> !sameEmail(address, connectedEmail))
                    .filter(address -> !containsEmail(to, address))
                    .forEach(cc::add);
        }
        return new ReplyRecipients(List.copyOf(to), List.copyOf(cc));
    }

    private List<String> withoutSelf(List<String> addresses, String connectedEmail) {
        return addresses.stream()
                .filter(address -> !sameEmail(address, connectedEmail))
                .toList();
    }

    private boolean containsEmail(Set<String> addresses, String expected) {
        return addresses.stream().anyMatch(address -> sameEmail(address, expected));
    }

    private boolean sameEmail(String first, String second) {
        return normalizeEmail(first).equals(normalizeEmail(second));
    }

    private String firstNonBlank(String first, String second) {
        return first == null || first.isBlank() ? second : first;
    }

    private String replySubject(String subject) {
        String value = subject == null ? "" : subject.trim();
        if (value.regionMatches(true, 0, "Re:", 0, 3)) {
            return value;
        }
        return "Re: " + value;
    }

    private String appendReference(String references, String messageId) {
        String current = references == null ? "" : references.trim();
        String id = messageId == null ? "" : messageId.trim();
        if (id.isBlank() || current.contains(id)) {
            return current;
        }
        return current.isBlank() ? id : current + " " + id;
    }

    private boolean isOutgoing(
            MessagePayload message,
            String from,
            String connectedEmail,
            String senderEmail
    ) {
        if (message.labelIds() != null && message.labelIds().contains("SENT")) {
            return true;
        }
        String fromEmail = normalizeEmail(from);
        return fromEmail.equals(normalizeEmail(connectedEmail))
                || fromEmail.equals(normalizeEmail(senderEmail));
    }

    private String normalizeEmail(String value) {
        List<String> addresses = emailAddresses(value);
        return (addresses.isEmpty() ? "" : addresses.getFirst()).toLowerCase(Locale.ROOT);
    }

    private String senderEmail(String fromHeader) {
        List<String> addresses = emailAddresses(fromHeader);
        return addresses.isEmpty() ? fromHeader : addresses.getFirst();
    }

    private String senderName(String fromHeader) {
        if (fromHeader == null || fromHeader.isBlank()) {
            return null;
        }
        Matcher matcher = EMAIL_ADDRESS.matcher(fromHeader);
        if (!matcher.find()) {
            return null;
        }
        String name = fromHeader.substring(0, matcher.start()).trim();
        if (name.endsWith("<")) {
            name = name.substring(0, name.length() - 1).trim();
        }
        if (name.length() >= 2 && name.startsWith("\"") && name.endsWith("\"")) {
            name = name.substring(1, name.length() - 1).trim();
        }
        return name.isBlank() ? null : name;
    }

    private List<String> emailAddresses(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        List<String> addresses = new ArrayList<>();
        Matcher matcher = EMAIL_ADDRESS.matcher(value);
        while (matcher.find()) {
            addresses.add(matcher.group());
        }
        return List.copyOf(addresses);
    }

    private List<String> storedRecipients(String recipients) {
        if (recipients == null || recipients.isBlank()) {
            return List.of();
        }
        return recipients.lines().filter(value -> !value.isBlank()).toList();
    }

    private String serializeRecipients(List<String> recipients) {
        if (recipients == null || recipients.isEmpty()) {
            return "";
        }
        return String.join("\n", recipients);
    }

    private String header(MessagePart payload, String name) {
        if (payload == null || payload.headers() == null) {
            return "";
        }
        return payload.headers().stream()
                .filter(value -> name.equalsIgnoreCase(value.name()))
                .map(Header::value)
                .findFirst()
                .orElse("");
    }

    private DecodedBody decodeBody(MessagePart payload) {
        MessagePart plainText = findBodyPart(payload, "text/plain");
        if (plainText != null) {
            return new DecodedBody(decodeData(plainText), false);
        }
        MessagePart html = findBodyPart(payload, "text/html");
        if (html != null) {
            return new DecodedBody(decodeData(html), true);
        }
        return new DecodedBody("", false);
    }

    private MessagePart findBodyPart(MessagePart part, String mimeType) {
        if (part == null) {
            return null;
        }
        if (mimeType.equalsIgnoreCase(part.mimeType())
                && (part.filename() == null || part.filename().isBlank())
                && part.body() != null
                && part.body().data() != null
                && !part.body().data().isBlank()) {
            return part;
        }
        if (part.parts() == null) {
            return null;
        }
        for (MessagePart child : part.parts()) {
            MessagePart found = findBodyPart(child, mimeType);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private String decodeData(MessagePart part) {
        byte[] decoded = Base64.getUrlDecoder().decode(part.body().data());
        return GmailQuotedMessageTrimmer.trim(new String(decoded, charset(part)));
    }

    private Charset charset(MessagePart part) {
        String contentType = header(part, "Content-Type");
        Matcher matcher = CHARSET.matcher(contentType);
        if (!matcher.find()) {
            return StandardCharsets.UTF_8;
        }
        try {
            return Charset.forName(matcher.group(1));
        } catch (IllegalArgumentException ignored) {
            return StandardCharsets.UTF_8;
        }
    }

    private LocalDateTime receivedAt(String internalDate) {
        if (internalDate == null || internalDate.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(Long.parseLong(internalDate)),
                    ZoneId.systemDefault()
            );
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private record DecodedBody(String value, boolean html) {
    }

    private record ReplyRecipients(List<String> to, List<String> cc) {
    }
}
