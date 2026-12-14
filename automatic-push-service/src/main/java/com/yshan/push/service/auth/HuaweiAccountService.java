package com.yshan.push.service.auth;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 用华为账号授权码换取用户级凭证，再取得 OpenID / UnionID。
 */
@Slf4j
@Service
public class HuaweiAccountService {

	private static final String TOKEN_URL = "https://oauth-login.cloud.huawei.com/oauth2/v3/token";

	private static final String USER_INFO_URL = "https://account.cloud.huawei.com/rest.php?nsp_svc=GOpen.User.getInfo";

	/**
	 * uni-app 鸿蒙华为登录未单独配置回调地址时使用的固定值。
	 */
	private static final String DEFAULT_REDIRECT_URI = "huawei://oauth/callback";

	public HuaweiAccountProfile exchange(String authorizationCode, String clientId, String clientSecret, String redirectUri) {
		if (StringUtils.isBlank(authorizationCode)) {
			throw new IllegalArgumentException("华为授权码为空");
		}
		if (StringUtils.isBlank(clientId) || StringUtils.isBlank(clientSecret)) {
			throw new IllegalArgumentException("请先配置华为账号登录参数");
		}

		JSONObject token = requestToken(authorizationCode, clientId, clientSecret, redirectUri);
		log.info("华为授权码换取凭证响应: {}", token.toJSONString());
		if (token != null && token.containsKey("error") && StringUtils.isBlank(redirectUri)
				&& mentionsRedirect(token)) {
			log.info("华为令牌接口要求回调地址，使用默认回调重试");
			token = requestToken(authorizationCode, clientId, clientSecret, DEFAULT_REDIRECT_URI);
		}
		if (token == null || token.containsKey("error")) {
			String message = token == null ? "华为授权无响应" : firstText(token, "error_description", "error");
			log.error("华为授权码换取凭证失败: {}", message);
			throw new IllegalArgumentException("华为授权失败");
		}

		String accessToken = token.getString("access_token");
		HuaweiAccountProfile profile = new HuaweiAccountProfile();
		if (StringUtils.isNotBlank(accessToken)) {
			fillFromUserInfo(accessToken, profile);
		}
		if (StringUtils.isBlank(profile.getOpenId())) {
			fillFromIdToken(token.getString("id_token"), profile);
		}
		if (StringUtils.isBlank(profile.getOpenId())) {
			throw new IllegalArgumentException("未获取到华为账号标识");
		}
		return profile;
	}

	private JSONObject requestToken(String authorizationCode, String clientId, String clientSecret, String redirectUri) {
		Map<String, Object> form = new LinkedHashMap<>();
		form.put("grant_type", "authorization_code");
		form.put("code", authorizationCode);
		form.put("client_id", clientId);
		form.put("client_secret", clientSecret);
		if (StringUtils.isNotBlank(redirectUri)) {
			form.put("redirect_uri", redirectUri);
		}
		String body = HttpUtil.post(TOKEN_URL, form, 10000);
		if (StringUtils.isBlank(body)) {
			return null;
		}
		return JSON.parseObject(body);
	}

	private void fillFromUserInfo(String accessToken, HuaweiAccountProfile profile) {
		Map<String, Object> form = new LinkedHashMap<>();
		form.put("access_token", accessToken);
		form.put("getNickName", 1);
		String body = HttpUtil.post(USER_INFO_URL, form, 10000);
		if (StringUtils.isBlank(body)) {
			return;
		}
		JSONObject user = JSON.parseObject(body);
		if (user == null || user.containsKey("error")) {
			log.warn("华为用户信息接口失败: {}", user == null ? "空响应" : user.getString("error"));
			return;
		}
		profile.setOpenId(firstText(user, "openID", "openid"));
		profile.setUnionId(firstText(user, "unionID", "unionid"));
		profile.setNickname(user.getString("displayName"));
		profile.setAvatar(user.getString("headPictureURL"));
		String mobile = firstText(user, "purePhoneNumber", "mobileNumber");
		if (mobile != null && mobile.matches("1\\d{10}")) {
			profile.setMobile(mobile);
		}
	}

	private void fillFromIdToken(String idToken, HuaweiAccountProfile profile) {
		JSONObject payload = decodeJwtPayload(idToken);
		if (payload == null) {
			return;
		}
		profile.setOpenId(firstText(payload, "openid", "open_id", "sub"));
		if (StringUtils.isBlank(profile.getUnionId())) {
			profile.setUnionId(firstText(payload, "unionid", "union_id"));
		}
	}

	private JSONObject decodeJwtPayload(String jwt) {
		if (StringUtils.isBlank(jwt)) {
			return null;
		}
		String[] parts = jwt.split("\\.");
		if (parts.length < 2) {
			return null;
		}
		try {
			String payload = parts[1];
			int mod = payload.length() % 4;
			if (mod > 0) {
				payload = payload + "====".substring(mod);
			}
			byte[] decoded = Base64.getUrlDecoder().decode(payload);
			return JSON.parseObject(new String(decoded, StandardCharsets.UTF_8));
		}
		catch (Exception e) {
			log.warn("解析华为 id_token 失败: {}", e.getMessage());
			return null;
		}
	}

	private boolean mentionsRedirect(JSONObject token) {
		String text = (firstText(token, "error_description", "error") + " " + token.getString("sub_error")).toLowerCase();
		return text.contains("redirect");
	}

	private String firstText(JSONObject json, String... keys) {
		if (json == null) {
			return null;
		}
		for (String key : keys) {
			String value = json.getString(key);
			if (StringUtils.isNotBlank(value)) {
				return value;
			}
		}
		return null;
	}

}
