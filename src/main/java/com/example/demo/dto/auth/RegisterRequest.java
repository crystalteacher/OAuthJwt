package com.example.demo.dto.auth;

import lombok.Data;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;


/**
 * ■ DTO - RegisterRequest
 * -회원가입 요청을 처리하기 위한 DTO
 * -이 DTO는 회원가입 API 요청에서 클라이언트 → 서버로 전달되는 데이터를 담는 역할.
 * -유효성 검증(Validation) 어노테이션(@NotBlank, @Email)을 통해 잘못된 값이 들어오지 않도록 방지.
 */
@Data
public class RegisterRequest {

    /**
     * @NotBlank: 값이 null, 빈 문자열(""), 공백만 있는 문자열 " " 인 경우 모두 허용하지 않는다.
    - username
    즉, 반드시 값이 채워져 있어야 하는 필드
    회원 아이디에 해당
     */
    @NotBlank
    private String username;


    /**
     * - password
     * 회원 비밀번호 필드.
     * 마찬가지로 공백이나 빈 값 불가.
     */
    @NotBlank
    private String password;

    /**
     * - name
     * 회원의 실제 이름.
     * 입력이 반드시 필요
     */
    @NotBlank
    private String name;

    /**
     * - email
     * 이메일 형식을 검증. (예: abc@naver.com 형태여야 함)
     * @NotBlank는 붙어 있지 않으므로, 입력은 선택 사항(optional)이지만, 입력 시 유효한 이메일 형식이어야 함.
     */
    @Email
    private String email;
}
