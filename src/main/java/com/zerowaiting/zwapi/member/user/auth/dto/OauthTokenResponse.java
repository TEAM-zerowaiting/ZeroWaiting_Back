package com.zerowaiting.zwapi.member.user.auth.dto;

public interface OauthTokenResponse {
    String getTokenType();
    String getAccessToken();
    Long getExpiresIn();
    String getRefreshToken();
    Long getRefreshTokenExpiresIn();
    String getScope();
}
