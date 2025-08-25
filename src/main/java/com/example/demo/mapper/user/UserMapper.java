package com.example.demo.mapper.user;

import com.example.demo.domain.user.User;
import com.example.demo.domain.user.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;


@Mapper
public interface UserMapper {

//-----------■1. 사용자 조회
    // 사용자 조회: findByUsername (username으로 user 테이블에서 사용자 조회)
    User findByUsername(@Param("username")
                        String username);

    // 사용자 조회: findByEmail (email로 조회)
    User findByEmail(@Param("email")
                     String email);

    // 사용자 조회: findByProviderId (OAuth2 로그인 시, 필수/구글 계정 기반 회원가입 확인용)
    // (provider: google/local 등), (providerId: 구글 user id) 기준으로 조회
    User findByProviderId(@Param("provider") String provider,
                          @Param("providerId") String providerId);


//-----------■2. 사용자 등록/수정
    // 사용자 등록: insertUser (새로운 사용자 INSERT / 회원가입 시 사용)
    int insertUser(User user);

    // 사용자 수정: updateUser (사용자 정보 UPDATE / 마이페이지 수정, OAuth2 계정 프로필 업데이트 등)
    int updateUser(User user);


//-----------■3. 권한 매핑
    // 권한 매핑: insertUserRole (user_roles 테이블 사용자와 권한을 매핑하는 INSERT)
    // 예: ROLE_USER 기본 권한 부여, 필요시 ROLE_ADMIN 추가
    int insertUserRole(@Param("userId") Long userId,
                       @Param("roleId") Long roleId);


//-----------■4. 사용자 권한 조회
    // 사용자 권한 조회: findRolesByUserId (특정 사용자<userId>가 가진 모든 권한(Role) 목록 조회)
    // Spring Security의 [UserDetailsService] 구현 시, 필요(로그인 시, 권한 세팅)
    List<Role> findRolesByUserId(@Param("userId")
                                 Long userId);
}








