package com.example.demo.auth;
import lombok.Getter;

import com.example.demo.domain.user.Role;
import com.example.demo.domain.user.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import javax.swing.*;
import java.util.Collection;
import java.util.stream.Collectors;


/**
 * ■ CustomUserDetails
 * UserDetails 구현체 → Spring Security가 표준적으로 이해하는 사용자 모델
 * 내부에 도메인 User 를 들고 있고, 권한 컬렉션(authorities) 을 함께 보유
 * 계정 상태 플래그(만료/잠김/사용가능)를 오버라이드로 제공
 */
@Getter
public class CustomUserDetails implements UserDetails {

    /**
        DB 사용자: Spring Security 인증 주체
        로그인 성공 후, SecurityContext에 들어감.
    */
    private final User user;


    /**
         인가(권한 체크)에 쓰일 authorities도 함께 보유
     */
    private final Collection<? extends GrantedAuthority> authorities;


    //생성자
    public CustomUserDetails(User user, Collection<? extends GrantedAuthority> authorities) {
        this.user = user;
        this.authorities = authorities;
    }

    /**
        ■ 계정 상태 플래그(만료/잠김/사용가능)를 오버라이드로 제공
     - Spring Security가 인증 과정에서 반드시 필요한 메서드들
     */

    /**
     getAuthorities(): 권한(Role) 목록
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     getPassword(): 해시된 비밀번호
     */
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /**
     getUsername(): 로그인 아이디(DB username)
     */
    @Override
    public String getUsername() {
        return user.getUsername();
    }

    /**
     isAccountNonExpired(): 계정 만료 여부 (여기선 무조건 true)
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     isAccountNonLocked(): 계정 잠금 여부 (여기선 무조건 true)
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     isCredentialsNonExpired(): 비밀번호 만료 여부 (여기선 무조건 true)
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     isEnabled(): 계정 활성화 여부 → DB의 enabled 값으로 체크
     */
    @Override
    public boolean isEnabled() {
        return user.getEnabled() != null && user.getEnabled() == 1;
    }


    /**
     * ■추가 메서드: getId()
     * - User PK 반환 → 컨트롤러/서비스에서 현재 로그인한 사용자의 ID 접근 가능.
     */
    public Long getId() {
        return user.getId();
    }


    /**
     * ■추가 메서드: toAuthorities(User u)
     * - DB roles → Spring Security 권한 컬렉션 변환.
     * - (여기서, DB에 USER/ADMIN 만 저장되어 있다면 "ROLE_" + name 으로 바꿔줘야 한다.)
     */
    public static Collection<? extends GrantedAuthority> toAuthorities(User u) {
        return u.getRoles().stream()
                .map(Role::getName)//DB의 Role.name (예: "ROLE_USER")
                .map(org.springframework.security.core.authority.SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }
}