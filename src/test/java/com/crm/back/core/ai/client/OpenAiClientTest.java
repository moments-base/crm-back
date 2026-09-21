package com.crm.back.core.ai.client;

import com.crm.back.core.ai.dto.OpenAiChatRequest;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OpenAiClientTest {

    @Mock
    private OpenAiFeignClient openAiFeignClient;

    @InjectMocks
    private OpenAiClient openAiClient;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(openAiClient, "apiKey", "test-api-key");
        ReflectionTestUtils.setField(openAiClient, "defaultModel", "gpt-4o-mini");
    }

    @Test
    @DisplayName("API 키가 누락되었을 때 IllegalArgumentException이 발생한다")
    void testMissingApiKey() {
        ReflectionTestUtils.setField(openAiClient, "apiKey", "");

        assertThatThrownBy(() -> openAiClient.sendPrompt("hello"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("OpenAI API 키가 설정되지 않았습니다");
    }

    @Test
    @DisplayName("sendPrompt() 정상 호출 시 FeignClient에 Authorization 헤더와 Request가 전달된다")
    void testSendPromptSuccess() {
        // given
        OpenAiChatResponse fakeResponse = OpenAiChatResponse.builder()
                .id("chatcmpl-test")
                .model("gpt-4o-mini")
                .choices(List.of(
                        OpenAiChatResponse.Choice.builder()
                                .index(0)
                                .message(OpenAiChatRequest.ChatMessage.builder()
                                        .role("assistant")
                                        .content("Hello from OpenAI")
                                        .build())
                                .build()
                ))
                .build();

        given(openAiFeignClient.createChatCompletion(eq("Bearer test-api-key"), any(OpenAiChatRequest.class)))
                .willReturn(fakeResponse);

        // when
        OpenAiChatResponse response = openAiClient.sendPrompt("hello");

        // then
        assertThat(response).isNotNull();
        assertThat(response.getChoices()).hasSize(1);
        assertThat(response.getChoices().get(0).getMessage().getContent()).isEqualTo("Hello from OpenAI");

        ArgumentCaptor<OpenAiChatRequest> requestCaptor = ArgumentCaptor.forClass(OpenAiChatRequest.class);
        verify(openAiFeignClient).createChatCompletion(eq("Bearer test-api-key"), requestCaptor.capture());
        OpenAiChatRequest capturedRequest = requestCaptor.getValue();
        assertThat(capturedRequest.getModel()).isEqualTo("gpt-4o-mini");
        assertThat(capturedRequest.getMessages()).hasSize(1);
        assertThat(capturedRequest.getMessages().get(0).getContent()).isEqualTo("hello");
    }
}
