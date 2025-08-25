package com.example.demo.auth.oauth;

import com.example.demo.auth.CustomUserDetailsService;
import com.example.demo.auth.jwt.JwtTokenProvider;
import com.example.demo.config.OAuth2Properties;
import com.example.demo.domain.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;


/**
 * OAuth2SuccessHandler
 * - 구글 로그인 성공 직후 실행
 * - 사용자 DB 등록/업데이트 (upsert)
 * - JWT 발급 (Access + Refresh)
 * - 쿠키 저장 및 최종 리다이렉트
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {


    private final CustomOAuth2UserService oAuth2UserService;
    private final CustomUserDetailsService userDetailsService;
    private final JwtTokenProvider tokenProvider;
    private final OAuth2Properties oAuth2Properties; //설정 (/auth/login-success)



    // onAuthenticationSuccess
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        // 1. OAuth2 사용자 정보 추출
        CustomOAuth2User oAuth2User = (CustomOAuth2User) authentication.getPrincipal();
        // 추가 저장(★)
        String provider = oAuth2User.getProvider();   // google
        String providerId = oAuth2User.getProviderId(); // sub 값
        String username = provider + "_" + providerId;
        // 추가 로그(★)
        log.info("OAuth2 로그인 성공: {}", username);


        // 2. 사용자 DB 업서트 (없으면 INSERT, 있으면 UPDATE)
        User user = oAuth2UserService.upsertOAuth2User(oAuth2User);

        // 3.  Spring Security - UserDetails 로드
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());

        // 4. Authentication 객체 생성 (JWT 생성용)
        Authentication jwtAuth =
                new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

        // 5. JWT 발급 (Access + Refresh)
        String accessToken = tokenProvider.generateAccessToken(jwtAuth);
        String refreshToken = tokenProvider.generateRefreshToken(jwtAuth);


        // 6. 쿠키 저장 (HttpOnly + Secure)
            Cookie accessCookie = new Cookie("ACCESS_TOKEN", accessToken);
            accessCookie.setHttpOnly(true);
            accessCookie.setSecure(true); // HTTPS만
            accessCookie.setPath("/");
            accessCookie.setMaxAge(3600); // 1시간
            response.addCookie(accessCookie);

        // 6. 쿠키 저장 (HttpOnly + Secure)
            Cookie refreshCookie = new Cookie("REFRESH_TOKEN", refreshToken);
            refreshCookie.setHttpOnly(true);
            refreshCookie.setSecure(true);
            refreshCookie.setPath("/");
            refreshCookie.setMaxAge(1209600); // 2주
            response.addCookie(refreshCookie);

        // 7. 최종 리다이렉트
        String redirectUri = oAuth2Properties.getRedirectUri();
        log.info("OAuth2 로그인 성공 → {} 로 리다이렉트", redirectUri);
        response.sendRedirect(redirectUri);
    }
}
