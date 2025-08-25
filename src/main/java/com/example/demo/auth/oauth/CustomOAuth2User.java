package com.example.demo.auth.oauth;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.List;
import java.util.Map;


/**
 * ■ CustomOAuth2User
 * - 어떤 제공자인지 + 그 제공자의 고유 사용자 ID(sub) 같이 들고 다니는 래퍼 클래스
 * - DB 자동가입/연동, 전역 유일 식별, 속성 접근 편의 이후 JWT 발급/권한 부여 흐름도 가볍게 도와준다.
 */
@Getter
public class CustomOAuth2User implements OAuth2User {
    private final OAuth2User delegate;   // Spring이 만들어주는 실제 OAuth2User
    private final String provider;       // "google" 같은 제공자 식별자
    private final String providerId;     // 구글이면 OIDC 'sub' (전역 고유 ID)

    /**
     * 생성자 #1
     * - ClientRegistration 기반
     */
    public CustomOAuth2User(OAuth2User delegate, ClientRegistration clientRegistration) {
        this.delegate = delegate;
        this.provider = clientRegistration.getRegistrationId(); // google, github 등
        this.providerId = (String) delegate.getAttributes().get("sub"); // OIDC 전역 유니크 ID
    }

    /**
     * 생성자 #2
     * - provider, providerId 직접 주입
     */
    public CustomOAuth2User(OAuth2User delegate, String provider, String providerId) {
        this.delegate = delegate;
        this.provider = provider;
        this.providerId = providerId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return delegate.getAuthorities();
    }

    @Override
    public Map<String, Object> getAttributes() {
        return delegate.getAttributes();
    }

    @Override
    public String getName() {
        return provider + ":" + providerId;
    }

    // 편의 메서드
    public String getEmail() {
        return (String) delegate.getAttributes().get("email");
    }

    public String getPicture() {
        return (String) delegate.getAttributes().get("picture");
    }

    public String getFullName() {
        return (String) delegate.getAttributes().get("name");
    }
}






