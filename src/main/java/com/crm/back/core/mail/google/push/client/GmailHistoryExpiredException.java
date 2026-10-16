package com.crm.back.core.mail.google.push.client;

public class GmailHistoryExpiredException extends RuntimeException {

    public GmailHistoryExpiredException(String message) {
        super(message);
    }
}
