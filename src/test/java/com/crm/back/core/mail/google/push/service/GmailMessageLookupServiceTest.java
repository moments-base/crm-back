package com.crm.back.core.mail.google.push.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.crm.back.core.mail.google.push.dto.GmailMessageDetail;

class GmailMessageLookupServiceTest {

    @Test
    void extractsHeadersAndPlainTextBody() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        GmailMessageLookupService service = new GmailMessageLookupService(builder.build());
        server.expect(requestTo(
                        "https://gmail.googleapis.com/gmail/v1/users/me/messages/message-1?format=full"
                ))
                .andExpect(header("Authorization", "Bearer access-token"))
                .andRespond(withSuccess("""
                        {
                          "id": "message-1",
                          "threadId": "thread-1",
                          "payload": {
                            "mimeType": "multipart/alternative",
                            "headers": [
                              {"name": "From", "value": "Sender <sender@example.com>"},
                              {"name": "In-Reply-To", "value": "<original@example.com>"},
                              {"name": "Subject", "value": "Re: Hello"}
                            ],
                            "parts": [{
                              "mimeType": "text/plain",
                              "filename": "",
                              "headers": [{
                                "name": "Content-Type",
                                "value": "text/plain; charset=UTF-8"
                              }],
                              "body": {"data": "aGVsbG8"}
                            }]
                          }
                        }
                        """, MediaType.APPLICATION_JSON));

        GmailMessageDetail message = service.getMessage("access-token", "message-1");

        assertEquals("message-1", message.messageId());
        assertEquals("thread-1", message.threadId());
        assertEquals("Sender <sender@example.com>", message.from());
        assertEquals("<original@example.com>", message.inReplyTo());
        assertEquals("Re: Hello", message.subject());
        assertEquals("hello", message.body());
        assertFalse(message.html());
        server.verify();
    }
}
