package com.dipsleeve.domains.auth.application.service;

import com.dipsleeve.domains.auth.application.dto.response.MyInfoResponse;
import com.dipsleeve.domains.auth.domain.entity.User;
import com.dipsleeve.domains.auth.exception.UserErrorCode;
import com.dipsleeve.domains.auth.repository.UserRepository;
import com.dipsleeve.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// 사용자 정보(조회, 이후 수정·탈퇴 등)를 다루는 곳. 가입·로그인 같은 인증 절차는 AuthService가 맡음.
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // 토큰에서 꺼낸 사용자 id로 내 정보를 조회한다.
    // 토큰은 유효하지만 사용자가 없으면(ex 로그인 후 계정이 삭제됨) 404(USER_404_1)
    public MyInfoResponse getMyInfo(Long userId) {
        User user =
                userRepository.findById(userId).orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));
        // 엔티티를 그대로 내보내지 않고, 비밀번호를 뺀 응답 객체로 바꿔서 돌려준다
        return MyInfoResponse.from(user);
    }
}
