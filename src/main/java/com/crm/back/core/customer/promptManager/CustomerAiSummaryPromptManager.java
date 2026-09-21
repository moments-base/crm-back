package com.crm.back.core.customer.promptManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Component;

import com.crm.back.core.ai.dto.OpenAiChatResponse;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerMemo;

@Component
public class CustomerAiSummaryPromptManager {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public String buildCustomerSummaryPrompt(Customer customer) {
        StringBuilder sb = new StringBuilder();
        sb.append("당신은 CRM 시스템의 고객 관리 전문 AI 어시스턴트입니다.\n");
        sb.append("아래에 제공되는 고객 기본 정보, 기존 고객 요약 정보, 그리고 메모(미팅/상담/이력) 내역들을 종합적으로 분석하여 최신의 고객 요약을 작성해 주세요.\n\n");

        sb.append("[고객 기본 정보]\n");
        sb.append("- 이름: ").append(customer.getName() != null ? customer.getName() : "미등록").append("\n");
        sb.append("- 소속: ").append(customer.getAffiliation() != null ? customer.getAffiliation() : "미등록").append("\n");
        sb.append("- 오늘 날짜: ").append(LocalDateTime.now().format(DATE_TIME_FORMATTER)).append("\n");

        sb.append("[사용자의 고객 요약]\n");
        if (customer.getSummary() != null && !customer.getSummary().isBlank()) {
            sb.append(customer.getSummary().trim()).append("\n\n");
        } else {
            sb.append("(기존 등록된 요약 없음)\n\n");
        }

        sb.append("[고객 메모 내역]\n");
        List<CustomerMemo> memos = customer.getMemos();
        if (memos == null || memos.isEmpty()) {
            sb.append("(작성된 메모 없음)\n\n");
        } else {
            for (int i = 0; i < memos.size(); i++) {
                CustomerMemo memo = memos.get(i);
                String dateStr = memo.getCreatedAt() != null ? memo.getCreatedAt().format(DATE_TIME_FORMATTER)
                        : "일시 미상";
                sb.append(String.format("%d. [%s] %s\n", i + 1, dateStr, memo.getContent()));
            }
            sb.append("\n");
        }

        sb.append("[요청 사항]\n");
        sb.append("1. 사용자의 고객 요약 내용과 추가된 메모들의 변경 사항, 진행 상황을 최신화하여 고객 상태 요약문을 작성하세요.\n");
        sb.append("2. 고객의 주요 니즈, 논의된 핵심 내용, 후속 조치 또는 주의점 등을 일목요연하게 정리하세요.\n");
        sb.append("3. 불필요한 서두나 인사말, 부가 설명 없이 바로 완성된 요약 본문만 출력하세요.");

        return sb.toString();
    }

    public String extractSummaryContent(OpenAiChatResponse response) {
        if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
            throw new IllegalStateException("OpenAI 응답에서 요약 내용을 찾을 수 없습니다.");
        }
        var choice = response.getChoices().get(0);
        if (choice.getMessage() == null || choice.getMessage().getContent() == null) {
            throw new IllegalStateException("OpenAI 응답 메시지가 비어있습니다.");
        }
        return choice.getMessage().getContent().trim();
    }

}
