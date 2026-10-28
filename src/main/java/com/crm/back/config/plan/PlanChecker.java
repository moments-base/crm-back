package com.crm.back.config.plan;

import com.crm.back.data.repository.team.PlanType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface PlanChecker {

    PlanType plan() default PlanType.BASIC;
}
