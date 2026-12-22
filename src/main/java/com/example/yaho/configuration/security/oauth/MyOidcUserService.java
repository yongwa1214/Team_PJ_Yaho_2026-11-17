package com.example.yaho.configuration.security.oauth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MyOidcUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {
    private final MyOauth2UserService myOauth2UserService;
    private final OidcUserService delegate = new OidcUserService();

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = delegate.loadUser(userRequest);
        Map<String, Object> attributes = new LinkedHashMap<>(oidcUser.getIdToken().getClaims());
        if (oidcUser.getUserInfo() != null) {
            attributes.putAll(oidcUser.getUserInfo().getClaims());
        }

        myOauth2UserService.processUser(
                userRequest.getClientRegistration().getRegistrationId(),
                attributes
        );
        return oidcUser;
    }
}
