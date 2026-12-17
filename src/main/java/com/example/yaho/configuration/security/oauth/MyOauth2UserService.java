package com.example.yaho.configuration.security.oauth;

import com.example.yaho.application.user.UserRepository;
import com.example.yaho.configuration.enumCode.EnumConvertUtils;
import com.example.yaho.configuration.enumCode.model.user.EnumLoginType;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.configuration.security.oauth.userInfo.Oauth2UserInfo;
import com.example.yaho.configuration.security.oauth.userInfo.Oauth2UserInfoFactory;
import com.example.yaho.entity.user.Users;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    private final Oauth2UserInfoFactory oauth2UserInfoFactory;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        processUser(registrationId, oauth2User.getAttributes());
        return oauth2User;
    }

    public void processUser(String registrationId, Map<String, Object> attributes) {
        log.info("OAuth login requested for registrationId: {}", registrationId);

        EnumLoginType loginType = EnumConvertUtils.ofCode(EnumLoginType.class, registrationId);
        if (loginType == null) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("unsupported_login_type"),
                    "Unsupported social login type: " + registrationId
            );
        }

        Oauth2UserInfo userInfo = oauth2UserInfoFactory.getOauth2UserInfo(loginType, attributes);
        if (userInfo == null) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("unsupported_login_type"),
                    "Unsupported social login type: " + registrationId
            );
        }

        String email = userInfo.getEmail();
        String name = userInfo.getName();
        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("missing_email"),
                    "The social provider did not return an email address."
            );
        }

        String safeName = (name == null || name.isBlank()) ? registrationId + "_user"
                : (name.length() > 20 ? name.substring(0, 20) : name);
        String phonePrefix = registrationId.substring(0, 1).toUpperCase() + "_";
        String dummyPhone = phonePrefix + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

        Users user = userRepository.findByEmail(email).orElseGet(() -> userRepository.save(Users.builder()
                .role(EnumUserRole.USER)
                .name(safeName)
                .email(email)
                .password("")
                .phone(dummyPhone)
                .point(0)
                .status(true)
                .loginType(loginType)
                .build()));

        if (Boolean.FALSE.equals(user.getStatus())) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("account_disabled"),
                    "Disabled accounts cannot sign in with a social provider."
            );
        }
    }
}
