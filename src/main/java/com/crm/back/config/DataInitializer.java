package com.crm.back.config;

import com.crm.back.data.entity.*;
import com.crm.back.data.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PipelineStageRepository pipelineStageRepository;
    private final OrganizationRepository organizationRepository;
    private final DealRepository dealRepository;
    private final ContactRepository contactRepository;
    private final ActivityRepository activityRepository;
    private final PurchaseRepository purchaseRepository;
    private final StageTransitionRepository stageTransitionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (pipelineStageRepository.count() == 0) {
            log.info("Seeding initial CRM data into H2 database...");
            initData();
            log.info("CRM Initial seed completed.");
        }
    }

    @Transactional
    public void resetData() {
        log.info("Resetting CRM database to initial mock dataset...");
        stageTransitionRepository.deleteAll();
        purchaseRepository.deleteAll();
        activityRepository.deleteAll();
        dealRepository.deleteAll();
        contactRepository.deleteAll();
        organizationRepository.deleteAll();
        pipelineStageRepository.deleteAll();

        initData();
        log.info("CRM Database reset complete.");
    }

    private void initData() {
        // 1. Pipeline Stages
        List<PipelineStage> stages = Arrays.asList(
                // Sales
                PipelineStage.builder().id("lead").pipelineId("sales").name("신규 리드").position(0).defaultProbability(0.1).color("#64748b").isWonStage(false).isLostStage(false).maxDaysWarning(7).build(),
                PipelineStage.builder().id("proposal").pipelineId("sales").name("제안").position(1).defaultProbability(0.4).color("#f59e0b").isWonStage(false).isLostStage(false).maxDaysWarning(10).build(),
                PipelineStage.builder().id("negotiation").pipelineId("sales").name("협상").position(2).defaultProbability(0.7).color("#06b6d4").isWonStage(false).isLostStage(false).maxDaysWarning(7).build(),
                PipelineStage.builder().id("won").pipelineId("sales").name("첫 구매").position(3).defaultProbability(1.0).color("#10b981").isWonStage(true).isLostStage(false).build(),
                // Customer
                PipelineStage.builder().id("new").pipelineId("customer").name("신규 고객").position(0).color("#38bdf8").isWonStage(false).isLostStage(false).build(),
                PipelineStage.builder().id("active").pipelineId("customer").name("이용 중").position(1).color("#10b981").isWonStage(false).isLostStage(false).build(),
                PipelineStage.builder().id("repeat").pipelineId("customer").name("반복 고객").position(2).color("#8b5cf6").isWonStage(false).isLostStage(false).build(),
                PipelineStage.builder().id("loyal").pipelineId("customer").name("충성 고객").position(3).color("#ec4899").isWonStage(false).isLostStage(false).build()
        );
        pipelineStageRepository.saveAll(stages);

        // 2. Organizations
        String now = Instant.now().toString();
        List<Organization> orgs = Arrays.asList(
                Organization.builder().id("org-1").name("A스타트업 (넥스트커머스)").website("https://nextcommerce.kr").industry("이커머스 솔루션").employeeCount(35).lifecycleStage("lead").healthStatus("attention").totalRevenue(0L).purchaseCount(0).ownerId("user-1").ownerName("김민우 (대표)").lastInboundAt("2026-09-01T10:00:00Z").lastOutboundAt("2026-09-07T14:30:00Z").lastMeetingAt("2026-09-05T15:00:00Z").createdAt(now).updatedAt(now).build(),
                Organization.builder().id("org-2").name("B테크 (클라우드인사이트)").website("https://cloudinsight.io").industry("B2B SaaS / DevOps").employeeCount(80).lifecycleStage("lead").healthStatus("normal").totalRevenue(0L).purchaseCount(0).ownerId("user-1").ownerName("김민우 (대표)").lastInboundAt("2026-09-03T11:00:00Z").lastOutboundAt("2026-09-06T16:00:00Z").createdAt(now).updatedAt(now).build(),
                Organization.builder().id("org-3").name("C솔루션 (데이터허브)").website("https://datahub.co.kr").industry("빅데이터 AI").employeeCount(15).lifecycleStage("lead").healthStatus("risk").totalRevenue(0L).purchaseCount(0).ownerId("user-1").ownerName("김민우 (대표)").lastInboundAt("2026-08-15T09:00:00Z").lastOutboundAt("2026-08-20T10:00:00Z").createdAt(now).updatedAt(now).build(),
                Organization.builder().id("org-4").name("D엔터프라이즈 (글로벌물류)").website("https://globallogis.com").industry("물류/SCM 솔루션").employeeCount(220).lifecycleStage("customer").customerStage("active").healthStatus("normal").totalRevenue(45000000L).purchaseCount(1).lastPurchaseAt("2026-08-10T10:00:00Z").renewalExpectedAt("2026-10-10T00:00:00Z").lastInboundAt("2026-09-02T13:00:00Z").lastMeetingAt("2026-08-30T14:00:00Z").ownerId("user-1").ownerName("김민우 (대표)").createdAt(now).updatedAt(now).build(),
                Organization.builder().id("org-5").name("E커머스 (패션팩토리)").website("https://fashionfactory.kr").industry("패션 D2C").employeeCount(45).lifecycleStage("customer").customerStage("new").healthStatus("attention").totalRevenue(18000000L).purchaseCount(1).lastPurchaseAt("2026-08-25T11:00:00Z").renewalExpectedAt("2026-09-25T00:00:00Z").lastOutboundAt("2026-09-01T10:00:00Z").ownerId("user-1").ownerName("김민우 (대표)").createdAt(now).updatedAt(now).build(),
                Organization.builder().id("org-6").name("F바이오 (헬스케어랩)").website("https://healthcarelab.co.kr").industry("디지털 헬스케어").employeeCount(60).lifecycleStage("customer").customerStage("repeat").healthStatus("normal").totalRevenue(72000000L).purchaseCount(3).lastPurchaseAt("2026-07-20T09:00:00Z").renewalExpectedAt("2026-11-20T00:00:00Z").lastMeetingAt("2026-09-04T15:30:00Z").ownerId("user-1").ownerName("김민우 (대표)").createdAt(now).updatedAt(now).build(),
                Organization.builder().id("org-7").name("G핀테크 (페이웨이브)").website("https://paywave.financial").industry("핀테크 / 결제").employeeCount(150).lifecycleStage("customer").customerStage("loyal").healthStatus("normal").totalRevenue(130000000L).purchaseCount(4).lastPurchaseAt("2026-08-01T14:00:00Z").renewalExpectedAt("2026-12-01T00:00:00Z").lastInboundAt("2026-09-05T09:30:00Z").ownerId("user-1").ownerName("김민우 (대표)").createdAt(now).updatedAt(now).build()
        );
        organizationRepository.saveAll(orgs);

        // 3. Contacts
        List<Contact> contacts = Arrays.asList(
                Contact.builder().id("con-1").currentOrganizationId("org-1").name("이수진").email("sujin.lee@nextcommerce.kr").phone("010-2345-6789").jobTitle("사업개발팀 팀장").decisionRole("champion").createdAt(now).updatedAt(now).build(),
                Contact.builder().id("con-2").currentOrganizationId("org-2").name("박정훈").email("jh.park@cloudinsight.io").phone("010-3456-7890").jobTitle("CTO / 공동창업자").decisionRole("decision_maker").createdAt(now).updatedAt(now).build(),
                Contact.builder().id("con-3").currentOrganizationId("org-3").name("최동혁").email("dh.choi@datahub.co.kr").phone("010-4567-8901").jobTitle("IT 총괄 이사").decisionRole("blocker").createdAt(now).updatedAt(now).build(),
                Contact.builder().id("con-4").currentOrganizationId("org-4").name("강승원").email("sw.kang@globallogis.com").phone("010-5678-9012").jobTitle("디지털혁신 본부장").decisionRole("decision_maker").createdAt(now).updatedAt(now).build()
        );
        contactRepository.saveAll(contacts);

        // 4. Deals
        List<Deal> deals = Arrays.asList(
                Deal.builder().id("deal-1").organizationId("org-1").primaryContactId("con-1").name("엔터프라이즈 CRM 솔루션 라이선스 도입").stageId("proposal").expectedAmount(24000000L).probability(0.4).expectedCloseDate("2026-09-20").ownerId("user-1").ownerName("김민우 (대표)").nextAction("9월 10일 14시: 제안서 피드백 확인 미팅").nextActionAt("2026-09-10T14:00:00Z").status("open").enteredCurrentStageAt("2026-09-01T09:00:00Z").createdAt(now).updatedAt(now).version(1).build(),
                Deal.builder().id("deal-2").organizationId("org-2").primaryContactId("con-2").name("클라우드 세일즈 자동화 모듈 추가").stageId("negotiation").expectedAmount(48000000L).probability(0.7).expectedCloseDate("2026-09-15").ownerId("user-1").ownerName("김민우 (대표)").nextAction("9월 9일: SLA 보안 검수 최종 협상").nextActionAt("2026-09-09T10:00:00Z").status("open").enteredCurrentStageAt("2026-09-04T10:00:00Z").createdAt(now).updatedAt(now).version(1).build(),
                Deal.builder().id("deal-3").organizationId("org-3").primaryContactId("con-3").name("고객사 리텐션 분석 엔진 파일럿 계약").stageId("lead").expectedAmount(12000000L).probability(0.1).expectedCloseDate("2026-10-15").ownerId("user-1").ownerName("김민우 (대표)").nextAction("후속 연락 재시도 (의사결정권자 확인)").nextActionAt("2026-09-12T11:00:00Z").status("open").enteredCurrentStageAt("2026-08-20T14:00:00Z").createdAt(now).updatedAt(now).version(1).build(),
                Deal.builder().id("deal-4").organizationId("org-4").primaryContactId("con-4").name("글로벌 물류 ERP 연동 라이선스 (첫 구매 성약)").stageId("won").expectedAmount(45000000L).actualAmount(45000000L).probability(1.0).expectedCloseDate("2026-08-10").closedAt("2026-08-10T10:00:00Z").ownerId("user-1").ownerName("김민우 (대표)").status("won").enteredCurrentStageAt("2026-08-10T10:00:00Z").createdAt(now).updatedAt(now).version(2).build()
        );
        dealRepository.saveAll(deals);

        // 5. Purchases
        List<Purchase> purchases = Arrays.asList(
                Purchase.builder().id("pur-1").organizationId("org-4").dealId("deal-4").productName("엔터프라이즈 글로벌 솔루션 연간 라이선스").amount(45000000L).purchasedAt("2026-08-10T10:00:00Z").contractStartedAt("2026-08-10T00:00:00Z").contractEndedAt("2027-08-09T00:00:00Z").renewalExpectedAt("2026-10-10T00:00:00Z").type("first_purchase").build(),
                Purchase.builder().id("pur-2").organizationId("org-5").productName("D2C 맞춤형 CRM 스타터 팩").amount(18000000L).purchasedAt("2026-08-25T11:00:00Z").contractStartedAt("2026-08-25T00:00:00Z").contractEndedAt("2027-08-24T00:00:00Z").renewalExpectedAt("2026-09-25T00:00:00Z").type("first_purchase").build(),
                Purchase.builder().id("pur-3").organizationId("org-6").productName("헬스케어 데이터 보안 확장 팩 (재구매)").amount(36000000L).purchasedAt("2026-07-20T09:00:00Z").contractStartedAt("2026-07-20T00:00:00Z").contractEndedAt("2027-07-19T00:00:00Z").type("repurchase").build(),
                Purchase.builder().id("pur-4").organizationId("org-7").productName("금융 컴플라이언스 전용 연간 패키지").amount(60000000L).purchasedAt("2026-08-01T14:00:00Z").contractStartedAt("2026-08-01T00:00:00Z").contractEndedAt("2027-07-31T00:00:00Z").type("repurchase").build()
        );
        purchaseRepository.saveAll(purchases);

        // 6. Activities
        List<Activity> activities = Arrays.asList(
                Activity.builder().id("act-1").organizationId("org-1").dealId("deal-1").type("meeting").direction("outbound").subject("온라인 제품 데모 및 제안서 질의응답 미팅").content("고객사 측 이수진 팀장 참석. 자동 파이프라인 기능에 큰 관심 보임.").occurredAt("2026-09-05T15:00:00Z").createdBy("김민우 (대표)").build(),
                Activity.builder().id("act-2").organizationId("org-2").dealId("deal-2").type("call").direction("inbound").subject("계약 단가 및 SLA 조항 유선 협의").content("박정훈 CTO와 20분 통화 완료. 4,800만원 선에서 조율 중.").occurredAt("2026-09-06T16:00:00Z").createdBy("김민우 (대표)").build(),
                Activity.builder().id("act-3").organizationId("org-4").dealId("deal-4").type("meeting").direction("outbound").subject("첫 구매 온보딩 킥오프 미팅").content("정상 온보딩 시작 및 전담 매니저 배정 완료.").occurredAt("2026-08-30T14:00:00Z").createdBy("김민우 (대표)").build()
        );
        activityRepository.saveAll(activities);

        // 7. Stage Transitions
        List<StageTransition> transitions = Arrays.asList(
                StageTransition.builder().id("trans-1").entityType("deal").entityId("deal-1").fromStageId("lead").toStageId("proposal").changedBy("김민우 (대표)").changedAt("2026-09-01T09:00:00Z").durationInPreviousStageSeconds(259200L).reason("고객사 제안 요청서 접수 완료").build(),
                StageTransition.builder().id("trans-2").entityType("deal").entityId("deal-2").fromStageId("proposal").toStageId("negotiation").changedBy("김민우 (대표)").changedAt("2026-09-04T10:00:00Z").durationInPreviousStageSeconds(432000L).reason("제안서 승인 및 단가 협상 단계 돌입").build(),
                StageTransition.builder().id("trans-3").entityType("deal").entityId("deal-4").fromStageId("negotiation").toStageId("won").changedBy("김민우 (대표)").changedAt("2026-08-10T10:00:00Z").durationInPreviousStageSeconds(604800L).reason("최종 전자계약 체결 완료 (첫 구매)").build()
        );
        stageTransitionRepository.saveAll(transitions);
    }
}
