package com.crm.back.core.ai.controller;

import com.crm.back.core.ai.dto.AiChatRequest;
import com.crm.back.core.ai.dto.AiHelloResponse;
import com.crm.back.core.ai.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "AI API", description = "OpenAI 연동 API")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @Operation(summary = "AI Hello 테스트", description = "OpenAI에 기본 'hello' 메시지를 전송하고 응답을 반환합니다.")
    @ApiResponse(responseCode = "200", description = "AI 응답 성공")
    @GetMapping("/hello")
    public ResponseEntity<AiHelloResponse> getHello() {
        AiHelloResponse response = aiService.sendHello();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "AI 메시지 전송", description = "OpenAI에 원하는 메시지(또는 미입력 시 'hello')를 전송하고 응답을 반환합니다.")
    @ApiResponse(responseCode = "200", description = "AI 응답 성공")
    @PostMapping("/chat")
    public ResponseEntity<AiHelloResponse> sendMessage(@RequestBody(required = false) AiChatRequest request) {
        String message = (request != null && request.getMessage() != null) ? request.getMessage() : null;
        AiHelloResponse response = aiService.sendMessage(message);
        return ResponseEntity.ok(response);
    }
}
