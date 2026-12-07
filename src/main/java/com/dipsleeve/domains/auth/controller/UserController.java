package com.dipsleeve.domains.auth.controller;

import com.dipsleeve.domains.auth.application.dto.response.MyInfoResponse;
import com.dipsleeve.domains.auth.application.service.UserService;
import com.dipsleeve.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 사용자 정보 관련 요청을 받는 입구. /users로 시작하는 주소는 인증(토큰)이 필요하다
// (/auth/**만 permitAll이라, 여기 주소들은 SecurityConfig의 anyRequest().authenticated()에 걸린다)
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // GET /users/me: 로그인한 사용자의 내 정보 조회
    // @AuthenticationPrincipal: 인증 필터가 SecurityContext에 넣어 둔 사용자 id를 꺼내 준다
    // 토큰이 없거나 유효하지 않으면 이 메서드까지 오지 않고 EntryPoint가 401로 응답한다
    @GetMapping("/me")
    public ApiResponse<MyInfoResponse> getMyInfo(@AuthenticationPrincipal Long userId) {
        return ApiResponse.success(userService.getMyInfo(userId));
    }
}
