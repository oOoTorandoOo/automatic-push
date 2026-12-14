package com.yshan.push.channel;

import com.yshan.push.entity.ChannelAccount;
import com.yshan.push.entity.ChannelPlatform;
import com.yshan.push.vo.OAuthStartVO;

/**
 * 单个渠道的能力：发起绑定（含应用凭证校验）、OAuth callback、发布帖子。
 * {@link #platformCode()} 必须与 tb_channel_platform.platform_code 的存储值一致。
 * 未配置凭据或官方调用失败时不得伪造成功。
 */
public interface ChannelService {

    String buildAuthorizeUrl(ChannelPlatform platform, PlatformAppCredentials cred,
                             String state, String codeVerifier);

    OAuthStartVO startAuthorize(String platformCode, Integer userId);

    String handleCallback(String platformCode, Integer userId, String code, String state, String error, String errorDescription);

    OAuthTokenResult getOauthToken(ChannelPlatform platform, PlatformAppCredentials cred,
                                   String code, String codeVerifier, String redirectUri);

    String platformCode();

    OfficialPublishResult publish(ChannelAccount account, String title, String body, boolean isPublic);
}
