package com.crm.back.core.ai.manager;

import com.crm.back.config.annotation.Facade;
import com.crm.back.core.ai.client.OpenAiClient;
import com.crm.back.core.ai.client.OpenAiRequest;
import com.crm.back.core.ai.client.OpenAiResponse;
import com.crm.back.core.ai.config.OpenAiProperties;
import com.crm.back.data.entity.ai.AiUsageRecord;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.repository.ai.AiUsageRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.function.Consumer;

@Facade
@RequiredArgsConstructor
public class AiManager {

    private static final BigDecimal ONE_MILLION = BigDecimal.valueOf(1_000_000L);

    private final OpenAiClient openAiClient;
    private final ToolManager toolManager;
    private final OpenAiProperties openAiProperties;
    private final AiUsageRecordRepository aiUsageRecordRepository;
    private final TransactionTemplate transactionTemplate;

    public OpenAiRequest.Result generateResponse(List<OpenAiRequest.Input> input, Member member) {
        List<OpenAiRequest.Tool> tools = toolManager.getTools();
        AiToolContext toolContext = new AiToolContext(member.getId());

        OpenAiResponse response = openAiClient.createResponse(input, tools, null);
        recordUsage(response, member);
        int toolCallRounds = 0;

        while (toolManager.hasToolCall(response)) {
            toolManager.validateToolCallRound(++toolCallRounds);
            List<OpenAiRequest.Input> toolOutputs = toolManager.executeTools(response, toolContext);

            response = openAiClient.createResponse(toolOutputs, tools, response.id());
            recordUsage(response, member);
        }

        return OpenAiRequest.Result.from(response);
    }

    public String streamResponse(
            List<OpenAiRequest.Input> input,
            Member member,
            Consumer<String> deltaConsumer
    ) {
        List<OpenAiRequest.Tool> tools = toolManager.getTools();
        AiToolContext toolContext = new AiToolContext(member.getId());

        OpenAiResponse response = openAiClient.streamResponse(
                input,
                tools,
                null,
                deltaConsumer
        );
        recordUsage(response, member);
        int toolCallRounds = 0;

        while (toolManager.hasToolCall(response)) {
            toolManager.validateToolCallRound(++toolCallRounds);
            List<OpenAiRequest.Input> toolOutputs = toolManager.executeTools(response, toolContext);
            response = openAiClient.streamResponse(
                    toolOutputs,
                    tools,
                    response.id(),
                    deltaConsumer
            );
            recordUsage(response, member);
        }

        return response.id();
    }

    private void recordUsage(OpenAiResponse response, Member member) {
        if (response == null || response.usage() == null || !StringUtils.hasText(response.id())) {
            return;
        }

        transactionTemplate.executeWithoutResult(status -> {
            if (aiUsageRecordRepository.existsByResponseId(response.id())) {
                return;
            }

            OpenAiResponse.Usage usage = response.usage();
            OpenAiResponse.InputTokenDetails inputDetails = usage.inputTokenDetails();
            OpenAiResponse.OutputTokenDetails outputDetails = usage.outputTokenDetails();
            long cachedInputTokens = inputDetails != null ? inputDetails.cachedTokens() : 0L;
            long cacheWriteTokens = inputDetails != null ? inputDetails.cacheWriteTokens() : 0L;
            long reasoningTokens = outputDetails != null ? outputDetails.reasoningTokens() : 0L;

            AiUsageRecord usageRecord = AiUsageRecord.builder()
                    .member(member)
                    .responseId(response.id())
                    .model(StringUtils.hasText(response.model()) ? response.model() : openAiProperties.model())
                    .inputTokens(usage.inputTokens())
                    .cachedInputTokens(cachedInputTokens)
                    .cacheWriteTokens(cacheWriteTokens)
                    .outputTokens(usage.outputTokens())
                    .reasoningTokens(reasoningTokens)
                    .totalTokens(usage.totalTokens())
                    .costUsd(calculateCostUsd(usage.inputTokens(), cachedInputTokens, usage.outputTokens()))
                    .build();

            aiUsageRecordRepository.save(usageRecord);
        });
    }

    private BigDecimal calculateCostUsd(long inputTokens, long cachedInputTokens, long outputTokens) {
        long uncachedInputTokens = Math.max(0L, inputTokens - cachedInputTokens);

        BigDecimal inputCost = tokenCost(uncachedInputTokens, openAiProperties.inputPricePerMillion());
        BigDecimal cachedInputCost = tokenCost(
                cachedInputTokens,
                openAiProperties.cachedInputPricePerMillion()
        );
        BigDecimal outputCost = tokenCost(outputTokens, openAiProperties.outputPricePerMillion());

        return inputCost.add(cachedInputCost)
                .add(outputCost)
                .setScale(10, RoundingMode.HALF_UP);
    }

    private BigDecimal tokenCost(long tokens, BigDecimal pricePerMillion) {
        return BigDecimal.valueOf(tokens)
                .multiply(pricePerMillion)
                .divide(ONE_MILLION, 10, RoundingMode.HALF_UP);
    }
}
