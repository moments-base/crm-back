package com.crm.back.core.mail.google.send.service;

import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.auth.service.GmailTeamMemberService;
import com.crm.back.core.mail.google.send.config.GmailReadReceiptProperties;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendRequest;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendRequest.GmailSendTo;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendResponse;
import com.crm.back.core.mail.google.send.service.client.GmailSendClient;
import com.crm.back.core.mail.google.send.service.client.GmailSendClient.SentMessage;
import com.crm.back.core.mail.google.send.service.mime.GmailMimeMessageFactory;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerFunnelStatus;
import com.crm.back.data.entity.mail.GmailBulkMessage;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.customer.CustomerRepository;
import com.crm.back.data.repository.mail.GmailBulkMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor 
public class GmailMessageService {

    private final CustomerRepository customerRepository;
    private final GmailBulkMessageRepository bulkMessageRepository;

    private final GmailAccessTokenService accessTokenService;
    private final GmailTeamMemberService teamMemberService;
    private final GmailSendClient googleClient;
    private final GmailReadReceiptProperties readReceiptProperties;
    private final GmailMessageRecordService messageRecordService;
    private final GmailMimeMessageFactory mimeMessageFactory;
    private final GmailDailySendLimitService dailySendLimitService;

    private void saveCustomer(
            Team team,
            GmailSendTo recipient
    ) {
        String customerEmail = recipient.to();
        String name = recipient.name();
        String customerName = name == null || name.isBlank()
                ? null
                : name.trim();
        boolean customerExist = customerRepository.existsByTeamAndEmailIgnoreCase(
                team,
                customerEmail
        );
        if (!customerExist) {
            Customer newCustomer = Customer.builder()
                    .team(team)
                    .email(customerEmail)
                    .name(customerName)
                    .funnelStatus(CustomerFunnelStatus.TEMPORARY)
                    .build();
            customerRepository.save(newCustomer);
        }
    }

    public GmailSendResponse send(UUID teamId, UUID memberId, GmailSendRequest dto) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        dailySendLimitService.validate(teamMember.getId(), dto.to().size());
        AccessCredential credential = accessTokenService.getValidCredential(teamMember.getId());
        GmailBulkMessage bulkMessage = createBulkMessage(teamMember, dto);
        List<GmailSendResponse.Message> sentMessages = new ArrayList<>();

        for (GmailSendTo to : dto.to()) {
            saveCustomer(teamMember.getTeam(), to);

            UUID messageId = UUID.randomUUID();
            String readReceiptUrl = readReceiptProperties.readReceiptUrl(messageId);
            String rawMessage = mimeMessageFactory.create(credential.email(), dto, to, readReceiptUrl);
            SentMessage sent = googleClient.sendMessage(credential.accessToken(), rawMessage);
            messageRecordService.recordSent(
                    messageId,
                    teamMember,
                    credential.email(),
                    dto,
                    to,
                    bulkMessage,
                    sent.id(),
                    sent.threadId()
            );
            sentMessages.add(GmailSendResponse.Message.builder()
                    .messageId(messageId)
                    .recipientEmail(to.to())
                    .googleMessageId(sent.id())
                    .threadId(sent.threadId())
                    .labelIds(sent.labelIds())
                    .build());
        }

        return GmailSendResponse.builder()
                .bulkMessageId(bulkMessage == null ? null : bulkMessage.getId())
                .messages(List.copyOf(sentMessages))
                .build();
    }

    private GmailBulkMessage createBulkMessage(TeamMember teamMember, GmailSendRequest dto) {
        if (dto.to().size() <= 1) {
            return null;
        }
        return bulkMessageRepository.save(GmailBulkMessage.builder()
                .team(teamMember.getTeam())
                .teamMember(teamMember)
                .title(dto.subject())
                .description(dto.body())
                .build());
    }
}
