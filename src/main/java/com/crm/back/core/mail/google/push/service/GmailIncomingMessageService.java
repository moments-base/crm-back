package com.crm.back.core.mail.google.push.service;

import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.core.mail.google.push.service.client.GmailMessageClient.ReceivedMessage;
import com.crm.back.core.mail.google.send.service.CustomerReplyPromotionService;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.entity.mail.GmailMessageDirection;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.mail.GmailMessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GmailIncomingMessageService {

    private static final Pattern EMAIL_ADDRESS = Pattern.compile(
            "[A-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Z0-9](?:[A-Z0-9-]{0,61}[A-Z0-9])?"
                    + "(?:\\.[A-Z0-9](?:[A-Z0-9-]{0,61}[A-Z0-9])?)+",
            Pattern.CASE_INSENSITIVE
    );

    private final GmailMessageRepository messageRepository;
    private final CustomerReplyPromotionService customerReplyPromotionService;

    @Transactional
    public boolean save(TeamMember teamMember, ReceivedMessage message) {
        UUID teamMemberId = teamMember.getId();
        String senderEmail = senderEmail(message.from());
        Customer customer = customerReplyPromotionService
                .findRegisteredCustomer(teamMember.getTeam(), senderEmail)
                .orElse(null);
        if (customer == null) {
            return false;
        }

        GmailMessage threadRoot = findThreadRoot(teamMemberId, message.threadId());
        promoteCustomerForReply(teamMember, threadRoot, senderEmail, senderName(message.from()));

        if (messageRepository.findByTeamMemberIdAndGmailMessageIdAndDeletedFalse(
                teamMemberId,
                message.messageId()
        ).isPresent()) {
            return false;
        }

        Integer replyOrder = threadRoot == null
                ? null
                : nextReplyOrder(teamMemberId, message.threadId());

        messageRepository.save(GmailMessage.builder()
                .id(UUID.randomUUID())
                .team(teamMember.getTeam())
                .teamMember(teamMember)
                .customer(customer)
                .gmailMessageId(message.messageId())
                .threadId(message.threadId())
                .threadRoot(threadRoot)
                .replyOrder(replyOrder)
                .direction(GmailMessageDirection.INCOMING)
                .senderEmail(senderEmail)
                .toRecipients(recipients(message.to()))
                .ccRecipients(recipients(message.cc()))
                .bccRecipients(recipients(message.bcc()))
                .subject(valueOrEmpty(message.subject()))
                .body(valueOrEmpty(message.body()))
                .html(message.html())
                .messageIdHeader(message.messageIdHeader())
                .inReplyToHeader(message.inReplyToHeader())
                .sentAt(message.sentAt())
                .build());
        return true;
    }

    private void promoteCustomerForReply(
            TeamMember teamMember,
            GmailMessage threadRoot,
            String senderEmail,
            String senderName
    ) {
        if (threadRoot == null
                || threadRoot.getDirection() != GmailMessageDirection.OUTGOING
                || senderEmail.isBlank()) {
            return;
        }

        customerReplyPromotionService.promote(
                teamMember.getTeam(),
                senderEmail,
                senderName
        );
    }

    private GmailMessage findThreadRoot(UUID teamMemberId, String threadId) {
        if (threadId == null || threadId.isBlank()) {
            return null;
        }
        return messageRepository
                .findByTeamMemberIdAndThreadIdAndThreadRootIsNullAndDeletedFalse(
                        teamMemberId,
                        threadId
                )
                .orElse(null);
    }

    private int nextReplyOrder(UUID teamMemberId, String threadId) {
        return messageRepository
                .findAllByTeamMemberIdAndThreadIdAndDeletedFalse(teamMemberId, threadId)
                .stream()
                .map(GmailMessage::getReplyOrder)
                .filter(java.util.Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }

    private String senderEmail(String from) {
        List<String> addresses = emailAddresses(from);
        return addresses.isEmpty() ? valueOrEmpty(from) : addresses.getFirst();
    }

    private String senderName(String from) {
        if (from == null || from.isBlank()) {
            return null;
        }

        Matcher matcher = EMAIL_ADDRESS.matcher(from);
        if (!matcher.find()) {
            return null;
        }

        String name = from.substring(0, matcher.start()).trim();
        if (name.endsWith("<")) {
            name = name.substring(0, name.length() - 1).trim();
        }
        if (name.length() >= 2 && name.startsWith("\"") && name.endsWith("\"")) {
            name = name.substring(1, name.length() - 1).trim();
        }
        return name.isBlank() ? null : name;
    }

    private String recipients(String header) {
        return String.join("\n", emailAddresses(header));
    }

    private List<String> emailAddresses(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        Matcher matcher = EMAIL_ADDRESS.matcher(value);
        java.util.ArrayList<String> addresses = new java.util.ArrayList<>();
        while (matcher.find()) {
            addresses.add(matcher.group());
        }
        return List.copyOf(addresses);
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
