package com.example.demo.auth.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


/**
   * ■ JwtAuthenticationEntryPoint
    - AuthenticationEntryPoint: 로그인하지 않은 사용자가 보호된 리소스에 접근할 때 호출됨 (401 Unauthorized)
*/
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    // commence(): JWT가 없거나, 만료/서명오류 등으로 인증 자체가 성립하지 않을 때 메서드 호출
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException)
            throws IOException {

        //1. HTTP 401 상태코드 설정. (인증이 필요하다 <Unauthorized)>)
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        //2. 응답 본문을 JSON으로 보내겠다는 선언. (application/json)
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        //3. 응답 바디 구성
        Map<String, Object> body = new HashMap<>();
        //간단한 에러 페이로드 구성.
        body.put("error", "Unauthorized");
        //에러 고정 문자열 -> 스프링시큐리티가 던진 예외 메시지
        body.put("message", authException.getMessage());
        //잭슨(ObjectMapper) 으로 맵 -> JSON 직렬화 후, 응답 바디에 바로 씀.
        new ObjectMapper().writeValue(response.getOutputStream(), body);
    }
}







