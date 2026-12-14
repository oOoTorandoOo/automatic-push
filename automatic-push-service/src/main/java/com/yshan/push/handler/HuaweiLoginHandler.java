package com.yshan.push.handler;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yshan.common.core.constant.enums.LoginTypeEnum;
import com.yshan.push.dto.AppUserInfo;
import com.yshan.push.entity.SocialDetails;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.mapper.SocialDetailsMapper;
import com.yshan.push.service.UserInfoService;
import com.yshan.push.service.auth.HuaweiAccountProfile;
import com.yshan.push.service.auth.HuaweiAccountService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 鸿蒙华为账号登录。客户端传入 uni.login 返回的授权码，服务端向华为换取 OpenID / UnionID。
 */
@Slf4j
@Component("HUAWEI")
@AllArgsConstructor
public class HuaweiLoginHandler extends AbstractLoginHandler {

	private final UserInfoService userInfoService;

	private final HuaweiAccountService huaweiAccountService;

	private final SocialDetailsMapper socialDetailsMapper;

	@Override
	public String identify(String code) {
		if (StringUtils.isBlank(code)) {
			throw new IllegalArgumentException("华为授权码为空");
		}
		log.info("华为账号登录，授权码解码前: {}", code);

		//Base64解码
		String encodeToStringcode = new String(Base64.getDecoder().decode(code), StandardCharsets.UTF_8);
		SocialDetails socialDetails = loadSocialDetails();
		log.info("华为账号登录，授权码解码后: {}", encodeToStringcode);
		HuaweiAccountProfile profile = huaweiAccountService.exchange(encodeToStringcode, socialDetails.getAppId(),
				socialDetails.getAppSecret(), socialDetails.getRedirectUrl());
		log.info("华为账号登录标识已获取, openId长度={}, unionId长度={}", length(profile.getOpenId()),
				length(profile.getUnionId()));
		return JSON.toJSONString(profile);
	}

	@Override
	public AppUserInfo info(String identify) {
		HuaweiAccountProfile profile = JSON.parseObject(identify, HuaweiAccountProfile.class);
		if (profile == null || StringUtils.isBlank(profile.getOpenId())) {
			throw new IllegalArgumentException("华为账号标识无效");
		}

		UserInfo user = findUser(profile);
		if (user != null) {
			if (StringUtils.isBlank(user.getUnionid()) && StringUtils.isNotBlank(profile.getUnionId())) {
				user.setUnionid(profile.getUnionId());
				userInfoService.updateById(user);
			}
			return userInfoService.findUserInfo(user);
		}

		log.info("华为账号未注册, 创建新用户, openId长度={}", profile.getOpenId().length());
		String mobile = availableMobile(profile.getMobile());
		return userInfoService.saveOrUpdateByLoginType(LoginTypeEnum.HUAWEI, profile.getOpenId(), mobile,
				cut(profile.getNickname(), 60), cut(profile.getAvatar(), 200), profile.getUnionId(), 2, null);
	}

	@Override
	public Boolean bind(UserInfo user, String identify) {
		HuaweiAccountProfile profile = JSON.parseObject(identify, HuaweiAccountProfile.class);
		if (profile == null || StringUtils.isBlank(profile.getOpenId())) {
			return false;
		}
		user.setOpenid(profile.getOpenId());
		if (StringUtils.isNotBlank(profile.getUnionId())) {
			user.setUnionid(profile.getUnionId());
		}
		userInfoService.updateById(user);
		return true;
	}

	private SocialDetails loadSocialDetails() {
		QueryWrapper<SocialDetails> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("type", LoginTypeEnum.HUAWEI.getType());
		queryWrapper.eq("del_flag", 0);
		SocialDetails socialDetails = socialDetailsMapper.selectOne(queryWrapper);
		if (socialDetails == null) {
			log.error("请先配置华为账号登录参数");
			throw new IllegalArgumentException("请先配置华为账号登录参数");
		}
		return socialDetails;
	}

	private UserInfo findUser(HuaweiAccountProfile profile) {
		if (StringUtils.isNotBlank(profile.getUnionId())) {
			UserInfo byUnionId = userInfoService.getOne(Wrappers.<UserInfo>lambdaQuery()
				.eq(UserInfo::getUnionid, profile.getUnionId())
				.orderByAsc(UserInfo::getId)
				.last("limit 1"));
			if (byUnionId != null) {
				return byUnionId;
			}
		}
		return userInfoService.getOne(Wrappers.<UserInfo>lambdaQuery()
			.eq(UserInfo::getOpenid, profile.getOpenId())
			.orderByAsc(UserInfo::getId)
			.last("limit 1"));
	}

	private String availableMobile(String mobile) {
		if (StringUtils.isBlank(mobile)) {
			return "";
		}
		UserInfo existed = userInfoService.getByMobile(mobile);
		return existed == null ? mobile : "";
	}

	private String cut(String value, int max) {
		if (value == null || value.length() <= max) {
			return value == null ? "" : value;
		}
		return value.substring(0, max);
	}

	private int length(String value) {
		return value == null ? 0 : value.length();
	}

}
