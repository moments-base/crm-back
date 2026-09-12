package com.crm.back;

import com.crm.back.core.auth.service.AuthService;
import com.crm.back.core.customer.dto.CustomerRequest.CustomerCreateRequest;
import com.crm.back.core.customer.dto.CustomerRequest.CustomerUpdateRequest;
import com.crm.back.core.customer.dto.CustomerResponse;
import com.crm.back.core.customer.service.CustomerService;
import com.crm.back.data.entity.Customer;
import com.crm.back.data.entity.Member;
import com.crm.back.data.entity.Role;
import com.crm.back.data.entity.Team;
import com.crm.back.data.entity.TeamMember;
import com.crm.back.data.repository.CustomerRepository;
import com.crm.back.data.repository.MemberRepository;
import com.crm.back.data.repository.TeamMemberRepository;
import com.crm.back.data.repository.TeamRepository;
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

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private AuthService authService;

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
        List<CustomerResponse> companyCustomers = customerService.getCustomers("오픈CRM", null);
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
        List<CustomerResponse> remainingCustomers = customerService.getCustomers("오픈CRM(주)", null);
        assertThat(remainingCustomers).isEmpty();
    }

    @Test
    @Transactional
    @DisplayName("회원 생성 시 가상 Team 및 TeamMember 자동 생성 검증")
    void testMemberDefaultTeamCreation() {
        // 1. Create Member
        Member member = Member.builder()
                .email("test.user@example.com")
                .name("홍길동")
                .provider("GOOGLE")
                .providerId("google-12345")
                .role(Role.ROLE_MEMBER)
                .build();
        Member savedMember = memberRepository.save(member);

        // 2. Auto-create default team
        Team defaultTeam = authService.createDefaultTeamForMember(savedMember);
        assertThat(defaultTeam.getId()).isNotNull();
        assertThat(defaultTeam.getName()).isEqualTo("홍길동의 기본 팀");

        // 3. Verify TeamMember mapping
        List<TeamMember> teamMembers = teamMemberRepository.findByMember(savedMember);
        assertThat(teamMembers).hasSize(1);
        assertThat(teamMembers.get(0).getTeam().getId()).isEqualTo(defaultTeam.getId());
        assertThat(teamMembers.get(0).getMember().getId()).isEqualTo(savedMember.getId());
    }

    @Test
    @Transactional
    @DisplayName("한 명의 Member가 여러 Team에 속할 수 있는 N:M 매핑 검증")
    void testMemberMultipleTeams() {
        // 1. Create Member
        Member member = Member.builder()
                .email("multi.team@example.com")
                .name("이순신")
                .provider("GOOGLE")
                .providerId("google-99999")
                .role(Role.ROLE_MEMBER)
                .build();
        Member savedMember = memberRepository.save(member);

        // 2. Create multiple Teams
        Team team1 = teamRepository.save(Team.builder().name("영업 1팀").build());
        Team team2 = teamRepository.save(Team.builder().name("글로벌 사업팀").build());

        teamMemberRepository.save(TeamMember.builder().member(savedMember).team(team1).build());
        teamMemberRepository.save(TeamMember.builder().member(savedMember).team(team2).build());

        // 3. Verify Member belongs to both teams
        List<TeamMember> memberTeams = teamMemberRepository.findByMember(savedMember);
        assertThat(memberTeams).hasSize(2);
        assertThat(memberTeams).extracting(tm -> tm.getTeam().getName())
                .containsExactlyInAnyOrder("영업 1팀", "글로벌 사업팀");
    }

    @Test
    @Transactional
    @DisplayName("Customer와 Team 연동 및 팀별 고객 조회 검증")
    void testCustomerTeamAssociation() {
        // 1. Create Team
        Team team = teamRepository.save(Team.builder().name("전략기획팀").build());

        // 2. Create Customer linked to Team
        CustomerCreateRequest customerReq = CustomerCreateRequest.builder()
                .name("강감찬")
                .companyName("고려상사")
                .email("gamchan@korea.com")
                .phone("010-7777-8888")
                .memo("전략 파트너사")
                .teamId(team.getId())
                .build();
        CustomerResponse createdCustomer = customerService.createCustomer(customerReq);

        assertThat(createdCustomer.getId()).isNotNull();
        assertThat(createdCustomer.getTeamId()).isEqualTo(team.getId());
        assertThat(createdCustomer.getTeamName()).isEqualTo("전략기획팀");

        // 3. Search customers by Team
        List<CustomerResponse> teamCustomers = customerService.getCustomers(null, team.getId());
        assertThat(teamCustomers).hasSize(1);
        assertThat(teamCustomers.get(0).getName()).isEqualTo("강감찬");
        assertThat(teamCustomers.get(0).getTeamName()).isEqualTo("전략기획팀");
    }
}

