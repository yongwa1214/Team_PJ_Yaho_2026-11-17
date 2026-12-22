package com.example.yaho.configuration.security.oauth.userInfo;

import com.example.yaho.configuration.enumCode.model.user.EnumLoginType;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class Oauth2UserInfoFactory {
    public Oauth2UserInfo getOauth2UserInfo(EnumLoginType loginType, Map<String, Object> attributes) {
        return switch(loginType) {

            case GOOGLE -> new GoogleOAuth2UserInfo(attributes);
            case LINE -> new LineOAuth2UserInfo(attributes);
            default -> null;
        };
    }
}
