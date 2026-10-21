package com.crm.back.core.mail.google.send.controller.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.util.List;

@Builder
public record GmailSendRequest(
        @NotEmpty(message = "받는 사람(to)은 한 명 이상 필요합니다.")
        @Size(max = 30, message = "한 번에 최대 30명에게만 메일을 보낼 수 있습니다.")
        List<@NotNull @Valid GmailSendTo> to,
        List<@NotBlank @Email String> cc,
        List<@NotBlank @Email String> bcc,
        @NotBlank
        @Pattern(regexp = "[^\\r\\n]*", message = "제목에는 줄바꿈 문자를 사용할 수 없습니다.")
        String subject,
        @NotBlank String body,
        boolean html
) {
    @Builder
    public record GmailSendTo(
            String name,
            @NotBlank @Email String to
    ) {}

}
