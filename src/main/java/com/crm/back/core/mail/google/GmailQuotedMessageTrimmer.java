package com.crm.back.core.mail.google;

import java.util.regex.Pattern;

public final class GmailQuotedMessageTrimmer {

    private static final Pattern ORIGINAL_MESSAGE = Pattern.compile(
            "(?im)^[\\t ]*-{2,}[\\t ]*(?:original[\\t ]+message|원본[\\t ]+메시지)"
                    + "[\\t ]*-{2,}[\\t ]*(?:\\R|$)[\\s\\S]*$"
    );

    private static final Pattern ORIGINAL_MESSAGE_HEADER = Pattern.compile(
            "(?im)^[\\t ]*-{2,}[\\t ]*(?:original[\\t ]+message|"
                    + "\\x{C6D0}\\x{BCF8}[\\t ]+\\x{BA54}\\x{C2DC}\\x{C9C0})[\\t ]*-{2,}[\\t ]*\\R"
                    + "(?:(?:[\\t ]*(?:from|to|cc|bcc|sent|date|subject)[\\t ]*:.*)\\R)+"
                    + "[\\t ]*(?:\\R|$)"
    );

    private GmailQuotedMessageTrimmer() {
    }

    public static String trim(String body) {
        if (body == null || body.isBlank()) {
            return body == null ? "" : body;
        }
        return ORIGINAL_MESSAGE_HEADER.matcher(body).replaceFirst("").stripTrailing();
    }
}
