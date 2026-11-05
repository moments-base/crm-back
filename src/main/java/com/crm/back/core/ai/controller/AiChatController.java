package com.crm.back.core.ai.controller;

import com.crm.back.core.ai.controller.dto.AiChatRequest;
import com.crm.back.core.ai.controller.dto.AiChatResponse;
import com.crm.back.core.ai.service.AiChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "AI Chat API", description = "대화형 AI API")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;

    @Operation(summary = "AI와 대화")
    @PostMapping("/chat")
    public ResponseEntity<AiChatResponse> chat(
//            @AuthMember AuthMemberData member,
            @Valid @RequestBody AiChatRequest request
    ) {
        return ResponseEntity.ok(aiChatService.chat(request));
    }
}
