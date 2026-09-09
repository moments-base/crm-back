package com.crm.back;

import com.crm.back.core.customer.dto.CustomerRequest.CustomerCreateRequest;
import com.crm.back.core.customer.dto.CustomerRequest.CustomerUpdateRequest;
import com.crm.back.core.customer.dto.CustomerResponse;
import com.crm.back.core.customer.service.CustomerService;
import com.crm.back.data.entity.Customer;
import com.crm.back.data.repository.CustomerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BackApplicationTests {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerService customerService;

    @Test
    void contextLoads() {
    }

    @Test
    @DisplayName("Spring Data JPA Auditing 어노테이션 기반 BaseEntity 동작 검증")
    void testBaseEntityAuditing() throws InterruptedException {
        // 1. Create Customer
        Customer customer = Customer.builder()
                .name("테스트 고객사")
                .build();

        Customer saved = customerRepository.save(customer);

        // 2. Verify auto-generated id, createdAt, updatedAt
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getName()).isEqualTo("테스트 고객사");

        LocalDateTime originalCreatedAt = saved.getCreatedAt();
        LocalDateTime originalUpdatedAt = saved.getUpdatedAt();

        // 3. Update Customer
        Thread.sleep(20);
        saved.updateName("수정된 고객사");
        Customer updated = customerRepository.saveAndFlush(saved);

        // 4. Verify updatedAt updated, createdAt preserved
        assertThat(updated.getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(updated.getUpdatedAt()).isAfterOrEqualTo(originalUpdatedAt);
        assertThat(updated.getName()).isEqualTo("수정된 고객사");
    }

    @Test
    @Transactional
    @DisplayName("Customer CRUD 및 companyName 기반 동작 검증")
    void testCustomerCrud() {
        // 1. Create Customer with companyName
        CustomerCreateRequest customerReq = CustomerCreateRequest.builder()
                .name("김철수")
                .companyName("오픈CRM")
                .email("chulsoo@opencrm.com")
                .phone("010-1111-2222")
                .memo("영업 담당자")
                .build();
        CustomerResponse createdCustomer = customerService.createCustomer(customerReq);
        assertThat(createdCustomer.getId()).isNotNull();
        assertThat(createdCustomer.getCompanyName()).isEqualTo("오픈CRM");
        assertThat(createdCustomer.getName()).isEqualTo("김철수");

        // 2. Find Customer by Company Name
        List<CustomerResponse> companyCustomers = customerService.getCustomers("오픈CRM");
        assertThat(companyCustomers).hasSize(1);
        assertThat(companyCustomers.get(0).getName()).isEqualTo("김철수");

        // 3. Update Customer
        CustomerUpdateRequest updateCustomerReq = CustomerUpdateRequest.builder()
                .name("김철수 수석")
                .companyName("오픈CRM(주)")
                .email("chulsoo.kim@opencrm.com")
                .phone("010-9999-8888")
                .memo("승진")
                .build();
        CustomerResponse updatedCustomer = customerService.updateCustomer(createdCustomer.getId(), updateCustomerReq);
        assertThat(updatedCustomer.getName()).isEqualTo("김철수 수석");
        assertThat(updatedCustomer.getCompanyName()).isEqualTo("오픈CRM(주)");

        // 4. Delete Customer
        customerService.deleteCustomer(createdCustomer.getId());
        List<CustomerResponse> remainingCustomers = customerService.getCustomers("오픈CRM(주)");
        assertThat(remainingCustomers).isEmpty();
    }
}
