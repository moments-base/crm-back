package com.crm.back.core.customer.controller;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.crm.back.core.customer.dto.CustomerResponse.CustomerAiSummaryResponse;
import com.crm.back.core.customer.service.CustomerAiService;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CustomerAiTest {

    @Mock
    private CustomerAiService customerAiService;

    @InjectMocks
    private CustomerAiController customerAi;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(customerAi).build();
    }

    @Test
    @DisplayName("GET /api/customers/ai/{id}?teamId={teamId} 호출 시 고객 AI 요약 결과를 반환한다")
    void getCustomerSummary_success() throws Exception {
        // given
        UUID teamId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        CustomerAiSummaryResponse response = CustomerAiSummaryResponse.builder()
                .customerId(customerId)
                .name("홍길동")
                .previousSummary("기존 요약 내용")
                .summary("AI가 생성한 새로운 고객 요약 내용")
                .build();

        given(customerAiService.getCustomerSummary(teamId, customerId)).willReturn(response);

        // when & then
        mockMvc.perform(get("/api/customers/ai/{id}", customerId)
                        .param("teamId", teamId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(customerId.toString()))
                .andExpect(jsonPath("$.name").value("홍길동"))
                .andExpect(jsonPath("$.previousSummary").value("기존 요약 내용"))
                .andExpect(jsonPath("$.summary").value("AI가 생성한 새로운 고객 요약 내용"));
    }
}
