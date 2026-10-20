package com.crm.back.core.mail.google.send.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.mail.google.auth.service.GmailTeamMemberService;
import com.crm.back.core.mail.google.send.controller.dto.GmailBulkMessageResponse.Detail;
import com.crm.back.core.mail.google.send.controller.dto.GmailBulkMessageResponse.ListItem;
import com.crm.back.data.entity.mail.GmailBulkMessage;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.entity.team.TeamMember;
import com.crm.back.data.repository.mail.GmailBulkMessageRepository;
import com.crm.back.data.repository.mail.GmailMessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GmailBulkMessageService {

    private final GmailTeamMemberService teamMemberService;
    private final GmailBulkMessageRepository bulkMessageRepository;
    private final GmailMessageRepository messageRepository;

    public List<ListItem> getBulkMessages(UUID teamId, UUID memberId) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        return bulkMessageRepository
                .findAllByTeamMemberIdOrderByCreatedAtDesc(teamMember.getId())
                .stream()
                .map(ListItem::from)
                .toList();
    }

    public Detail getBulkMessage(UUID teamId, UUID memberId, UUID bulkMessageId) {
        TeamMember teamMember = teamMemberService.getTeamMember(teamId, memberId);
        GmailBulkMessage bulkMessage = bulkMessageRepository
                .findByIdAndTeamMemberId(bulkMessageId, teamMember.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "일괄 발송을 찾을 수 없습니다. (ID: " + bulkMessageId + ")"
                ));
        List<GmailMessage> messages = messageRepository
                .findAllByBulkMessageIdAndTeamMemberIdAndThreadRootIsNullAndDeletedFalseOrderByCreatedAtAsc(
                        bulkMessageId,
                        teamMember.getId()
                );
        Set<UUID> repliedMessageIds = Set.copyOf(
                messageRepository.findThreadRootIdsWithIncomingReply(teamMember.getId())
        );
        return Detail.from(bulkMessage, messages, repliedMessageIds);
    }
}
