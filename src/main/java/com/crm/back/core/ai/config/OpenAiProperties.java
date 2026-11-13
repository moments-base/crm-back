package com.crm.back.core.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "openai")
public record OpenAiProperties(
        String apiKey,
        String baseUrl,
        String model,
        String instructions,
        BigDecimal inputPricePerMillion,
        BigDecimal cachedInputPricePerMillion,
        BigDecimal outputPricePerMillion
) {
}
