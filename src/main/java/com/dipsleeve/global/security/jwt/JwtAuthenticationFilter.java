package com.dipsleeve.global.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

// 모든 요청이 컨트롤러에 도착하기 전에 거치는 검문소.
// 요청 헤더의 토큰이 유효하면 "이 사용자의 요청"이라고 스프링 시큐리티에 등록한다.
// 토큰이 없거나 유효하지 않아도 여기서 막지 않고 그냥 통과시킨다. (인증 정보가 없는 요청이 되고,
// 로그인이 필요한 주소인지 판단해 401로 막는 일은 SecurityConfig 설정과 EntryPoint가 한다)
// @Component를 붙이지 않는 이유: 붙이면 스프링 부트가 이 필터를 시큐리티 밖의 일반 필터로도 한 번 더 등록한다.
// SecurityConfig에서 직접 만들어 시큐리티 필터 체인에만 넣는다
// OncePerRequestFilter: 요청 하나당 딱 한 번만 실행되는 필터를 만들 때 상속한다

// 토큰 없음 -> token != null에서 걸림
// 토큰 가짜 -> validateToken에서 걸림
// 필터는 아무것도 등록하지 않고 통과, 막는건 시큐리티랑 EntryPoint
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtProvider jwtProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = resolveToken(request);

        // 꺼낸 토큰이 진짜인지 확인 (내용)
        // 토큰이 있고 유효하면(서명이 맞고 만료되지 않음) 토큰 안의 사용자 id를 인증 정보로 등록한다
        if (token != null && jwtProvider.validateToken(token)) {
            Long userId = jwtProvider.getUserId(token);
            // 인증 정보: (누구인지 = 사용자 id, 비밀번호 = 없음, 권한 목록 = 비어 있음)
            // 권한(관리자 등) 구분은 아직 없어서 빈 목록으로 둔다
            Authentication authentication = new UsernamePasswordAuthenticationToken(userId, null, List.of());
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
        }

        // 다음 단계(다른 필터, 컨트롤러)로 요청을 넘긴다. 이 줄이 없으면 요청이 여기서 멈춘다
        filterChain.doFilter(request, response);
    }

    // 헤더에서 토큰을 꺼내기만 함 (형식만)
    // 헤더 "Authorization: Bearer 토큰"에서 토큰 부분만 꺼낸다. 헤더가 없거나 형식이 다르면 null
    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(AUTHORIZATION_HEADER);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return null;
    }
}
