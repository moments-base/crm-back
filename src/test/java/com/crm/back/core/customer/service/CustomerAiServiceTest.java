package com.crm.back.core.customer.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.core.ai.client.OpenAiClient;
import com.crm.back.core.ai.dto.OpenAiChatRequest;
import com.crm.back.core.ai.dto.OpenAiChatResponse;
import com.crm.back.core.customer.dto.CustomerResponse.CustomerAiSummaryResponse;
import com.crm.back.data.entity.basic.Team;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.customer.CustomerMemo;
import com.crm.back.data.repository.customer.CustomerRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CustomerAiServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private OpenAiClient openAiClient;

    @org.mockito.Spy
    private com.crm.back.core.customer.promptManager.CustomerAiSummaryPromptManager customerAiSummaryPromptManager = new com.crm.back.core.customer.promptManager.CustomerAiSummaryPromptManager();

    @InjectMocks
    private CustomerAiService customerAiService;

    @Test
    @DisplayName("기존 요약과 메모가 모두 존재하는 경우 이를 프롬프트에 포함하여 OpenAI 호출 후 요약 결과를 반환한다")
    void getCustomerSummary_withSummaryAndMemos_success() {
        // given
        UUID teamId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("영업 1팀").build();

        Customer customer = Customer.builder()
                .id(customerId)
                .team(team)
                .name("홍길동")
                .affiliation("테스트 기업")
                .email("hong@test.com")
                .phoneNumber("010-1234-5678")
                .summary("기존 요약: 솔루션 도입 검토 중")
                .build();

        CustomerMemo memo1 = CustomerMemo.builder()
                .id(UUID.randomUUID())
                .customer(customer)
                .content("1차 미팅 진행 완료. 견적서 발송 요청.")
                .build();
        CustomerMemo memo2 = CustomerMemo.builder()
                .id(UUID.randomUUID())
                .customer(customer)
                .content("2차 미팅 완료. 예산 승인 긍정적.")
                .build();

        customer.addMemo(memo1);
        customer.addMemo(memo2);

        given(customerRepository.findByIdAndTeamId(customerId, teamId))
                .willReturn(Optional.of(customer));

        OpenAiChatResponse fakeResponse = OpenAiChatResponse.builder()
                .id("chatcmpl-123")
                .model("gpt-4o-mini")
                .choices(List.of(
                        OpenAiChatResponse.Choice.builder()
                                .index(0)
                                .message(OpenAiChatRequest.ChatMessage.builder()
                                        .role("assistant")
                                        .content("솔루션 도입 검토 중이며 1, 2차 미팅 후 예산 승인이 긍정적인 상태입니다.")
                                        .build())
                                .build()
                ))
                .build();

        given(openAiClient.sendPrompt(anyString())).willReturn(fakeResponse);

        // when
        CustomerAiSummaryResponse result = customerAiService.getCustomerSummary(teamId, customerId);

        // then
        assertThat(result).isNotNull();
        assertThat(result.customerId()).isEqualTo(customerId);
        assertThat(result.name()).isEqualTo("홍길동");
        assertThat(result.previousSummary()).isEqualTo("기존 요약: 솔루션 도입 검토 중");
        assertThat(result.summary()).isEqualTo("솔루션 도입 검토 중이며 1, 2차 미팅 후 예산 승인이 긍정적인 상태입니다.");

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(openAiClient).sendPrompt(promptCaptor.capture());
        String capturedPrompt = promptCaptor.getValue();
        assertThat(capturedPrompt).contains("홍길동");
        assertThat(capturedPrompt).contains("테스트 기업");
        assertThat(capturedPrompt).contains("기존 요약: 솔루션 도입 검토 중");
        assertThat(capturedPrompt).contains("1차 미팅 진행 완료");
        assertThat(capturedPrompt).contains("2차 미팅 완료");
    }

    @Test
    @DisplayName("기존 요약과 메모가 없는 경우에도 기본 안내 문구를 포함하여 정상 요약된다")
    void getCustomerSummary_withoutSummaryAndMemos_success() {
        // given
        UUID teamId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("영업 1팀").build();

        Customer customer = Customer.builder()
                .id(customerId)
                .team(team)
                .name("이순신")
                .affiliation("조선수군")
                .email("lee@test.com")
                .phoneNumber("010-9876-5432")
                .summary(null)
                .build();

        given(customerRepository.findByIdAndTeamId(customerId, teamId))
                .willReturn(Optional.of(customer));

        OpenAiChatResponse fakeResponse = OpenAiChatResponse.builder()
                .id("chatcmpl-456")
                .model("gpt-4o-mini")
                .choices(List.of(
                        OpenAiChatResponse.Choice.builder()
                                .index(0)
                                .message(OpenAiChatRequest.ChatMessage.builder()
                                        .role("assistant")
                                        .content("신규 등록된 고객으로 추가 이력이 아직 없습니다.")
                                        .build())
                                .build()
                ))
                .build();

        given(openAiClient.sendPrompt(anyString())).willReturn(fakeResponse);

        // when
        CustomerAiSummaryResponse result = customerAiService.getCustomerSummary(teamId, customerId);

        // then
        assertThat(result.previousSummary()).isNull();
        assertThat(result.summary()).isEqualTo("신규 등록된 고객으로 추가 이력이 아직 없습니다.");

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(openAiClient).sendPrompt(promptCaptor.capture());
        String capturedPrompt = promptCaptor.getValue();
        assertThat(capturedPrompt).contains("(기존 등록된 요약 없음)");
        assertThat(capturedPrompt).contains("(작성된 메모 없음)");
    }

    @Test
    @DisplayName("고객이 존재하지 않으면 EntityNotFoundException이 발생한다")
    void getCustomerSummary_customerNotFound_throwsException() {
        // given
        UUID teamId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        given(customerRepository.findByIdAndTeamId(customerId, teamId))
                .willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> customerAiService.getCustomerSummary(teamId, customerId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("고객을 찾을 수 없습니다");
    }
}
