package com.crm.back.core.ai.controller;

import com.crm.back.core.ai.dto.AiChatRequest;
import com.crm.back.core.ai.dto.AiHelloResponse;
import com.crm.back.core.ai.service.AiService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AiControllerTest {

    @Mock
    private AiService aiService;

    @InjectMocks
    private AiController aiController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(aiController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("GET /api/ai/hello 호출 시 OpenAI 기본 hello 응답을 반환한다")
    void testGetHello() throws Exception {
        // given
        AiHelloResponse response = AiHelloResponse.builder()
                .prompt("hello")
                .response("Hello! How can I help you?")
                .model("gpt-4o-mini")
                .build();
        given(aiService.sendHello()).willReturn(response);

        // when & then
        mockMvc.perform(get("/api/ai/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prompt").value("hello"))
                .andExpect(jsonPath("$.response").value("Hello! How can I help you?"))
                .andExpect(jsonPath("$.model").value("gpt-4o-mini"));
    }

    @Test
    @DisplayName("POST /api/ai/chat 호출 시 요청한 메시지로 OpenAI 응답을 반환한다")
    void testSendMessageWithBody() throws Exception {
        // given
        AiChatRequest request = new AiChatRequest("안녕하세요");
        AiHelloResponse response = AiHelloResponse.builder()
                .prompt("안녕하세요")
                .response("안녕하세요! 무엇을 도와드릴까요?")
                .model("gpt-4o-mini")
                .build();
        given(aiService.sendMessage("안녕하세요")).willReturn(response);

        // when & then
        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prompt").value("안녕하세요"))
                .andExpect(jsonPath("$.response").value("안녕하세요! 무엇을 도와드릴까요?"))
                .andExpect(jsonPath("$.model").value("gpt-4o-mini"));
    }

    @Test
    @DisplayName("POST /api/ai/chat 호출 시 빈 요청 본문이면 null/기본 prompt로 처리된다")
    void testSendMessageEmptyBody() throws Exception {
        // given
        AiHelloResponse response = AiHelloResponse.builder()
                .prompt("hello")
                .response("Hello! How can I help you?")
                .model("gpt-4o-mini")
                .build();
        given(aiService.sendMessage(null)).willReturn(response);

        // when & then
        mockMvc.perform(post("/api/ai/chat"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prompt").value("hello"))
                .andExpect(jsonPath("$.response").value("Hello! How can I help you?"));
    }
}
