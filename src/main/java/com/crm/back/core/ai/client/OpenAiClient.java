package com.crm.back.core.ai.client;

import com.crm.back.config.exception.AiIntegrationException;
import com.crm.back.core.ai.config.OpenAiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiClient {

    private final OpenAiProperties properties;
    private final OpenAiFeignClient openAiFeignClient;
    private final ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public OpenAiResponse createResponse(
            List<OpenAiRequest.Input> input,
            List<OpenAiRequest.Tool> tools,
            String previousResponseId
    ) {
        if (!StringUtils.hasText(properties.apiKey())) {
            throw new AiIntegrationException("OpenAI API 키가 설정되지 않았습니다.");
        }

        OpenAiRequest request = OpenAiRequest.builder()
                .model(properties.model())
                .instructions(properties.instructions())
                .input(input)
                .store(true)
                .tools(tools)
                .previousResponseId(previousResponseId)
                .build();

        try {
            OpenAiResponse response = openAiFeignClient.createResponse(
                    "Bearer " + properties.apiKey(),
                    request
            );

            return response;
        } catch (FeignException e) {
            log.warn("OpenAI API 호출 실패: HTTP {}", e.status());
            throw new AiIntegrationException("AI 응답을 생성하지 못했습니다.", e);
        }
    }

    public OpenAiResponse streamResponse(
            List<OpenAiRequest.Input> input,
            List<OpenAiRequest.Tool> tools,
            String previousResponseId,
            Consumer<String> deltaConsumer
    ) {
        if (!StringUtils.hasText(properties.apiKey())) {
            throw new AiIntegrationException("OpenAI API 키가 설정되지 않았습니다.");
        }

        OpenAiRequest requestBody = OpenAiRequest.builder()
                .model(properties.model())
                .instructions(properties.instructions())
                .input(input)
                .store(true)
                .tools(tools)
                .previousResponseId(previousResponseId)
                .stream(true)
                .build();

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(responsesUrl()))
                    .header("Authorization", "Bearer " + properties.apiKey())
                    .header("Content-Type", "application/json")
                    .header("Accept", "text/event-stream")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)))
                    .build();

            HttpResponse<InputStream> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofInputStream()
            );

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String responseBody = new String(response.body().readAllBytes(), StandardCharsets.UTF_8);
                log.warn("OpenAI 스트리밍 API 호출 실패: HTTP {}, body={}", response.statusCode(), responseBody);
                throw new AiIntegrationException("AI 응답을 생성하지 못했습니다.");
            }

            return readStream(response.body(), deltaConsumer);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiIntegrationException("AI 응답 스트리밍이 중단되었습니다.", e);
        } catch (IOException | IllegalArgumentException e) {
            throw new AiIntegrationException("AI 응답 스트리밍에 실패했습니다.", e);
        }
    }

    private OpenAiResponse readStream(InputStream inputStream, Consumer<String> deltaConsumer) throws IOException {
        OpenAiResponse completedResponse = null;
        StringBuilder eventData = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8)
        )) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    OpenAiResponse response = processEvent(eventData.toString(), deltaConsumer);
                    if (response != null) {
                        completedResponse = response;
                    }
                    eventData.setLength(0);
                    continue;
                }

                if (line.startsWith("data:")) {
                    if (!eventData.isEmpty()) {
                        eventData.append('\n');
                    }
                    eventData.append(line.substring(5).stripLeading());
                }
            }
        }

        if (!eventData.isEmpty()) {
            OpenAiResponse response = processEvent(eventData.toString(), deltaConsumer);
            if (response != null) {
                completedResponse = response;
            }
        }

        if (completedResponse == null) {
            throw new AiIntegrationException("OpenAI 스트림이 완료 응답 없이 종료되었습니다.");
        }

        return completedResponse;
    }

    private OpenAiResponse processEvent(String data, Consumer<String> deltaConsumer) throws IOException {
        if (!StringUtils.hasText(data) || "[DONE]".equals(data)) {
            return null;
        }

        JsonNode event = objectMapper.readTree(data);
        String type = event.path("type").asText();

        if ("response.output_text.delta".equals(type)) {
            String delta = event.path("delta").asText();
            if (!delta.isEmpty()) {
                deltaConsumer.accept(delta);
            }
            return null;
        }

        if ("response.completed".equals(type)) {
            return objectMapper.treeToValue(event.path("response"), OpenAiResponse.class);
        }

        if ("error".equals(type) || "response.failed".equals(type)) {
            String message = event.path("error").path("message").asText();
            if (!StringUtils.hasText(message)) {
                message = event.path("response").path("error").path("message").asText();
            }
            throw new AiIntegrationException(
                    StringUtils.hasText(message) ? message : "OpenAI 스트리밍 응답이 실패했습니다."
            );
        }

        return null;
    }

    private String responsesUrl() {
        return properties.baseUrl().replaceAll("/+$", "") + "/responses";
    }
}
