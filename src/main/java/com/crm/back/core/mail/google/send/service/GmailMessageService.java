package com.crm.back.core.mail.google.send.service;

import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService;
import com.crm.back.core.mail.google.auth.service.GmailAccessTokenService.AccessCredential;
import com.crm.back.core.mail.google.auth.service.GmailTeamMemberService;
import com.crm.back.core.mail.google.send.config.GmailReadReceiptProperties;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendRequest;
import com.crm.back.core.mail.google.send.controller.dto.GmailSendResponse;
import com.crm.back.core.mail.google.send.service.client.GmailSendClient;
import com.crm.back.core.mail.google.send.service.client.GmailSendClient.SentMessage;
import com.crm.back.core.mail.google.send.service.mime.GmailMimeMessageFactory;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerFunnelStatus;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.customer.CustomerRepository;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor 
public class GmailMessageService {

    private final CustomerRepository customerRepository;

    private final GmailAccessTokenService accessTokenService;
    private final GmailTeamMemberService teamMemberService;
    private final GmailSendClient googleClient;
    private final GmailReadReceiptProperties readReceiptProperties;
    private final GmailMessageRecordService messageRecordService;
    private final GmailMimeMessageFactory mimeMessageFactory;

    private void saveCustomer(Team team, List<@NotBlank @Email String> to) {
        for(String customerEmail : to) {
            boolean customerExist = customerRepository.existsByTeamAndEmailIgnoreCase(
                    team,
                    customerEmail
            );
            if (!customerExist) {
                Customer newCustomer = Customer.builder()
                        .team(team)
                        .email(customerEmail)
                        .name("임시고객")
                        .funnelStatus(CustomerFunnelStatus.TEMPORARY)
                        .build();
                customerRepository.save(newCustomer);
            }
        }
    }

    public GmailSendResponse send(UUID teamId, UUID memberId, GmailSendRequest dto) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        AccessCredential credential = accessTokenService.getValidCredential(teamMember.getId());
        saveCustomer(teamMember.getTeam(), dto.to());

        UUID messageId = UUID.randomUUID();
        String readReceiptUrl = readReceiptProperties.readReceiptUrl(messageId);
        String rawMessage = mimeMessageFactory.create(credential.email(), dto, readReceiptUrl);
        SentMessage sent = googleClient.sendMessage(credential.accessToken(), rawMessage);
        messageRecordService.recordSent(
                messageId,
                teamMember,
                credential.email(),
                dto,
                sent.id(),
                sent.threadId()
        );
        return GmailSendResponse.builder()
                .googleMessageId(sent.id())
                .threadId(sent.threadId())
                .labelIds(sent.labelIds())
                .messageId(messageId)
                .build();
    }
}
