package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * ■ UserController
 * - 사용자 페이지 (마이페이지 예시)
 */
@Controller
public class UserController {

    @GetMapping("/users/mypage")
    public String mypage(Authentication authentication) {
        // 인증된 사용자 정보는 JSP에서 sec 태그 대신 request.getUserPrincipal() 등을 사용하거나
        // 모델 바인딩을 추가 구현 가능
        return "user/mypage";
    }
}