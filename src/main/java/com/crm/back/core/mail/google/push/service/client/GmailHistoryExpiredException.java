package com.crm.back.core.mail.google.push.service.client;

public class GmailHistoryExpiredException extends RuntimeException {

    public GmailHistoryExpiredException(String message) {
        super(message);
    }
}
