package com.example.demo.controller;

import com.example.demo.auth.CustomUserDetails;
import com.example.demo.auth.jwt.JwtTokenProvider;
import com.example.demo.dto.auth.JwtResponse;
import com.example.demo.dto.auth.LoginRequest;
import com.example.demo.dto.auth.RegisterRequest;
import com.example.demo.mapper.user.UserMapper;
import com.example.demo.domain.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * ■ UserRestController
 * - REST 기반 JWT 인증 (로그인, 회원가입, 내 정보, 토큰 재발급)
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class UserRestController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;


    /**
     * 로그인 (Access + Refresh 토큰 동시 발급)
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Validated @RequestBody LoginRequest req) {

        //1. spring-Security AuthenticationManager 로 인증 수행
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );

        //2. 인증 성공 → JwtTokenProvider 통해 Access/Refresh Token 발급
        String accessToken = tokenProvider.generateAccessToken(auth);
        String refreshToken = tokenProvider.generateRefreshToken(auth);

        //3. 클라이언트에게 JwtResponse (토큰 JSON) 반환
        return ResponseEntity.ok(new JwtResponse(accessToken, refreshToken));
    }


    /**
     * 회원가입 (가입 직후 Access + Refresh 토큰 발급)
     * @Validated →DTO 필드에 @NotBlank, @Email 등의 유효성 검사 실행
     * @RequestBody RegisterRequest req →요청 바디(JSON)를 RegisterRequest DTO로 변환.
     * =결론, 클라이언트가 보낸 **회원가입 정보(JSON)**를 검증하면서 받음.
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Validated @RequestBody RegisterRequest req) {

        // 1-1. DB에서 동일 username이 있는지 검사, 이미 존재하면 400 Bad Request 응답과 함께 에러 메시지 반환
        if (userMapper.findByUsername(req.getUsername()) != null) {
            return ResponseEntity
                    .badRequest().body(Map.of("error", "이미 사용 중인 아이디입니다."));
        }

        // 1-2. 이메일도 중복 체크 /이메일 NULL이 아닌 경우에만 검사/ 중복이면 400 응답 반환.
        if (req.getEmail() != null && userMapper.findByEmail(req.getEmail()) != null) {
            return ResponseEntity
                    .badRequest().body(Map.of("error", "이미 사용 중인 이메일입니다."));
        }


        // 2-1. DB에 저장할 User 도메인 객체 생성
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setName(req.getName());
        u.setEmail(req.getEmail());
        u.setEnabled(1);


        // 2-2. DB에 사용자 정보 저장
        userMapper.insertUser(u);
        //(user_id, role_id) 매핑 정보 삽입.
        // 1L 은 ROLE_USER의 ID라고 가정.
        // ★ u.getId() 가 insert 직후 DB에서 채워져야 정상 동작함.
        // useGeneratedKeys 또는 selectKey 설정 필요함.
        userMapper.insertUserRole(u.getId(), 1L); // 기본 ROLE_USER 부여


        //3. 가입 직후, 바로 로그인된 상태 만들기
        // Authentication 객체를 수동으로 생성
        // ★CustomUserDetails → Spring Security가 요구하는 [UserDetails] 구현체
        // ★toAuthorities(u)   →해당 유저의 권한(Role)을 GrantedAuthority 변환.

        Authentication auth = new UsernamePasswordAuthenticationToken(
                new CustomUserDetails(u, CustomUserDetails.toAuthorities(u)),
                null,
                CustomUserDetails.toAuthorities(u)
        );

        //4. JwtTokenProvider를 사용해, Access Token / Refresh Token 생성.
        // Access Token  → 짧은 만료기간 (보통 30분 ~ 1시간).
        // Refresh Token → 긴 만료기간 (보통 7일 ~ 30일).
        String accessToken = tokenProvider.generateAccessToken(auth);
        String refreshToken = tokenProvider.generateRefreshToken(auth);

        // 가입 성공 시 → 200 OK 응답 + JSON 반환.
        return ResponseEntity.ok(new JwtResponse(accessToken, refreshToken));
    }


    /**
     * 내 정보 조회
     * Spring Security가 현재 인증된 사용자 정보를 [Authentication] 객체에 담아준다.
     * - auth는,
     *  1. (principal) 로그인한 사용자 객체: UserDetails 구현체의 CustomUserDetails
     *  2. (authorities) 사용자 권한 목록: ROLE_USER, ROLE_ADMIN 등
     *  3. (credentials) 비밀번호: JWT 인증 시 null
     */
    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        // 사용자가 로그인하지 않았거나, 토큰이 없거나, 잘못된 경우
        if (auth == null) {
            return ResponseEntity
                    .status(401).body(Map.of("error", "Unauthorized"));
        }
        //성공 시(인증 된 경우) auth.getPrincipal() 반환
        // CustomUserDetails 객체 -> 사용자 정보(아이디,이메일,권한)
        return ResponseEntity.ok(auth.getPrincipal());
    }


    /**
     * Refresh Token을 통한 Access Token 재발급
     * -클라이언트가 Refresh Token을 보내면, 새로운 Access Token을 발급받는 API
     * - Post, /api/auth/refresh
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> request) {

        //1. 요청 바디(JSON)에서  Refresh Token 값을 꺼냄.
        String refreshToken = request.get("refreshToken");

        //2.  Refresh Token 유효성 검사: 토큰이 없거나/만료/위조/서명 불일치...
        if (refreshToken == null || !tokenProvider.validateToken(refreshToken)) {
            return ResponseEntity
                    .status(401)
                    .body(Map.of("error", "Invalid refresh token"));
        }
        //3. 사용자 정보 추출:
        // Refresh Token에서 username을 추출.
        // DB에서 해당 username의 사용자 정보를 조회.
        // 만약, DB에 사용자가 없으면, 401
        String username = tokenProvider.getUsername(refreshToken);
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "User not found"));
        }

        //4. Authentication 객체 생성
        // 인증된 사용자 객체(CustomUserDetails)로 Spring Security Authentication 객체를 만듦.
        // 비밀번호 자리는 필요 없으므로 null.
        // 권한 정보도 함께 주입.
        Authentication auth = new UsernamePasswordAuthenticationToken(
                new CustomUserDetails(user, CustomUserDetails.toAuthorities(user)),
                null,
                CustomUserDetails.toAuthorities(user)
        );

        //5. 새로운 Access Token 발급:
        // Access Token만 새로 발급, Refresh Token은 그대로 유지 (갱신 X).
        String newAccessToken = tokenProvider.generateAccessToken(auth);
        // 최종 응답: 정상 처리 → 새로운 Access Token 반환
        return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
    }
}