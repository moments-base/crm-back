package com.crm.back.config.plan;

import com.crm.back.config.exception.PaymentRequiredException;
import com.crm.back.data.entity.team.TeamUsagePass;
import com.crm.back.data.repository.team.PlanType;
import com.crm.back.data.repository.team.TeamUsagePassRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Parameter;
import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
public class PlanCheckerAspect {

    private final TeamUsagePassRepository teamUsagePassRepository;

    @Around("execution(* *(.., @com.crm.back.config.plan.PlanChecker (*), ..))")
    public Object checkUsablePlan(ProceedingJoinPoint joinPoint) throws Throwable {
        PlanCheck planCheck = planCheck(joinPoint);
        TeamUsagePass usagePass = teamUsagePassRepository.findByTeamId(planCheck.teamId())
                .orElseThrow(() -> new PaymentRequiredException("팀 이용권이 없습니다."));

        if (!usagePass.isValid()) {
            throw new PaymentRequiredException("팀 이용권이 만료되었습니다.");
        }
        if (!usagePass.getPlan().canAccess(planCheck.requiredPlan())) {
            throw new PaymentRequiredException("현재 이용권으로는 접근할 수 없는 기능입니다.");
        }
        return joinPoint.proceed();
    }

    private PlanCheck planCheck(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Parameter[] parameters = signature.getMethod().getParameters();
        Object[] arguments = joinPoint.getArgs();
        for (int index = 0; index < parameters.length; index++) {
            PlanChecker planChecker = parameters[index].getAnnotation(PlanChecker.class);
            if (planChecker != null
                    && arguments[index] instanceof UUID teamId) {
                return new PlanCheck(teamId, planChecker.plan());
            }
        }
        throw new IllegalArgumentException("@PlanChecker requires a UUID parameter.");
    }

    private record PlanCheck(UUID teamId, PlanType requiredPlan) {
    }
}
