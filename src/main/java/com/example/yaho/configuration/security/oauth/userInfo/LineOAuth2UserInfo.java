package com.example.yaho.configuration.security.oauth.userInfo;

import java.util.Map;

public class LineOAuth2UserInfo extends Oauth2UserInfo {

    public LineOAuth2UserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getId() {
        return valueOf("sub");
    }

    @Override
    public String getName() {
        return valueOf("name");
    }

    @Override
    public String getEmail() {
        return valueOf("email");
    }

    private String valueOf(String key) {
        Object value = attributes.get(key);
        return value == null ? null : value.toString();
    }
}
