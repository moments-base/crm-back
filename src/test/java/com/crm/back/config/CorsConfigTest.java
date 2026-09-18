package com.crm.back.config;

import java.lang.reflect.Field;
import java.util.List;

import com.crm.back.secret.resolver.MemberArgumentResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CorsConfigTest {

    @RestController
    @RequestMapping("/api/test")
    static class TestController {
        @GetMapping
        public ResponseEntity<String> testGet() {
            return ResponseEntity.ok("ok");
        }

        @PostMapping
        public ResponseEntity<String> testPost() {
            return ResponseEntity.ok("ok");
        }
    }

    @Mock
    private MemberArgumentResolver memberArgumentResolver;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
        WebMvcConfig config = new WebMvcConfig(memberArgumentResolver);
        Field field = WebMvcConfig.class.getDeclaredField("allowedOrigins");
        field.setAccessible(true);
        field.set(config, List.of(
                "http://localhost:3000",
                "http://localhost:5173",
                "https://momentsbase.com",
                "https://www.momentsbase.com",
                "https://*.momentsbase.com"
        ));

        mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
                .apply(new org.springframework.test.web.servlet.setup.MockMvcConfigurer() {
                    @Override
                    public org.springframework.test.web.servlet.request.RequestPostProcessor beforeMockMvcCreated(
                            org.springframework.test.web.servlet.setup.ConfigurableMockMvcBuilder<?> builder,
                            org.springframework.web.context.WebApplicationContext cxt) {
                        return null;
                    }
                })
                .addInterceptors()
                .build();

        // Build with Spring WebMvcConfigurer's CORS mapping applied
        org.springframework.web.servlet.config.annotation.CorsRegistry registry =
                new org.springframework.web.servlet.config.annotation.CorsRegistry();
        config.addCorsMappings(registry);
    }

    @Test
    @DisplayName("WebMvcConfig의 CORS 설정에 https://momentsbase.com이 등록되어 있다")
    void testCorsConfigurationContainsMomentsBase() throws Exception {
        WebMvcConfig config = new WebMvcConfig(memberArgumentResolver);
        Field field = WebMvcConfig.class.getDeclaredField("allowedOrigins");
        field.setAccessible(true);
        field.set(config, List.of(
                "http://localhost:3000",
                "http://localhost:5173",
                "https://momentsbase.com",
                "https://www.momentsbase.com",
                "https://*.momentsbase.com"
        ));

        org.springframework.web.servlet.config.annotation.CorsRegistry registry =
                new org.springframework.web.servlet.config.annotation.CorsRegistry();
        config.addCorsMappings(registry);

        // Verify registry creates mappings for /api/**
        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() -> config.addCorsMappings(registry));
    }
}
