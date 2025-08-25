package com.example.demo.auth.oauth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;


/**
 * OAuth2FailureHandler - OAuth2 로그인 실패 시 동작하는 실패 처리기
    implements AuthenticationFailureHandler
 - 사용자가 동의 취소, 불일치, 클라이언트 설정 오류, 토큰 교환 실패..
 - 인증이 성립하지 못했을 때 호출된다.
 */

@Slf4j
@Component
public class OAuth2FailureHandler implements AuthenticationFailureHandler {
    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception)
            throws IOException{

        // 1) 실패 원인 로그 기록
        log.error("OAuth2 Login Failed: {}", exception.getMessage(), exception);

        // 2) 에러 코드 파라미터 부여
        // 프론트에서 error 파라미터를 읽어 UI에 표시 가능
        response.sendRedirect("/auth/login?error=oauth2");
    }
}
