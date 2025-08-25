package com.example.demo.auth.jwt;

import com.example.demo.auth.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;

/**
   ■ JwtAuthenticationFilter
    - OncePerRequestFilter: 같은 요청에서 한 번만 실행되는 스프링 보안 필터 기본형.
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // 토큰 생성/검증 유틸(tokenProvider)과 DB에서 유저를 꺼내는 서비스(userDetailsService) 의존성.
    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService userDetailsService;



    // doFilterInternal
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 우선 HTTP 헤더 Authorization을 확인.
        String bearer = request.getHeader(HttpHeaders.AUTHORIZATION);
        String token = null;


        // Authorization: Bearer <JWT> 형태면 접두사 제거 후 순수 토큰만 추출.
        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            token = bearer.substring(7);
        } else {
            // ★헤더가 없으면 [쿠키 대안 사용].
            if (request.getCookies() != null) {
                for (Cookie c : request.getCookies()) {
                    //이름이 ACCESS_TOKEN인 쿠키에서 토큰을 꺼냄.
                    // HttpOnly 쿠키로 심어둘 때 유용함.
                    if ("ACCESS_TOKEN".equals(c.getName())) {
                        token = c.getValue();
                        break;
                    }
                }
            }
        }


        /**
            JWT 가 유효하면, 현재 요청 스레드에 SecurityContext에 인증 객체를 심어,
            이후 컨트롤러/메서드 보안에서 로그인된 사용자 인식되도록 한다.
         */
        if (StringUtils.hasText(token) && tokenProvider.validateToken(token)) {

            String username = tokenProvider.getUsername(token);

            UserDetails ud = userDetailsService.loadUserByUsername(username);

            // 스프링 시큐리티 표준 Authentication 객체를 만든다.
            // principal = ud(UserDetails),
            // credentials(null -> 민감정보 보관 안함),
            // authorities(DB에서 가져온 권한 컬렉션)
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(ud, null, ud.getAuthorities());
            //요청 기반 메타데이터(IP,세션 ID 등)을 Details에 채운다.
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            // 인증 객체를 저장하고,
            // 컨트롤러에서 @AuthenticationPrincipal,SecurityContextHolder,@PreAuthorize("hasRole('ADMIN')"
            // 같은 인가 규칙도 동작하게 해준다.
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        filterChain.doFilter(request, response);
    }
}