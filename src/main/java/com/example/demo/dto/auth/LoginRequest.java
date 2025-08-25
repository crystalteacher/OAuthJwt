package com.example.demo.dto.auth;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * ■ DTO - LoginRequest
 * - 클라이언트가 보내는 로그인 JSON(username, password)을 받아 유효성 검사까지 한 번에 처리
 * - 사용위치: @RestController 에서, @RequestBody LoginRequest로 바인딩
 */
@Data
public class LoginRequest {
    @NotBlank // @NotBlank (Bean Validation)
    private String username;

    @NotBlank
    private String password;
}