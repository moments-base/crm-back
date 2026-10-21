package com.crm.back.config.exception;

public class MailSendLimitExceededException extends RuntimeException {

    public MailSendLimitExceededException(String message) {
        super(message);
    }
}
