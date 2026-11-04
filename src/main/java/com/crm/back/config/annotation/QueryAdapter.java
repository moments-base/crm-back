package com.crm.back.config.annotation;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Service
@Target(ElementType.TYPE)
@Transactional(readOnly = true)
@Retention(RetentionPolicy.RUNTIME)
public @interface QueryAdapter {
}
