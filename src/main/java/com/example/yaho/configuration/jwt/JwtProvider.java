package com.example.yaho.configuration.jwt;

import com.example.yaho.configuration.constants.ConstJwt;

import io.jsonwebtoken.io.Decoders;
import tools.jackson.core.JacksonException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;


import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtProvider {

    private final ConstJwt constJwt;
    private SecretKey secretKey;
    private final ObjectMapper objectMapper;


    public JwtProvider(ObjectMapper objectMapper, ConstJwt constJwt) {
        this.objectMapper = objectMapper;
        this.constJwt = constJwt;
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(constJwt.getSecretKey()));
    }

    public String createAccessToken(JwtUserDetails  jwtUserDetails) {
        return createToken(jwtUserDetails, constJwt.getAccessTokenValidityMilliseconds());
    }

    public String createRefreshToken(JwtUserDetails  jwtUserDetails) {
        return createToken(jwtUserDetails, constJwt.getRefreshTokenValidityMilliseconds());
    }

    public String createToken(JwtUserDetails  jwtUserDetails, long expirationMillis) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMillis);

        return Jwts.builder()
                //header
                .header().type(constJwt.getBearerFormat())
                .and()

                //payload
                .issuer(constJwt.getIssuer())
                //.subject(subject)
                .issuedAt(now)
                .expiration(expiry)
                .claim(constJwt.getClaimKey(), makeClaimByUserToJson(jwtUserDetails))

                //signature
                .signWith(secretKey)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // jwt claim을 역직렬화
    public JwtUserDetails getUserDetails(String token) {
        String userDetailsJson = parseClaims(token).get(constJwt.getClaimKey(), String.class);
        try {
            return objectMapper.readValue(userDetailsJson, JwtUserDetails.class);
        } catch (JacksonException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid user details claim", e);
        }
    }

    public String resolveToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (constJwt.getAccessTokenCookieName().equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    public Cookie createAccessTokenCookie(String token) {
        Cookie cookie = new Cookie(constJwt.getAccessTokenCookieName(), token);
        cookie.setPath(constJwt.getAccessTokenCookiePath());
        cookie.setMaxAge(constJwt.getAccessTokenCookieValiditySeconds());
        cookie.setHttpOnly(true);
        return cookie;
    }

    public Cookie createRefreshTokenCookie(String token) {
        Cookie cookie = new Cookie(constJwt.getRefreshTokenCookieName(), token);
        cookie.setPath(constJwt.getRefreshTokenCookiePath());
        cookie.setMaxAge(constJwt.getRefreshTokenCookieValiditySeconds());
        cookie.setHttpOnly(true);
        return cookie;
    }


    private String makeClaimByUserToJson(JwtUserDetails jwtUserDetails) {
        try {
            return objectMapper.writeValueAsString(jwtUserDetails);
            //TODO: 아래 런타임에러는 추후에 고칠것
        } catch (JacksonException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "토큰 생성 에러 발생" );
        }
    }
}
