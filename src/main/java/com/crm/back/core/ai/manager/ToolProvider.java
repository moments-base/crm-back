package com.crm.back.core.ai.manager;

import com.crm.back.config.annotation.AiTool;
import com.crm.back.config.annotation.AiMemberId;
import com.crm.back.config.annotation.AiToolParam;
import com.crm.back.config.exception.AiIntegrationException;
import com.crm.back.core.ai.client.OpenAiRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.ApplicationContext;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class ToolProvider implements SmartInitializingSingleton {

    private static final String APPLICATION_BASE_PACKAGE = "com.crm.back";
    private static final String FUNCTION_TYPE = "function";

    private final ApplicationContext applicationContext;
    private final ObjectMapper objectMapper;

    private Map<String, RegisteredTool> registeredTools = Map.of();

    @Getter
    private List<OpenAiRequest.Tool> tools = List.of();

    public ToolProvider(ApplicationContext applicationContext, ObjectMapper objectMapper) {
        this.applicationContext = applicationContext;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterSingletonsInstantiated() {
        Map<String, RegisteredTool> discoveredTools = new LinkedHashMap<>();

        for (String beanName : applicationContext.getBeanDefinitionNames()) {
            Class<?> beanType = applicationContext.getType(beanName);
            if (beanType == null || !beanType.getPackageName().startsWith(APPLICATION_BASE_PACKAGE)) {
                continue;
            }

            Map<Method, AiTool> annotatedMethods = MethodIntrospector.selectMethods(
                    beanType,
                    (MethodIntrospector.MetadataLookup<AiTool>) method ->
                            AnnotatedElementUtils.findMergedAnnotation(method, AiTool.class)
            );
            if (annotatedMethods.isEmpty()) {
                continue;
            }

            Object bean = applicationContext.getBean(beanName);
            annotatedMethods.forEach((method, annotation) ->
                    registerTool(discoveredTools, bean, method, annotation));
        }

        this.tools = discoveredTools.values().stream()
                .map(RegisteredTool::definition)
                .toList();
        this.registeredTools = Map.copyOf(discoveredTools);
        log.info("AI 도구 {}개가 등록되었습니다: {}", tools.size(), registeredTools.keySet());
    }

    public String execute(String toolName, String rawArguments, AiToolContext context) {
        RegisteredTool registeredTool = registeredTools.get(toolName);
        if (registeredTool == null) {
            throw new AiIntegrationException("허용되지 않은 AI 도구 호출입니다: " + toolName);
        }

        try {
            Object[] arguments = resolveArguments(registeredTool.method(), rawArguments, context);
            Object result = registeredTool.method().invoke(registeredTool.bean(), arguments);
            return objectMapper.writeValueAsString(result);
        } catch (IllegalAccessException | JsonProcessingException | IllegalArgumentException e) {
            throw new AiIntegrationException("AI 도구 호출 인자 또는 실행 결과를 변환하지 못했습니다.", e);
        } catch (InvocationTargetException e) {
            throw new AiIntegrationException(
                    "AI 도구 실행 중 오류가 발생했습니다: " + toolName,
                    e.getTargetException()
            );
        }
    }

    private void registerTool(Map<String, RegisteredTool> discoveredTools, Object bean, Method method, AiTool annotation) {
        if (!Modifier.isPublic(method.getModifiers())) {
            throw new IllegalStateException("@AiTool 메서드는 public이어야 합니다: " + method);
        }
        if (!StringUtils.hasText(annotation.name())) {
            throw new IllegalStateException("@AiTool name은 비어 있을 수 없습니다: " + method);
        }
        if (!StringUtils.hasText(annotation.description())) {
            throw new IllegalStateException("@AiTool description은 비어 있을 수 없습니다: " + method);
        }
        if (discoveredTools.containsKey(annotation.name())) {
            throw new IllegalStateException("중복된 AI 도구 이름입니다: " + annotation.name());
        }

        Method invocableMethod = AopUtils.selectInvocableMethod(method, bean.getClass());
        OpenAiRequest.Tool definition = OpenAiRequest.Tool.builder()
                .type(FUNCTION_TYPE)
                .name(annotation.name())
                .description(annotation.description())
                .parameters(createParametersSchema(method))
                .strict(true)
                .build();
        discoveredTools.put(annotation.name(), new RegisteredTool(bean, invocableMethod, definition));
    }

    private Map<String, Object> createParametersSchema(Method method) {
        Map<String, Object> properties = new LinkedHashMap<>();
        List<String> required = new ArrayList<>();

        for (Parameter parameter : method.getParameters()) {
            if (parameter.isAnnotationPresent(AiMemberId.class)) {
                validateMemberIdParameter(parameter);
                continue;
            }

            if (!parameter.isNamePresent()) {
                throw new IllegalStateException(
                        "@AiTool 매개변수 이름을 확인할 수 없습니다. -parameters 설정이 필요합니다: " + method
                );
            }

            AiToolParam metadata = parameter.getAnnotation(AiToolParam.class);
            boolean nullable = metadata != null && !metadata.required();
            if (nullable && parameter.getType().isPrimitive()) {
                throw new IllegalStateException("선택 매개변수는 primitive 타입을 사용할 수 없습니다: " + parameter);
            }

            Map<String, Object> parameterSchema = createTypeSchema(parameter.getParameterizedType());
            if (nullable) {
                parameterSchema = makeNullable(parameterSchema);
            }
            if (metadata != null && StringUtils.hasText(metadata.description())) {
                parameterSchema.put("description", metadata.description());
            }

            properties.put(parameter.getName(), parameterSchema);
            required.add(parameter.getName());
        }

        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        schema.put("properties", properties);
        schema.put("required", required);
        schema.put("additionalProperties", false);
        return schema;
    }

    private Map<String, Object> createTypeSchema(Type type) {
        if (type instanceof ParameterizedType parameterizedType) {
            Type rawType = parameterizedType.getRawType();
            if (rawType instanceof Class<?> rawClass && Collection.class.isAssignableFrom(rawClass)) {
                Map<String, Object> schema = new LinkedHashMap<>();
                schema.put("type", "array");
                schema.put("items", createTypeSchema(parameterizedType.getActualTypeArguments()[0]));
                return schema;
            }
            throw unsupportedType(type);
        }
        if (type instanceof GenericArrayType genericArrayType) {
            Map<String, Object> schema = new LinkedHashMap<>();
            schema.put("type", "array");
            schema.put("items", createTypeSchema(genericArrayType.getGenericComponentType()));
            return schema;
        }
        if (!(type instanceof Class<?> typeClass)) {
            throw unsupportedType(type);
        }
        if (typeClass.isArray()) {
            Map<String, Object> schema = new LinkedHashMap<>();
            schema.put("type", "array");
            schema.put("items", createTypeSchema(typeClass.getComponentType()));
            return schema;
        }
        if (typeClass == String.class || typeClass == Character.class || typeClass == char.class
                || typeClass == UUID.class || typeClass == LocalDate.class
                || typeClass == LocalDateTime.class || typeClass == OffsetDateTime.class
                || typeClass == Instant.class) {
            return schemaWithType("string");
        }
        if (typeClass == byte.class || typeClass == Byte.class
                || typeClass == short.class || typeClass == Short.class
                || typeClass == int.class || typeClass == Integer.class
                || typeClass == long.class || typeClass == Long.class
                || typeClass == BigInteger.class) {
            return schemaWithType("integer");
        }
        if (typeClass == float.class || typeClass == Float.class
                || typeClass == double.class || typeClass == Double.class
                || typeClass == BigDecimal.class) {
            return schemaWithType("number");
        }
        if (typeClass == boolean.class || typeClass == Boolean.class) {
            return schemaWithType("boolean");
        }
        if (typeClass.isEnum()) {
            Map<String, Object> schema = schemaWithType("string");
            schema.put(
                    "enum",
                    Arrays.stream(typeClass.getEnumConstants())
                            .map(constant -> ((Enum<?>) constant).name())
                            .toList()
            );
            return schema;
        }
        throw unsupportedType(type);
    }

    private IllegalStateException unsupportedType(Type type) {
        return new IllegalStateException("지원하지 않는 AI 도구 매개변수 타입입니다: " + type);
    }

    private Map<String, Object> makeNullable(Map<String, Object> originalSchema) {
        Map<String, Object> nullableSchema = new LinkedHashMap<>(originalSchema);
        nullableSchema.put("type", List.of(nullableSchema.get("type"), "null"));
        return nullableSchema;
    }

    private Map<String, Object> schemaWithType(String type) {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", type);
        return schema;
    }

    private Object[] resolveArguments(
            Method method,
            String rawArguments,
            AiToolContext context
    ) throws JsonProcessingException {
        String argumentsJson = StringUtils.hasText(rawArguments) ? rawArguments : "{}";
        JsonNode arguments = objectMapper.readTree(argumentsJson);
        if (arguments == null || !arguments.isObject()) {
            throw new AiIntegrationException("AI 도구 호출 인자는 JSON 객체여야 합니다.");
        }

        Parameter[] parameters = method.getParameters();
        Object[] resolvedArguments = new Object[parameters.length];
        for (int index = 0; index < parameters.length; index++) {
            Parameter parameter = parameters[index];
            if (parameter.isAnnotationPresent(AiMemberId.class)) {
                validateMemberIdParameter(parameter);
                if (context == null || context.memberId() == null) {
                    throw new AiIntegrationException("인증된 회원 정보 없이 AI 도구를 실행할 수 없습니다.");
                }
                resolvedArguments[index] = context.memberId();
                continue;
            }

            AiToolParam metadata = parameter.getAnnotation(AiToolParam.class);
            boolean required = metadata == null || metadata.required();
            JsonNode value = arguments.get(parameter.getName());

            if (value == null || value.isNull()) {
                if (required) {
                    throw new AiIntegrationException("필수 AI 도구 호출 인자가 누락되었습니다: " + parameter.getName());
                }
                resolvedArguments[index] = null;
                continue;
            }

            resolvedArguments[index] = objectMapper.convertValue(
                    value,
                    objectMapper.getTypeFactory().constructType(parameter.getParameterizedType())
            );
        }
        return resolvedArguments;
    }

    private void validateMemberIdParameter(Parameter parameter) {
        if (parameter.getType() != UUID.class) {
            throw new IllegalStateException("@AiMemberId 매개변수는 UUID 타입이어야 합니다: " + parameter);
        }
        if (parameter.isAnnotationPresent(AiToolParam.class)) {
            throw new IllegalStateException("@AiMemberId와 @AiToolParam은 함께 사용할 수 없습니다: " + parameter);
        }
    }

    private record RegisteredTool(Object bean, Method method, OpenAiRequest.Tool definition) {
    }
}
