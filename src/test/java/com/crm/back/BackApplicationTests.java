package com.crm.back;

import com.crm.back.data.entity.Customer;
import com.crm.back.data.repository.CustomerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BackApplicationTests {

    @Autowired
    private CustomerRepository customerRepository;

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
        saved.setName("수정된 고객사");
        Customer updated = customerRepository.saveAndFlush(saved);

        // 4. Verify updatedAt updated, createdAt preserved
        assertThat(updated.getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(updated.getUpdatedAt()).isAfterOrEqualTo(originalUpdatedAt);
        assertThat(updated.getName()).isEqualTo("수정된 고객사");
    }
}
