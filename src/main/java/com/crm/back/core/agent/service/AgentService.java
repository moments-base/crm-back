package com.crm.back.core.agent.service;

import com.crm.back.core.agent.adapter.AgentQueryAdapter;
import com.crm.back.core.agent.controller.dto.AgentChatRequest;
import com.crm.back.core.ai.client.OpenAiRequest;
import com.crm.back.core.ai.manager.AiManager;
import com.crm.back.data.entity.basic.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentService {

    private final AgentQueryAdapter agentQueryAdapter;
    private final AiManager aiManager;

    public SseEmitter streamChat(AgentChatRequest request, UUID memberId) {
        agentQueryAdapter.validateAiUsageLimit(memberId);
        Member member = agentQueryAdapter.findMember(memberId);
        SseEmitter emitter = new SseEmitter(0L);

        Thread.startVirtualThread(() -> {
            try {
                String responseId = aiManager.streamResponse(
                        createInput(request),
                        member,
                        delta -> sendDelta(emitter, delta)
                );
                emitter.send(SseEmitter.event()
                        .name("done")
                        .data(Map.of("responseId", responseId), MediaType.APPLICATION_JSON));
                emitter.complete();
            } catch (UncheckedIOException e) {
                log.debug("AI 채팅 스트림 클라이언트 연결 종료", e);
                emitter.complete();
            } catch (Exception e) {
                log.warn("AI 채팅 스트리밍 실패", e);
                sendError(emitter);
            }
        });

        return emitter;
    }

    private List<OpenAiRequest.Input> createInput(AgentChatRequest request) {
        List<OpenAiRequest.Input> input = new ArrayList<>();

        if (request.previousMessages() != null) {
            request.previousMessages().stream()
                    .map(message -> OpenAiRequest.Message.builder()
                            .role(message.role().value())
                            .content(message.content())
                            .build())
                    .forEach(input::add);
        }

        input.add(OpenAiRequest.Message.builder()
                .role("user")
                .content(request.message())
                .build());

        return input;
    }

    private void sendDelta(SseEmitter emitter, String delta) {
        try {
            emitter.send(SseEmitter.event()
                    .name("delta")
                    .data(Map.of("delta", delta), MediaType.APPLICATION_JSON));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void sendError(SseEmitter emitter) {
        try {
            emitter.send(SseEmitter.event()
                    .name("error")
                    .data(Map.of("message", "AI 응답을 생성하지 못했습니다."), MediaType.APPLICATION_JSON));
            emitter.complete();
        } catch (IOException sendException) {
            emitter.completeWithError(sendException);
        }
    }
}
