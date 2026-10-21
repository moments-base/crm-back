package com.crm.back.core.mail.google.send.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.MailSendLimitExceededException;
import com.crm.back.data.repository.mail.GmailMessageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GmailDailySendLimitService {

    private static final int DAILY_SEND_LIMIT = 30;
    private static final ZoneId KOREA_ZONE = ZoneId.of("Asia/Seoul");

    private final GmailMessageRepository messageRepository;

    public void validate(UUID teamMemberId, int requestedCount) {
        LocalDate today = LocalDate.now(KOREA_ZONE);
        LocalDateTime from = today.atStartOfDay();
        LocalDateTime to = today.plusDays(1).atStartOfDay();
        long sentCount = messageRepository.countOutgoingMessagesInPeriod(
                teamMemberId,
                from,
                to
        );

        if (sentCount + requestedCount > DAILY_SEND_LIMIT) {
            long remainingCount = Math.max(0L, DAILY_SEND_LIMIT - sentCount);
            throw new MailSendLimitExceededException(
                    "하루 최대 30개의 메일만 보낼 수 있습니다. 오늘 남은 발송 가능 개수: "
                            + remainingCount
            );
        }
    }
}
