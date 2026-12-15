package com.example.yaho.configuration.security.oauth.userInfo;

import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public abstract class Oauth2UserInfo {
    protected final Map<String, Object> attributes; //UserInfo JSON > Map

    public abstract String getId(); //유일값 리턴 용도로 쓸 메소드
    public abstract String getName(); //이름 리턴 용도로 쓸 메소드
    public abstract String getEmail(); //이메일 리턴 용도로 쓸 메소드
    // public abstract String getProfileImageUrl(); //프로파일 사진 URL 리턴 용도로 쓸 메소드
}
