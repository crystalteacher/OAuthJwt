package com.example.demo.auth.oauth;

import com.example.demo.domain.user.User;
import com.example.demo.mapper.user.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;



/**
 * ■ CustomOAuth2UserService
 - implements OAuth2UserService<OAuth2UserRequest, OAuth2User>
 - 이 인터페이스의 구현은 클라이언트에게 부여된 액세스 토큰을 사용하여
 - UserInfo 엔드포인트에서 최종 사용자(리소스 소유자)의 사용자 속성을 가져오고
 - OAuth2User 형태로 AuthenticatedPrincipal을 반환하는 역할을 한다

 ▼흐름도:
 사용자가 /oauth2/authorization/google 진입 → 구글 인증 성공.
 loadUser가 호출되어 CustomOAuth2User 생성.
 성공 핸들러에서 upsertOAuth2User(customUser) 호출 → DB 계정 확보.
 확보한 계정으로 UserDetails 로딩 후 JWT 발급 → 쿠키/헤더 설정 → 리다이렉트.
 */

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserMapper userMapper;
    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();


    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest)
            throws OAuth2AuthenticationException {
        // (1) 구글/네이버 등 provider에서 유저 정보 가져오기
        OAuth2User oAuth2User = delegate.loadUser(userRequest);

        // (2) provider 식별자 (google, naver, kakao ...)
        String provider = userRequest.getClientRegistration().getRegistrationId();

        // (3) 구글 OIDC는 "sub"이 전역 유일 ID
        String providerId = (String) oAuth2User.getAttributes().get("sub");

        // (4) CustomOAuth2User 래핑
        return new CustomOAuth2User(oAuth2User, provider, providerId);
    }

    /**
     * 최초 로그인시 자동가입 - upsertOAuth2User()
     * (provider, providerId)로 유일 사용자 결정 → 없으면 가입
     */
    public User upsertOAuth2User(CustomOAuth2User o) {
        // 1. 기존 계정 있는지 확인
        User found = userMapper.findByProviderId(o.getProvider(), o.getProviderId());
        if (found != null) {
            return found;
        }

        // 2. 신규 회원 생성
        User newUser = new User();
        newUser.setUsername(o.getProvider() + "_" + o.getProviderId()); // ex. google_123...
        newUser.setPassword(null); // OAuth2는 비밀번호 없음
        newUser.setName(o.getFullName());
        newUser.setEmail(o.getEmail());
        newUser.setEnabled(1);
        newUser.setProvider(o.getProvider());
        newUser.setProviderId(o.getProviderId());
        newUser.setProfileImage(o.getPicture());

        userMapper.insertUser(newUser);

        // 3. 기본 ROLE_USER 부여 (roleId=1 가정)
        userMapper.insertUserRole(newUser.getId(), 1L);

        return newUser;
    }
}