package com.crm.back.core.mail.client;

import com.crm.back.config.exception.MailSendException;
import com.crm.back.config.exception.MailSendLimitExceededException;
import com.crm.back.config.exception.OAuthException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GmailClient {

    private final GmailApiFeignClient gmailApiFeignClient;

    public void send(String accessToken, String rawMessage) {
        try {
            gmailApiFeignClient.send(
                    "Bearer " + accessToken,
                    new GmailMessageRequest(rawMessage)
            );
        } catch (FeignException e) {
            log.warn("Gmail API 메일 전송 실패: HTTP {}", e.status());

            if (e.status() == 401) {
                throw new OAuthException("Gmail 인증이 만료되었습니다. Gmail을 다시 연동해 주세요.", e);
            }
            if (e.status() == 403 || e.status() == 429) {
                throw new MailSendLimitExceededException("Gmail 메일 전송 한도를 초과했습니다.");
            }
            throw new MailSendException("Gmail 메일 전송에 실패했습니다.", e);
        }
    }
}
