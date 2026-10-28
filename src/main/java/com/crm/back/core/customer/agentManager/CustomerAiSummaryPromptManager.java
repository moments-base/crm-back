package com.crm.back.core.customer.agentManager;

import com.crm.back.core.ai.PromptManager;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerMemo;
import com.crm.back.data.entity.mail.GmailMessage;
import com.crm.back.data.entity.mail.GmailMessageDirection;
import com.crm.back.data.entity.team.TeamProduct;
import com.crm.back.data.repository.mail.GmailMessageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerAiSummaryPromptManager {

    private final PromptManager promptManager;
    private final ObjectMapper objectMapper;
    private final GmailMessageRepository gmailMessageRepository;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MAX_EMAIL_BODY_LENGTH = 4_000;

    public String buildCustomerSummaryPrompt(Customer customer) {
        StringBuilder sb = new StringBuilder();
        sb.append("아래에 제공되는 사업 정보, 고객 기본 정보, 기존 고객 요약 정보, 메모(미팅/상담/이력)를 종합적으로 분석하여 최신의 고객 요약을 작성해 주세요.\n\n");

        appendTeamProduct(sb, customer);
        appendCustomer(sb, customer);
        appendCustomerMemos(sb, customer.getMemos());
        appendCustomerEmails(sb, customer);

        sb.append("각 JSON 필드는 추상적인 표현을 피하고, 메모와 메일에서 확인되는 구체적인 사실, 날짜, 요청사항, 우려, 결정사항, 다음 행동을 충분히 반영해 자세하게 작성하세요. 근거가 없는 내용은 추정하지 마세요.\n\n");

        sb.append("[요청 사항]\n");
        sb.append("1. 사업 정보를 맥락으로 삼아 고객 요약, 추가된 메모와 현재 고객 단계를 반영하여 고객 상태를 분석하세요.\n");
        sb.append("2. 친절하고 든든한 AI 비서 어조(~해요, ~하고 있어요, ~해 주세요)로 작성하세요. 중요한 포인트는 다정하면서도 명확하게 짚어주세요.\n");
        sb.append("3. 반드시 아래 JSON 형식으로만 응답하세요. 마크다운 태그(```json 등)나 기타 서두/인사말/설명 없이 순수한 JSON 문자열만 출력해야 합니다.\n\n");
        sb.append(promptManager.generateJsonSchemaGuide(CustomerAiSummaryResult.class));

        return sb.toString();
    }

    
    private void appendTeamProduct(StringBuilder sb, Customer customer) {
        sb.append("[사업 정보]\n");

        List<TeamProduct> teamProducts = customer.getTeam() != null
                ? customer.getTeam().getTeamProducts()
                : null;
        if (teamProducts == null || teamProducts.isEmpty()) {
            sb.append("(등록된 사업 정보 없음)\n\n");
            return;
        }

        String summary = teamProducts.get(0).getSummary();
        if (summary == null || summary.isBlank()) {
            sb.append("(등록된 사업 내용 없음)\n\n");
            return;
        }

        sb.append(summary.trim()).append("\n\n");
    }


    private void appendCustomer(StringBuilder sb, Customer customer) {
        sb.append("[고객 기본 정보 요약]\n");

        sb.append("- 이름: ")
                .append(valueOrDefault(customer.getName(), "미등록"))
                .append("\n");
        sb.append("- 소속: ")
                .append(valueOrDefault(customer.getAffiliation(), "미등록"))
                .append("\n");
        sb.append("- 고객 단계: ")
                .append(customer.getFunnelStatus().getDisplayName())
                .append("\n");
        if (customer.getSummary() != null && !customer.getSummary().isBlank()) {
            sb.append("- 기존 등록된 요약: ")
                    .append(customer.getSummary().trim())
                    .append("\n\n");
        } else {
            sb.append("- 기존 등록된 요약: 없음\n\n");
        }
    }

    private void appendCustomerMemos(StringBuilder sb, List<CustomerMemo> memos) {
        sb.append("[고객 메모 내역]\n");
        if (memos == null || memos.isEmpty()) {
            sb.append("(작성된 메모 없음)\n\n");
            return;
        }

        for (int i = 0; i < memos.size(); i++) {
            CustomerMemo memo = memos.get(i);
            String dateStr = memo.getCreatedAt() != null ? memo.getCreatedAt().format(DATE_TIME_FORMATTER)
                    : "일시 미상";
            sb.append(String.format("%d. [%s] %s\n", i + 1, dateStr, memo.getContent()));
        }
        sb.append("\n");
    }

    private void appendCustomerEmails(StringBuilder sb, Customer customer) {
        sb.append("[고객 이메일 내역]\n");
        List<GmailMessage> messages = new ArrayList<>(
                gmailMessageRepository.findTop20ByCustomerIdAndDeletedFalseOrderBySentAtDesc(
                        customer.getId()
                )
        );
        if (messages.isEmpty()) {
            sb.append("(연결된 이메일 없음)\n\n");
            return;
        }

        Collections.reverse(messages);
        for (int i = 0; i < messages.size(); i++) {
            GmailMessage message = messages.get(i);
            String sentAt = message.getSentAt() != null
                    ? message.getSentAt().format(DATE_TIME_FORMATTER)
                    : message.getCreatedAt() != null
                            ? message.getCreatedAt().format(DATE_TIME_FORMATTER)
                            : "일시 미상";
            String direction = message.getDirection() == GmailMessageDirection.INCOMING
                    ? "수신"
                    : "발신";
            sb.append(i + 1)
                    .append(". [").append(sentAt).append("] ")
                    .append(direction)
                    .append(" | 발신자: ").append(valueOrDefault(message.getSenderEmail(), "미상"))
                    .append(" | 수신자: ").append(valueOrDefault(message.getToRecipients(), "미상"))
                    .append("\n제목: ").append(valueOrDefault(message.getSubject(), "(제목 없음)"))
                    .append("\n본문: ").append(truncate(message.getBody(), MAX_EMAIL_BODY_LENGTH))
                    .append("\n");
        }
        sb.append("\n");
    }

    private String truncate(String value, int maxLength) {
        String normalized = valueOrDefault(value, "(본문 없음)");
        if (normalized.length() <= maxLength) {
            return normalized;
        }
        return normalized.substring(0, maxLength) + "... (이하 생략)";
    }

    private String valueOrDefault(String value, String defaultValue) {
        return value != null && !value.isBlank() ? value.trim() : defaultValue;
    }

    public CustomerAiSummaryResult extractSummaryResult(OpenAiChatResponse response) {
        if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
            throw new IllegalStateException("OpenAI 응답에서 요약 내용을 찾을 수 없습니다.");
        }
        var choice = response.getChoices().get(0);
        if (choice.getMessage() == null || choice.getMessage().getContent() == null) {
            throw new IllegalStateException("OpenAI 응답 메시지가 비어있습니다.");
        }
        String content = choice.getMessage().getContent().trim();

        // 마크다운 코드블록(```json ... ```) 제거 처리
        if (content.startsWith("```")) {
            content = content.replaceAll("^```(?:json)?\\s*", "").replaceAll("\\s*```$", "").trim();
        }

        try {
            return objectMapper.readValue(content, CustomerAiSummaryResult.class);
        } catch (Exception e) {
            log.error("AI 요약 JSON 파싱 실패. 응답 내용: {}", content, e);
            throw new IllegalStateException("AI 응답을 JSON으로 파싱하는데 실패했습니다: " + content, e);
        }
    }

}
