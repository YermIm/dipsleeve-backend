package com.dipsleeve.global.config;

import com.dipsleeve.global.security.jwt.JwtAuthenticationEntryPoint;
import com.dipsleeve.global.security.jwt.JwtAuthenticationFilter;
import com.dipsleeve.global.security.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// 보안 규칙을 한곳에 모아 설정하는 클래스: 어떤 주소를 열어 둘지, 어떤 필터를 끼울지, 막힐 때 어떻게 응답할지 정한다
// @Configuration: 스프링이 시작할 때 이 클래스를 읽어서 아래 @Bean 메서드들로 설정을 만든다
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    // 토큰 검증에 쓰는 도구. 필터를 만들 때 넣어 준다
    private final JwtProvider jwtProvider;
    // 인증이 안 된 요청에 401 응답을 만들어 주는 담당자
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // csrf: 브라우저의 로그인 쿠키를 악용한 공격을 막는 기능. 우리는 쿠키(세션) 대신 토큰을 쓰고
        //       토큰은 브라우저가 자동으로 보내지 않으므로 이 공격이 해당되지 않아 끈다
        http.csrf(csrf -> csrf.disable())
                // STATELESS: 서버가 로그인 상태(세션)를 기억하지 않는다. 요청마다 토큰으로 신원을 확인한다
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 인증이 안 된 요청이 막힐 때 jwtAuthenticationEntryPoint가 401 JSON으로 응답한다
                // (컨트롤러에 가기 전이라 GlobalExceptionHandler가 못 잡아서 따로 지정)
                .exceptionHandling(exception -> exception.authenticationEntryPoint(jwtAuthenticationEntryPoint))
                // 주소별 접근 규칙. 위에서부터 차례로 맞는 규칙을 적용하므로 구체적인 규칙을 앞에, 나머지 전체를 뒤에 둔다
                // permitAll: 토큰 없이도 접근 가능 (Swagger 문서, 회원가입/로그인)
                // anyRequest().authenticated(): 위에서 열어 준 곳 외의 모든 주소는 인증된 사용자만 접근 가능
                .authorizeHttpRequests(auth -> auth.requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/auth/**")
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                // 우리 JWT 필터를 Security의 기본 로그인 필터(UsernamePasswordAuthenticationFilter)보다 앞에 끼워 넣는다
                // @Component 대신 new로 만든 이유: 스프링이 필터를 자동 등록하면서 중복 실행되는 것을 막기 위해
                .addFilterBefore(new JwtAuthenticationFilter(jwtProvider), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // 비밀번호를 해시하고 비교하는 도구. 스프링이 하나만 만들어 두고 필요한 곳(회원가입, 로그인)에 넣어 준다.
    // 사용: passwordEncoder.encode("원본")으로 저장용 해시를 만들고,
    //      passwordEncoder.matches("입력값", "저장된 해시")로 로그인 시 일치 여부를 확인한다.
    // 반환 타입을 PasswordEncoder(규격)로 둬서, 나중에 알고리즘을 바꿔도 쓰는 쪽은 고치지 않아도 된다.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
