package com.crm.back.core.calender.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.EntityNotFoundException;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.core.calender.dto.CalenderRequest.Create;
import com.crm.back.core.calender.dto.CalenderRequest.Update;
import com.crm.back.core.calender.dto.CalenderRequest.UpdateAiData;
import com.crm.back.core.calender.dto.CalenderResponse;
import com.crm.back.data.entity.basic.Team;
import com.crm.back.data.entity.calender.Calender;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.repository.basic.TeamMemberRepository;
import com.crm.back.data.repository.basic.TeamRepository;
import com.crm.back.data.repository.calender.CalenderRepository;
import com.crm.back.data.repository.customer.CustomerRepository;
import com.crm.back.secret.dto.AuthMemberData;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CalenderService {

    private final CalenderRepository calenderRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamRepository teamRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public CalenderResponse create(UUID teamId, Create request, AuthMemberData authMemberData) {
        validateTeamMembership(teamId, authMemberData.id());
        validatePeriod(request.time(), request.endTime());

        Team team = findTeam(teamId);
        Customer customer = findCustomerIfPresent(teamId, request.customerId());

        Calender calender = Calender.builder()
                .team(team)
                .time(request.time())
                .endTime(request.endTime())
                .customer(customer)
                .title(request.title())
                .content(request.content())
                .build();

        return CalenderResponse.from(calenderRepository.save(calender));
    }

    @Transactional(readOnly = true)
    public List<CalenderResponse> getAll(
            UUID teamId,
            LocalDateTime from,
            LocalDateTime to,
            AuthMemberData authMemberData
    ) {
        validateTeamMembership(teamId, authMemberData.id());
        findTeam(teamId);

        if ((from == null) != (to == null)) {
            throw new IllegalArgumentException("기간 조회 시 from과 to를 모두 입력해야 합니다.");
        }
        if (from != null && !from.isBefore(to)) {
            throw new IllegalArgumentException("조회 시작 일시는 종료 일시보다 이전이어야 합니다.");
        }

        List<Calender> calenders = from == null
                ? calenderRepository.findByTeamIdOrderByTimeAsc(teamId)
                : calenderRepository.findOverlapping(teamId, from, to);

        return calenders.stream().map(CalenderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CalenderResponse get(UUID teamId, UUID calenderId, AuthMemberData authMemberData) {
        return CalenderResponse.from(findCalender(teamId, calenderId, authMemberData));
    }

    @Transactional
    public CalenderResponse update(
            UUID teamId,
            UUID calenderId,
            Update request,
            AuthMemberData authMemberData
    ) {
        Calender calender = findCalender(teamId, calenderId, authMemberData);
        validatePeriod(request.time(), request.endTime());
        Customer customer = findCustomerIfPresent(teamId, request.customerId());

        calender.update(
                request.time(),
                request.endTime(),
                customer,
                request.title(),
                request.content()
        );

        return CalenderResponse.from(calender);
    }

    @Transactional
    public CalenderResponse updateAiData(
            UUID teamId,
            UUID calenderId,
            UpdateAiData request,
            AuthMemberData authMemberData
    ) {
        Calender calender = findCalender(teamId, calenderId, authMemberData);
        calender.updateAiData(
                request.aiSummary(),
                request.aiObjectives(),
                request.aiCustomerStatus()
        );
        return CalenderResponse.from(calender);
    }

    @Transactional
    public CalenderResponse activate(UUID teamId, UUID calenderId, AuthMemberData authMemberData) {
        Calender calender = findCalender(teamId, calenderId, authMemberData);
        calender.activate();
        return CalenderResponse.from(calender);
    }

    @Transactional
    public void delete(UUID teamId, UUID calenderId, AuthMemberData authMemberData) {
        Calender calender = findCalender(teamId, calenderId, authMemberData);
        calenderRepository.delete(calender);
    }

    private Calender findCalender(UUID teamId, UUID calenderId, AuthMemberData authMemberData) {
        validateTeamMembership(teamId, authMemberData.id());
        return calenderRepository.findByIdAndTeamId(calenderId, teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "일정을 찾을 수 없습니다. (ID: " + calenderId + ")"));
    }

    private Team findTeam(UUID teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "팀을 찾을 수 없습니다. (ID: " + teamId + ")"));
    }

    private Customer findCustomerIfPresent(UUID teamId, UUID customerId) {
        if (customerId == null) {
            return null;
        }
        return customerRepository.findByIdAndTeamId(customerId, teamId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "고객을 찾을 수 없습니다. (ID: " + customerId + ")"));
    }

    private void validateTeamMembership(UUID teamId, UUID memberId) {
        if (!teamMemberRepository.existsByTeamIdAndMemberId(teamId, memberId)) {
            throw new ForbiddenException("해당 팀에 대한 접근 권한이 없습니다.");
        }
    }

    private void validatePeriod(LocalDateTime time, LocalDateTime endTime) {
        if (endTime != null && endTime.isBefore(time)) {
            throw new IllegalArgumentException("종료 일시는 시작 일시보다 빠를 수 없습니다.");
        }
    }
}
