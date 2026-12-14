package com.yshan.push.channel;

import lombok.Data;

@Data
public class OAuthStatePayload {

    private Integer userId;
    private Integer tenantId;
    private String platformCode;
    private String codeVerifier;
    private String redirectUri;
}
