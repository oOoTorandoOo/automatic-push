package com.yshan.push.controller.api;

import com.yshan.common.security.annotation.Inner;
import com.yshan.push.factory.ChannelPlatformFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 各平台官方 OAuth 回调。需登录态外可访问，靠 state 校验用户。
 * 经网关完整地址：http://127.0.0.1:9999/push/bind/{platform}/callback
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/bind")
@Tag(description = "bind-callback", name = "发布平台官方授权回调")
public class BindCallbackController {

    private final ChannelPlatformFactory channelPlatformFactory;

    @Inner(value = false)
    @Operation(summary = "官方 OAuth 回调，换票并加密写入 tb_channel_account")
    @GetMapping(value = "/callback/{platform}/{userId}", produces = MediaType.TEXT_HTML_VALUE)
    public String callback(@PathVariable("platform") String platform, @PathVariable("userId") Integer userId,
                           @RequestParam(value = "code", required = false) String code,
                           @RequestParam(value = "state", required = false) String state,
                           @RequestParam(value = "error", required = false) String error,
                           @RequestParam(value = "error_description", required = false) String errorDescription) {
        log.info("接受回调信息：platform={}, userId={}, code={}, state={}, error_description={}",
                platform, userId, code, state, errorDescription);
        try {
            return channelPlatformFactory.get(platform).handleCallback(platform, userId, code, state, error, errorDescription);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("OAuth callback failed: {}", e.getMessage());
            String msg = e.getMessage() == null ? "绑定失败" : e.getMessage();
            return "<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\"><title>绑定失败</title></head>"
                    + "<body style=\"font-family:sans-serif;padding:24px\"><h2>绑定失败</h2><p>"
                    + msg.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                    + "</p></body></html>";
        }
    }
}
