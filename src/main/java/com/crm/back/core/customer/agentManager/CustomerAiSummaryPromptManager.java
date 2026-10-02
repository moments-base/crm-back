package com.crm.back.core.customer.agentManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.crm.back.core.ai.PromptManager;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import com.crm.back.data.entity.calender.Calender;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerMemo;
import com.crm.back.data.entity.customerFunnel.CustomerFunnel;
import com.crm.back.data.entity.team.TeamProduct;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerAiSummaryPromptManager {

    private final PromptManager promptManager;
    private final ObjectMapper objectMapper;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public String buildCustomerSummaryPrompt(Customer customer) {
        StringBuilder sb = new StringBuilder();
        sb.append("아래에 제공되는 사업 정보, 고객 기본 정보, 기존 고객 요약 정보, 메모(미팅/상담/이력), 고객 일정, 고객 퍼널을 종합적으로 분석하여 최신의 고객 요약을 작성해 주세요.\n\n");

        appendTeamProduct(sb, customer);
        appendCustomer(sb, customer);
        appendCustomerMemos(sb, customer.getMemos());
        appendCalenders(sb, customer.getCalenders());
        appendCustomerFunnels(sb, customer.getFunnels());

        sb.append("[요청 사항]\n");
        sb.append("1. 사업 정보를 맥락으로 삼아 사용자의 고객 요약, 추가된 메모, 고객 일정(날짜를 기준으로)과 퍼널의 변경 사항 및 진행 상황을 최신화하여 고객 상태를 분석하세요.\n");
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

    private void appendCalenders(StringBuilder sb, List<Calender> calenders) {
        sb.append("[고객 일정 내역]\n");
        if (calenders == null || calenders.isEmpty()) {
            sb.append("(등록된 고객 일정 없음)\n\n");
            return;
        }

        List<Calender> sortedCalenders = calenders.stream()
                .sorted(Comparator.comparing(
                        Calender::getTime,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        for (int i = 0; i < sortedCalenders.size(); i++) {
            Calender calender = sortedCalenders.get(i);
            String startTime = formatDateTime(calender.getTime(), "시작 일시 미상");
            String endTime = formatDateTime(calender.getEndTime(), "종료 일시 미등록");
            String title = valueOrDefault(calender.getTitle(), "제목 없음");

            sb.append(String.format("%d. [%s ~ %s] %s\n", i + 1, startTime, endTime, title));
            sb.append("   - 목표: ").append(valueOrDefault(calender.getContent(), "내용 없음")).append("\n");
            sb.append("   - 결과: ").append(valueOrDefault(calender.getResult(), "결과 없음")).append("\n");
        }
        
        sb.append("\n");
    }

    private void appendCustomerFunnels(StringBuilder sb, List<CustomerFunnel> funnels) {
        sb.append("[고객 퍼널 내역]\n");
        if (funnels == null || funnels.isEmpty()) {
            sb.append("(등록된 고객 퍼널 없음)\n\n");
            return;
        }

        List<CustomerFunnel> sortedFunnels = funnels.stream()
                .sorted(Comparator.comparing(
                        CustomerFunnel::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        for (int i = 0; i < sortedFunnels.size(); i++) {
            CustomerFunnel funnel = sortedFunnels.get(i);
            sb.append(String.format(
                    "%d. %s (단계: %s, 우선순위: %s, 목표일: %s)\n",
                    i + 1,
                    valueOrDefault(funnel.getTitle(), "활동명 없음"),
                    funnel.getStatus() != null ? funnel.getStatus().getDisplayName() : "미등록",
                    funnel.getPriority() != null ? funnel.getPriority().getDisplayName() : "미등록",
                    funnel.getTargetDate() != null ? funnel.getTargetDate() : "미등록"
            ));
            sb.append("   - 요약: ")
                    .append(valueOrDefault(funnel.getSummary(), "요약 없음"))
                    .append("\n");
        }
        sb.append("\n");
    }

    private String formatDateTime(LocalDateTime dateTime, String defaultValue) {
        return dateTime != null ? dateTime.format(DATE_TIME_FORMATTER) : defaultValue;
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
