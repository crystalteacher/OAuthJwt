package com.example.demo.auth;

import com.example.demo.domain.user.Role;
import com.example.demo.domain.user.User;
import com.example.demo.mapper.user.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ■ CustomUserDetailsService
 * ■ loadUserByUsername():
 *      * - Spring Security의 UserDetailsService 인터페이스 구현한 인증 로직
 *      * - 인증 과정 시, 반드시 호출하는 메서드
 *      ■동작 과정):
 *      * username으로 사용자 조회
 *      * 없으면 UsernameNotFoundException 던짐
 *      * 있으면 권한(Role) 조회 후 User에 세팅
 *      * User를 CustomUserDetails로 감싸서 반환
 *      * 이 메서드가 반환하는 객체는 SecurityContext에 로그인 사용자 정보로 저장된다.
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    // loadUserByUsername
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        log.debug("loadUserByUsername 호출됨: {}", username);

        User user;

        // google_ 로 시작하면 provider/providerId 로 분리
        if (username.startsWith("google_")) {
            String providerId = username.replace("google_", "");

            user = userMapper.findByProviderId("google", providerId);
        } else {
            user = userMapper.findByUsername(username);
        }

        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }


        // 권한 조회
        List<Role> roles = userMapper.findRolesByUserId(user.getId());

        List<GrantedAuthority> authorities = roles.stream()
                .map(r -> new SimpleGrantedAuthority(r.getName()))
                .collect(Collectors.toList());
        return new CustomUserDetails(user, authorities);


        /*// 1. 사용자 조회 (DB): username을 가진 사용자 조회
        // 이 시점: 사용자 기본 정보(id, username, password, email, enabled 등)만 조회
        User u = userMapper.findByUsername(username);

        // 2. 사용자 존재 여부 체크
        if (u == null) throw new UsernameNotFoundException("User not found: " + username);

        // 3. 사용자 권한(Role) 조회 후,  User 객체에 설정
        u.setRoles(userMapper.findRolesByUserId(u.getId()));

        // 4. User → CustomUserDetails 변환 (Security 인증 주체로 반환)
        return new CustomUserDetails(u, CustomUserDetails.toAuthorities(u));*/
    }
}