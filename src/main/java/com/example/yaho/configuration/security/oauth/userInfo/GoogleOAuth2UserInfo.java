package com.example.yaho.configuration.security.oauth.userInfo;

import java.util.Map;

public class GoogleOAuth2UserInfo extends Oauth2UserInfo {

    public GoogleOAuth2UserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getId() {
        return attributes.get("sub") == null ? null : attributes.get("sub").toString();
    }

    @Override
    public String getName() {
        return attributes.get("name") == null ? null : attributes.get("name").toString();
    }

    @Override
    public String getEmail() {
        return attributes.get("email") == null ? null : attributes.get("email").toString();
    }


}

