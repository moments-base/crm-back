package com.crm.back.core.ai.service;

import com.crm.back.core.ai.dto.AiHelloResponse;

public interface AiService {

    /**
     * OpenAI에 기본 "hello" 메시지를 전송하고 응답을 반환합니다.
     */
    AiHelloResponse sendHello();

    /**
     * OpenAI에 사용자 지정 프롬프트 메시지를 전송하고 응답을 반환합니다.
     */
    AiHelloResponse sendMessage(String message);
}
