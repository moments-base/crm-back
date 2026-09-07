package com.crm.back.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI crmOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("NextCRM B2B Sales & Customer Lifecycle API")
                        .description("B2B 영업 파이프라인(Sales Pipeline Funnel)과 고객 생애주기 관리(Customer Lifecycle) REST API 명세서")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("김민우 (대표)")
                                .email("minwoo.kim@nextcrm.kr")));
    }
}
