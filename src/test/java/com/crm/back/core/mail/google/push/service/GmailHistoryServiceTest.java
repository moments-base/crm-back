package com.crm.back.core.mail.google.push.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class GmailHistoryServiceTest {

    @Test
    void returnsMessageAndThreadIdsFromHistory() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        GmailHistoryService service = new GmailHistoryService(builder.build());
        server.expect(requestTo(
                        "https://gmail.googleapis.com/gmail/v1/users/me/history"
                                + "?startHistoryId=100&historyTypes=messageAdded"
                ))
                .andExpect(header("Authorization", "Bearer access-token"))
                .andRespond(withSuccess("""
                        {
                          "history": [{
                            "id": "110",
                            "messagesAdded": [{
                              "message": {"id": "message-1", "threadId": "thread-1"}
                            }]
                          }],
                          "historyId": "110"
                        }
                        """, MediaType.APPLICATION_JSON));

        GmailHistoryService.HistoryChanges changes =
                service.getMessageChanges("access-token", "100");

        assertEquals("110", changes.historyId());
        assertEquals("message-1", changes.messages().getFirst().id());
        assertEquals("thread-1", changes.messages().getFirst().threadId());
        server.verify();
    }
}
