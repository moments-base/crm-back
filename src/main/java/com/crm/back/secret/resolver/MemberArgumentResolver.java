package com.crm.back.secret.resolver;

import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.config.exception.OAuthException;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.Role;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.filter.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Slf4j
@Component
public class MemberArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(AuthMember.class)
                && Member.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory
    ) {
        HttpServletRequest request = (HttpServletRequest) webRequest.getNativeRequest();
        Member member = (Member) request.getAttribute(JwtAuthenticationFilter.LOGIN_MEMBER);

        // 1. 비로그인 상태 검사 (401 Unauthorized)
        if (member == null) {
            throw new OAuthException("로그인이 필요한 서비스입니다.");
        }

        // 2. 권한 검사 (ROLE_ADMIN 요구 시 토큰에 포함된 Role로 검증, 불일치 시 403 Forbidden)
        AuthMember authMember = parameter.getParameterAnnotation(AuthMember.class);
        if (authMember != null && authMember.role() == Role.ROLE_ADMIN) {
            if (member.getRole() != Role.ROLE_ADMIN) {
                log.warn("관리자 권한 없는 사용자의 접근 차단 - Member: {} ({}), Role: {}",
                        member.getName(), member.getEmail(), member.getRole());
                throw new ForbiddenException("관리자 권한이 필요한 기능입니다.");
            }
        }

        return member;
    }
}
