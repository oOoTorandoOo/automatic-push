package com.yshan.push.channel;

import lombok.Data;

@Data
public class PlatformAppCredentials {

    private String username;
    private String clientId;
    private String clientSecret;
    private String callbackUrl;

    public boolean ready() {
        return clientId != null && clientId.trim().length() > 0
                && clientSecret != null && clientSecret.trim().length() > 0;
    }
}
