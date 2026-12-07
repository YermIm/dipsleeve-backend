package com.dipsleeve.global.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Swagger(API 문서) 설정. 화면에 Authorize 버튼을 만들어, 입력한 토큰을 요청 헤더에 자동으로 붙이게 한다
@Configuration
public class SwaggerConfig {

    // 아래 두 곳(인증 방식 등록, 적용)에서 같은 이름을 써야 연결된다
    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        // 인증 방식: Authorization: Bearer {토큰} 형태로 보낸다
        // 토큰을 입력할 때 "Bearer "는 빼고 토큰 값만 넣으면 Swagger가 알아서 붙인다
        SecurityScheme bearerScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        return new OpenAPI()
                // 위 인증 방식을 "bearerAuth"라는 이름으로 등록한다
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME_NAME, bearerScheme))
                // 모든 API에 이 인증 방식을 적용한다 (토큰을 넣어 두면 모든 요청에 헤더가 붙는다)
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME));
    }
}
