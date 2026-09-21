package com.crm.back.core.ai.service;

import com.crm.back.core.ai.client.OpenAiClient;
import com.crm.back.core.ai.dto.AiHelloResponse;
import com.crm.back.core.ai.dto.OpenAiChatRequest;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class AiServiceTest {

    @Mock
    private OpenAiClient openAiClient;

    @InjectMocks
    private AiServiceImpl aiService;

    @Test
    @DisplayName("sendHello() 호출 시 'hello' 프롬프트를 전송하고 응답을 파싱하여 반환한다")
    void testSendHello() {
        // given
        OpenAiChatResponse fakeResponse = OpenAiChatResponse.builder()
                .id("chatcmpl-123")
                .model("gpt-4o-mini")
                .choices(List.of(
                        OpenAiChatResponse.Choice.builder()
                                .index(0)
                                .message(OpenAiChatRequest.ChatMessage.builder()
                                        .role("assistant")
                                        .content("Hello there!")
                                        .build())
                                .build()
                ))
                .build();

        given(openAiClient.sendPrompt("hello")).willReturn(fakeResponse);

        // when
        AiHelloResponse result = aiService.sendHello();

        // then
        assertThat(result.getPrompt()).isEqualTo("hello");
        assertThat(result.getResponse()).isEqualTo("Hello there!");
        assertThat(result.getModel()).isEqualTo("gpt-4o-mini");
    }

    @Test
    @DisplayName("sendMessage(msg) 호출 시 입력 메시지를 전송하고 응답을 반환한다")
    void testSendMessage() {
        // given
        OpenAiChatResponse fakeResponse = OpenAiChatResponse.builder()
                .id("chatcmpl-456")
                .model("gpt-4o-mini")
                .choices(List.of(
                        OpenAiChatResponse.Choice.builder()
                                .index(0)
                                .message(OpenAiChatRequest.ChatMessage.builder()
                                        .role("assistant")
                                        .content("Hi, I am an AI assistant.")
                                        .build())
                                .build()
                ))
                .build();

        given(openAiClient.sendPrompt("test message")).willReturn(fakeResponse);

        // when
        AiHelloResponse result = aiService.sendMessage("test message");

        // then
        assertThat(result.getPrompt()).isEqualTo("test message");
        assertThat(result.getResponse()).isEqualTo("Hi, I am an AI assistant.");
        assertThat(result.getModel()).isEqualTo("gpt-4o-mini");
    }
}
