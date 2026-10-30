package com.crm.back.config.plan;

import com.crm.back.config.exception.PaymentRequiredException;
import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.PlanType;
import com.crm.back.data.repository.basic.MemberRepository;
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

    private final MemberRepository memberRepository;

    @Around("execution(* *(.., @com.crm.back.config.plan.PlanChecker (*), ..))")
    public Object checkUsablePlan(ProceedingJoinPoint joinPoint) throws Throwable {
        PlanCheck planCheck = planCheck(joinPoint);
        Member member = memberRepository.findById(planCheck.memberId())
                .orElseThrow(() -> new ForbiddenException("해당 유저를 찾을 수 없습니다."));

        if (member.getPlan() == null || !member.getPlan().canAccess(planCheck.requiredPlan())) {
            throw new PaymentRequiredException("현재 플랜으로는 접근할 수 없는 기능입니다.");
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
                    && arguments[index] instanceof UUID memberId) {
                return new PlanCheck(memberId, planChecker.plan());
            }
        }
        throw new IllegalArgumentException("@PlanChecker requires a member ID UUID parameter.");
    }

    private record PlanCheck(UUID memberId, PlanType requiredPlan) {
    }
}
