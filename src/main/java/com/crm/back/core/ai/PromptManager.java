package com.crm.back.core.ai;

import java.lang.reflect.RecordComponent;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class PromptManager {

    private final ObjectMapper objectMapper;

    public String generateJsonSchemaGuide(Class<?> recordClass) {
        try {
            Map<String, String> guideMap = new LinkedHashMap<>();
            if (recordClass.isRecord()) {
                for (RecordComponent rc : recordClass.getRecordComponents()) {
                    Schema schema = rc.getAnnotation(Schema.class);
                    if (schema == null) {
                        try {
                            var field = recordClass.getDeclaredField(rc.getName());
                            schema = field.getAnnotation(Schema.class);
                        } catch (NoSuchFieldException ignored) {
                        }
                    }
                    if (schema == null && rc.getAccessor() != null) {
                        schema = rc.getAccessor().getAnnotation(Schema.class);
                    }

                    String description = (schema != null && !schema.description().isBlank())
                            ? schema.description()
                            : rc.getName();
                    guideMap.put(rc.getName(), description);
                }
            }
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(guideMap);
        } catch (Exception e) {
            log.warn("JSON 가이드 자동 생성 실패, 기본 템플릿 사용", e);
            return "{}";
        }
    }

}
