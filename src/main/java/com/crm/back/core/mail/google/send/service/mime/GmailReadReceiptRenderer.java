package com.crm.back.core.mail.google.send.service.mime;

import java.util.Locale;

import org.springframework.stereotype.Component;

@Component
public class GmailReadReceiptRenderer {

    public String appendToHtml(String html, String readReceiptUrl) {
        String pixel = "<img src=\"" + escapeHtml(readReceiptUrl)
                + "\" width=\"1\" height=\"1\" alt=\"\" "
                + "style=\"width:1px;height:1px;border:0;\" />";
        int bodyEnd = html.toLowerCase(Locale.ROOT).lastIndexOf("</body>");
        if (bodyEnd >= 0) {
            return html.substring(0, bodyEnd) + pixel + html.substring(bodyEnd);
        }
        return html + pixel;
    }

    public String plainTextToHtml(String plainText, String readReceiptUrl) {
        String html = "<html><body>"
                + escapeHtml(plainText)
                        .replace("\r\n", "\n")
                        .replace("\r", "\n")
                        .replace("\n", "<br>")
                + "</body></html>";
        return appendToHtml(html, readReceiptUrl);
    }

    private String escapeHtml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
