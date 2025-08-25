package com.example.demo.util;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * (Spring Security + JWT + OAuth2)
 * getCurrentUsername(): 현재 로그인한 사용자 이름(username) 을 조회하는 유틸 클래스
 */
public class SecurityUtil {

    // 현재 인증된 사용자 이름(username)을 가져오는 메서드
    public static String getCurrentUsername() {

        //■Spring-Security의 [SecurityContextHolder]에서 현재 Authentication 객체를 꺼냄
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        //■인증 정보가 없으면 null, 있으면 auth.getName() 반환
        return (auth == null) ? null : auth.getName();
    }
}
