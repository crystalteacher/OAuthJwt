package com.example.demo.controller;


import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * ■ AuthController
 * - JSP 기반 Auth Controller (로그인 / 회원가입 / 로그인 성공 페이지)
 */
@Slf4j
@Controller
public class AuthController {

    // 기본 루트로 접속 시 로그인 페이지로 이동
    @GetMapping("/")
    public String home() {
        return "redirect:/auth/login";
    }

    //로그인 페이지
    @GetMapping("/auth/login")
    public String loginPage() {
        return "auth/login"; // /WEB-INF/views/auth/login.jsp
    }

    //회원가입 페이지
    @GetMapping("/auth/register")
    public String registerPage() {
        return "auth/register"; // /WEB-INF/views/auth/register.jsp
    }

    //회원가입 처리 페이지
    @PostMapping("/auth/register")
    public String registerSubmit() {
        log.info("회원가입 요청 처리 완료");
        return "/auth/login-success"; //회원가입 후, 성공페이지로
    }



    //로그인 성공 후 페이지
    @GetMapping("/auth/login-success")
    public String loginSuccessPage() {
        return "redirect:/users/mypage"; //로그인 성공 후, 마이페이지로
    }
}