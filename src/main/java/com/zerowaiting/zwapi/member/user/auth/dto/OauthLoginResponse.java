package com.zerowaiting.zwapi.member.user.auth.dto;

public interface OauthLoginResponse {
    Long getId();
    String getProvider();
    String getAccessToken();
    Long getAccessExpiration();
    String getRefreshToken();
    Long getRefreshExpiration();
}
