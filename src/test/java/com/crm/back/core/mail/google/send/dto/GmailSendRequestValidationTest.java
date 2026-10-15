package com.crm.back.core.mail.google.send.dto;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

class GmailSendRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void rejectsRequestWithoutRecipient() {
        GmailSendRequest request = new GmailSendRequest(
                List.of(),
                null,
                List.of(),
                "제목",
                "본문",
                false
        );

        assertTrue(validator.validate(request).stream()
                .anyMatch(violation -> violation.getMessage().contains("한 명 이상")));
    }

    @Test
    void rejectsBlankRecipient() {
        GmailSendRequest request = new GmailSendRequest(
                List.of(""),
                null,
                null,
                "제목",
                "본문",
                false
        );

        assertTrue(validator.validate(request).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().startsWith("to")));
    }

    @Test
    void rejectsSubjectWithLineBreak() {
        GmailSendRequest request = new GmailSendRequest(
                List.of("receiver@example.com"),
                null,
                null,
                "정상 제목\r\nBcc: attacker@example.com",
                "본문",
                false
        );

        assertTrue(validator.validate(request).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("subject")));
    }
}
