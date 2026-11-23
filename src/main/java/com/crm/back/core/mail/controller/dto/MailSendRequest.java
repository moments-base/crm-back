package com.crm.back.core.mail.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "메일 전송 요청")
public record MailSendRequest(
        @NotEmpty(message = "받는 사람은 한 명 이상이어야 합니다.")
        @Size(max = 100, message = "받는 사람은 최대 100명까지 지정할 수 있습니다.")
        List<@NotBlank @Email String> to,

        @Size(max = 100, message = "참조는 최대 100명까지 지정할 수 있습니다.")
        List<@NotBlank @Email String> cc,

        @Size(max = 100, message = "숨은 참조는 최대 100명까지 지정할 수 있습니다.")
        List<@NotBlank @Email String> bcc,

        @NotBlank(message = "메일 제목은 필수입니다.")
        @Size(max = 255, message = "메일 제목은 255자 이하여야 합니다.")
        String subject,

        @NotBlank(message = "메일 본문은 필수입니다.")
        String bodyHtml,

        @Future(message = "예약 시각은 현재보다 이후여야 합니다.")
        @Schema(description = "예약 전송 시각. null이면 즉시 전송합니다.")
        LocalDateTime scheduledAt,

        @Schema(description = "메일 열람 추적 활성화. 생략하면 활성화합니다.", defaultValue = "true")
        Boolean trackingEnabled
) {
    public boolean isTrackingEnabled() {
        return trackingEnabled == null || trackingEnabled;
    }
}
