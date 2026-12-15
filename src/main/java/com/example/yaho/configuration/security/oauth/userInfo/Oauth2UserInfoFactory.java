package com.example.yaho.configuration.security.oauth.userInfo;

import com.example.yaho.configuration.enumCode.model.user.EnumLoginType;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.example.yaho.configuration.enumCode.model.user.EnumLoginType.GOOGLE;

@Component
public class Oauth2UserInfoFactory {
    public Oauth2UserInfo getOauth2UserInfo(EnumLoginType loginType, Map<String, Object> attributes) {
        return switch(loginType) {

            case GOOGLE -> new GoogleOAuth2UserInfo(attributes);
            default -> null;
        };
    }
}
