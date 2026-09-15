package com.crm.back.secret.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.crm.back.data.entity.basic.Role;

/**
 * 인증된 회원 정보를 컨트롤러 메서드 매개변수(Member)에 주입하는 어노테이션입니다.
 * 비로그인 시 401 Unauthorized 예외가 발생하며,
 * role 속성이 지정된 경우 해당 권한(예: ROLE_ADMIN)을 검증하여 불일치 시 403 Forbidden 예외가 발생합니다.
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuthMember {
    Role role() default Role.ROLE_MEMBER;
}
