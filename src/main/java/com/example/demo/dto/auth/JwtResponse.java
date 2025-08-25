package com.example.demo.dto.auth;
import lombok.AllArgsConstructor;
import lombok.Data;


/**
 * ■ DTO - JwtResponse
 *  - AccessToken + RefreshToken 동시 발급 응답 DTO
 */

@Data
@AllArgsConstructor
public class JwtResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";

    public JwtResponse(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }
}