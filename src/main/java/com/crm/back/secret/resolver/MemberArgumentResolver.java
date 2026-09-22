package com.crm.back.secret.resolver;

import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.data.entity.basic.Role;
import com.crm.back.secret.annotation.AuthMember;
import com.crm.back.secret.dto.AuthMemberData;
import com.crm.back.secret.filter.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class MemberArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(AuthMember.class)
                && AuthMemberData.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory
    ) {
        HttpServletRequest request = (HttpServletRequest) webRequest.getNativeRequest();
        AuthMemberData member = (AuthMemberData) request.getAttribute(JwtAuthenticationFilter.LOGIN_MEMBER);

        // 1. 비로그인 / 토큰 누락 상태 검사 (403 Forbidden)
        if (member == null) {
            throw new ForbiddenException("로그인이 필요한 서비스입니다.");
        }

        // 2. 권한 검사 (ROLE_ADMIN 요구 시 토큰에 포함된 Role로 검증, 불일치 시 403 Forbidden)
        AuthMember authMember = parameter.getParameterAnnotation(AuthMember.class);
        if (authMember != null && authMember.role() == Role.ROLE_ADMIN) {
            if (member.role() != Role.ROLE_ADMIN) {
                log.warn("관리자 권한 없는 사용자의 접근 차단 - Member: {} ({}), Role: {}",
                        member.name(), member.email(), member.role());
                throw new ForbiddenException("관리자 권한이 필요한 기능입니다.");
            }
        }

        return member;
    }
}
