package com.zerowaiting.zwapi.member.user.auth.dto;

public interface OauthLoginResponse {
    String getId();
    String getProvider();
    String getAccessToken();
    String getRefreshToken();
}
