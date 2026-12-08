package com.example.yaho.configuration.security.oauth;

import com.example.yaho.application.user.UserMapper;
import com.example.yaho.application.user.UserRepository;
import com.example.yaho.configuration.enumCode.model.user.EnumUserRole;
import com.example.yaho.entity.user.Users;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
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
    private final PasswordEncoder passwordEncoder;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        log.info("registrationId: {}, attributes: {}", registrationId, oAuth2User.getAttributes());

        Map<String, Object> attributes = oAuth2User.getAttributes();
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");

        String safeName = (name == null || name.isBlank()) ? "google_user" : (name.length() > 20 ? name.substring(0, 20) : name);
        String dummyPhone = "G_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        String encodedPassword = passwordEncoder.encode(UUID.randomUUID().toString());

        Users user = userRepository.findByEmail(email).orElseGet(() -> {
            Users newUser = Users.builder()
                    .role(EnumUserRole.USER)
                    .name(safeName)
                    .email(email)
                    .password(encodedPassword)
                    .phone(dummyPhone)
                    .point(0)
                    .status(true)
                    .loginType(registrationId)
                    .build();
            return userRepository.save(newUser);
        });

        return oAuth2User;
    }
}
