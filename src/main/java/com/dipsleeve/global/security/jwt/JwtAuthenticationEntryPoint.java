package com.dipsleeve.global.security.jwt;

import com.dipsleeve.domains.auth.exception.AuthErrorCode;
import com.dipsleeve.global.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

// 인증이 필요한 주소에 인증 정보 없이(토큰 없음, 만료, 위조) 들어왔을 때 응답을 만들어 주는 담당자.
// 이 시점은 컨트롤러에 가기 전이라 GlobalExceptionHandler가 잡아 주지 못하므로, 여기서 직접 401 JSON을 만든다.
// @Component: 스프링이 하나만 만들어 두고 SecurityConfig에 넣어 줄 수 있게 빈으로 등록한다
// 인증 안 된 요청에 Security 기본 응답 대신, 우리 규칙의 401 + AUTH_401_2 JSON 돌려줌
@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    // 자바 객체(ApiResponse)를 JSON 문자열로 바꿔 주는 도구. 스프링이 만들어 둔 것을 받아 쓴다
    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException {
        AuthErrorCode errorCode = AuthErrorCode.UNAUTHENTICATED;

        // 상태코드 401, 본문은 JSON(한글이 안 깨지도록 UTF-8)으로 응답한다
        response.setStatus(errorCode.getHttpStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // 다른 API 에러와 같은 모양(ApiResponse)으로 만들어서 본문에 쓴다
        response.getWriter()
                .write(objectMapper.writeValueAsString(ApiResponse.error(errorCode.getCode(), errorCode.getMessage())));
    }
}
