package com.example.demo.auth.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;


/**
 * ■ JwtAccessDeniedHandler
 - AccessDeniedHandler 구현
 - AccessDeniedHandler: 로그인은 했으나 접근 권한이 없는 경우 호출됨 (403 Forbidden)
 */

public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    // handle(): 로그인은 했으나 접근 권한이 없는 경우 호출됨 (403 Forbidden)
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN); // HTTP 403
        response.setContentType(MediaType.APPLICATION_JSON_VALUE); //JSON
        Map<String, Object> body = new HashMap<>();
        body.put("error", "Forbidden");
        body.put("message", accessDeniedException.getMessage());
        new ObjectMapper().writeValue(response.getOutputStream(), body);
    }
}