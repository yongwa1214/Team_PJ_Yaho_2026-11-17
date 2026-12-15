package com.example.yaho.configuration.security.oauth;

import com.example.yaho.application.user.UserMapper;
import com.example.yaho.application.user.UserRepository;
import com.example.yaho.configuration.enumCode.EnumConvertUtils;
import com.example.yaho.configuration.enumCode.model.user.EnumLoginType;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.entity.user.Users;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MyOauth2UserService extends DefaultOAuth2UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        log.info("registrationId: {}, attributes: {}", registrationId, oAuth2User.getAttributes());

        Map<String, Object> attributes = oAuth2User.getAttributes();
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");

        // 지원하지 않는 소셜 로그인이면 인증 실패로 처리한다. (필터 단계라 BusinessException은 응답으로 변환되지 않는다)
        EnumLoginType loginType = EnumConvertUtils.ofCode(EnumLoginType.class, registrationId);
        if (loginType == null) {
            throw new OAuth2AuthenticationException(new OAuth2Error("unsupported_login_type"), "지원하지 않는 로그인 방식입니다: " + registrationId);
        }

        String safeName = (name == null || name.isBlank()) ? "google_user" : (name.length() > 20 ? name.substring(0, 20) : name);
        String dummyPhone = "G_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);


        Users user = userRepository.findByEmail(email).orElseGet(() -> {
            Users newUser = Users.builder()
                    .role(EnumUserRole.USER)
                    .name(safeName)
                    .email(email)
                    .password("")
                    .phone(dummyPhone)
                    .point(0)
                    .status(true)
                    .loginType(loginType)
                    .build();
            return userRepository.save(newUser);
        });

        return oAuth2User;
    }
}
