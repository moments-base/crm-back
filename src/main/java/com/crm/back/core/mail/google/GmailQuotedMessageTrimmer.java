package com.crm.back.core.mail.google;

import java.util.regex.Pattern;

public final class GmailQuotedMessageTrimmer {

    private static final Pattern ORIGINAL_MESSAGE = Pattern.compile(
            "(?im)^[\\t ]*-{2,}[\\t ]*(?:original[\\t ]+message|원본[\\t ]+메시지)"
                    + "[\\t ]*-{2,}[\\t ]*(?:\\R|$)[\\s\\S]*$"
    );

    private GmailQuotedMessageTrimmer() {
    }

    public static String trim(String body) {
        if (body == null || body.isBlank()) {
            return body == null ? "" : body;
        }
        return ORIGINAL_MESSAGE.matcher(body).replaceFirst("").stripTrailing();
    }
}
