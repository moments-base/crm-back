package com.crm.back.core.mail.google.send.controller.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record GmailSendRequest(
        List<@NotBlank @Email String> to,
        List<@NotBlank @Email String> cc,
        List<@NotBlank @Email String> bcc,
        @NotBlank
        @Pattern(regexp = "[^\\r\\n]*", message = "제목에는 줄바꿈 문자를 사용할 수 없습니다.")
        String subject,
        @NotBlank String body,
        boolean html
) {

    @JsonIgnore
    @AssertTrue(message = "받는 사람(to, cc, bcc) 중 한 명 이상이 필요합니다.")
    public boolean isRecipientPresent() {
        return hasValue(to) || hasValue(cc) || hasValue(bcc);
    }

    private boolean hasValue(List<String> recipients) {
        return recipients != null && !recipients.isEmpty();
    }
}
