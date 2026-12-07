package com.dipsleeve.domains.auth.application.dto.response;

import com.dipsleeve.domains.auth.domain.entity.User;
import java.time.LocalDateTime;

// 내 정보 조회 성공 시 data에 담겨 나가는 객체. 비밀번호는 일부러 넣지 않는다.
public record MyInfoResponse(Long id, String email, String nickname, String profileImage, LocalDateTime createdAt) {

    // 엔티티를 응답 객체로 바꾸는 통로. 사용: MyInfoResponse.from(user)
    public static MyInfoResponse from(User user) {
        return new MyInfoResponse(
                user.getId(), user.getEmail(), user.getNickname(), user.getProfileImage(), user.getCreatedAt());
    }
}
