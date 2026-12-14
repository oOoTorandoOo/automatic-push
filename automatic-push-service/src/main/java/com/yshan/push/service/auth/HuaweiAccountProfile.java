package com.yshan.push.service.auth;

import lombok.Data;

/**
 * 华为账号用户标识。OpenID 在当前应用内唯一，UnionID 在同一开发者账号下唯一。
 */
@Data
public class HuaweiAccountProfile {

	private String openId;

	private String unionId;

	private String nickname;

	private String avatar;

	private String mobile;

}
