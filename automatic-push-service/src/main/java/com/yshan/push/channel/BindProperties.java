package com.yshan.push.channel;

import com.yshan.push.constants.PlatformCodes;
import com.yshan.push.entity.ChannelAccount;
import com.yshan.push.service.ChannelAccountService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * 发布平台应用凭证与回调，仅从配置/环境变量读取，不落日志。
 */
@Component
public class BindProperties {

    public static final String DEFAULT_CALLBACK_PREFIX = "http://127.0.0.1:9999/push/bind/callback/";

    private final Environment environment;
    @Autowired
    private ChannelAccountService channelAccountService;

    @Value("${push.bind.callback-base:}")
    private String callbackBase;

    public BindProperties(Environment environment) {
        this.environment = environment;
    }

    public PlatformAppCredentials credentials(String platformCode, Integer userId) {
        String code = normalize(platformCode);
        // String key = code.toLowerCase();
        /**
         * 平台绑定配置从数据库中获取
         * 从tb_channel_account表中获取
         */
        ChannelAccount channelAccount = channelAccountService.getByPlateformAndUserId(platformCode, userId);
        if (channelAccount == null) {
            throw new RuntimeException("未配置平台绑定信息，请联系管理员配置");
        }
        PlatformAppCredentials cred = new PlatformAppCredentials();
        cred.setUsername(channelAccount.getPlatformUserId());
        cred.setClientId(channelAccount.getClientId());
        cred.setClientSecret(channelAccount.getClientSecret());

        String callback = callbackBase + callbackPath(code) + "/" + userId;
        cred.setCallbackUrl(callback);
        return cred;
    }

    public String callbackPath(String platformCode) {
        return normalize(platformCode).toLowerCase();
    }

    public String normalize(String platformCode) {
        return PlatformCodes.apiCode(platformCode);
    }

    private String prop(String key) {
        return environment.getProperty(key);
    }

    private String env(String key) {
        return environment.getProperty(key);
    }

    private String first(String a, String b) {
        if (StringUtils.isNotBlank(a)) {
            return a.trim();
        }
        if (StringUtils.isNotBlank(b)) {
            return b.trim();
        }
        return "";
    }

    private String trimSlash(String base) {
        if (StringUtils.isBlank(base)) {
            return "http://127.0.0.1:9999/push";
        }
        String value = base.trim();
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }
}
