/*
 *    Copyright (c) 2018-2025, lengleng All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: lengleng (wangiegie@gmail.com)
 */

package com.yshan.push.handler;

import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lchj.wx.feign.RemoteAccessTokenService;
import com.lchj.wx.param.MiniappLoginParam;
import com.yshan.common.core.constant.SecurityConstants;
import com.yshan.common.core.constant.enums.LoginTypeEnum;
import com.yshan.common.core.util.R;
import com.yshan.push.dto.AppUserInfo;
import com.yshan.push.entity.SocialDetails;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.mapper.SocialDetailsMapper;
import com.yshan.push.service.UserInfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * <p>
 * 微信小程序
 */
@Slf4j
@Component("APP-MINI")
@AllArgsConstructor
public class MiniAppLoginHandler extends AbstractLoginHandler {

	private final UserInfoService userInfoService;
	private final RemoteAccessTokenService remoteAccessTokenService;

	private final SocialDetailsMapper socialDetailsMapper;

	/**
	 * 小程序登录传入code
	 * 小程序登陆时，分两种情况，一种是直接使用code 登陆，一种是使用code 获取手机号登陆
	 * 	code登陆获取openid，作为唯一标识，然后通过openid 去查询用户信息
	 *  手机号登陆，是通过code 获取手机号，然后通过手机号去查询用户信息
	 *
	 *  如果是第二种情况，登陆请求aush服务时，传惨mobile的格式为：mobile=APP-MINI@phoneNum|5b0f2f22a4923eca919c5683bd62ff378c17c855446a2b9d8fa14a08e5885bcd
	 *  所以auth通过feign接口验证用户的时候，会传回@之后的数据：phoneNum|5b0f2f22a4923eca919c5683bd62ff378c17c855446a2b9d8fa14a08e5885bcd
	 *  这里通过code调用微信接口获取openid时，需要把|后面的code 取出来, 然后实现openid和手机号的绑定
	 *
	 * 如果使用了获取手机号登陆的方式，则是可以直接拿到用户的手机号的
	 *
	 * <p>
	 * 通过code 调用qq 获取唯一标识
	 * @param code
	 * @return
	 */
	@Override
	public String identify(String code) {
		SocialDetails condition = new SocialDetails();
		condition.setType(LoginTypeEnum.WECHAT.getType());
		QueryWrapper<SocialDetails> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", LoginTypeEnum.MINI_APP.getType());
		queryWrapper.eq("del_flag", 0);
		SocialDetails socialDetails = socialDetailsMapper.selectOne(queryWrapper);

		if (socialDetails == null) {
			log.error("请先配置微信小程序登录参数");
			throw new IllegalArgumentException("请先配置微信小程序登录参数");
		}
		// 通过code 获取openid
		log.info("auth传回的code:{}, 微信小程序登录获取openid的code:{}", code);

		// 通过code 获取openid
		String mobile = "";
		String loginCode = "";
		if(code.indexOf("|") > 0) {
			mobile = code.split("\\|")[0];
			loginCode = code.split("\\|")[1];
		}
		log.info("auth传回的code:{}, 微信小程序获取openid的code:{}, {}", code, loginCode);

//		Map<String, Object> map = new HashMap<>();
//		map.put("code", openCode);
//		map.put("appid", socialDetails.getAppId());
//		R<String> result = remoteAccessTokenService.getUserinfo(map, SecurityConstants.FROM_IN);

		MiniappLoginParam miniappLoginParam = new MiniappLoginParam();
		miniappLoginParam.setCode(loginCode);
//		miniappLoginParam.setOpenid(socialDetails.getAppId());
		R<JSONObject> result = remoteAccessTokenService.miniappLogin(socialDetails.getAppId(), miniappLoginParam, SecurityConstants.FROM_IN);
		JSONObject jsonObject = result.getData();
		jsonObject.put("sessionKey", mobile);
		log.info("调用远程获取微信小程序登录用户信息结果: {}", JSONUtil.toJsonStr(jsonObject));
		if(result.getCode() == 0) {
			return JSONUtil.toJsonStr(jsonObject);
		} else {
			throw new IllegalArgumentException("获取微信小程序登录用户信息失败");
		}

	}

//	@Override
//	public String identify(String code) {
//		SocialDetails condition = new SocialDetails();
//		condition.setType(LoginTypeEnum.MINI_APP.getType());
//		QueryWrapper<SocialDetails> queryWrapper = new QueryWrapper<>();
//		queryWrapper.eq("type", LoginTypeEnum.MINI_APP.getType());
//		queryWrapper.eq("del_flag", 0);
//		SocialDetails socialDetails = socialDetailsMapper.selectOne(queryWrapper);
//
//		if (socialDetails == null) {
//			log.error("请先配置微信小程序参数");
//			throw new IllegalArgumentException("请先配置微信小程序参数");
//		}
//		// 通过code 获取openid
//		String mobile = "";
//		String openCode = "";
//		if(code.indexOf("|") > 0) {
//			mobile = code.split("\\|")[0];
//			openCode = code.split("\\|")[1];
//		}
//		log.info("auth传回的code:{}, 微信小程序获取openid的code:{}, {}", code, openCode);
//		String url = String.format(SecurityConstants.MINI_APP_AUTHORIZATION_CODE_URL, socialDetails.getAppId(),
//				socialDetails.getAppSecret(), openCode);
//		String result = HttpUtil.get(url);
//		log.info("微信小程序响应报文:{}", result);
//
//		Object obj = JSONUtil.parseObj(result).get("openid");
//		String returnStr = mobile + "|" + obj;
//		return returnStr;
//	}

	/**
	 * openId 获取用户信息
	 * @param openIdStr
	 * @return
	 */
	@Override
	public AppUserInfo info(String openIdStr) {

		WxMaJscode2SessionResult jscode2Session = JSONUtil.toBean(openIdStr, WxMaJscode2SessionResult.class);

		String mobile = jscode2Session.getSessionKey();
		log.info("-------微信小程序登录的mobile: {}", mobile);

		UserInfo user = userInfoService.getOne(Wrappers.<UserInfo>query().lambda().eq(UserInfo::getMobile, mobile));
		if(user != null) {
			boolean isUpdate = false;
			if(user.getOpenid() == null || user.getOpenid().isEmpty()) {
				user.setOpenid(jscode2Session.getOpenid());
				isUpdate = true;
			}
			if(StringUtils.isBlank(user.getUnionid())) {
				user.setUnionid(jscode2Session.getUnionid());
				isUpdate = true;
			}
			if(isUpdate) {
				userInfoService.updateById(user);
			}

			return userInfoService.findUserInfo(user);
		} else {

			if(StringUtils.isNotBlank(jscode2Session.getUnionid())) {
				user = userInfoService.getOne(Wrappers.<UserInfo>query().lambda()
						.eq(UserInfo::getUnionid, jscode2Session.getUnionid())
						.orderByAsc(UserInfo::getId)
						.last("limit 1")
				);
			} else {
				user = userInfoService.getOne(Wrappers.<UserInfo>query().lambda()
						.eq(UserInfo::getOpenid, jscode2Session.getOpenid())
				);
			}
			if(user != null) {
				//绑定手机号码
				if(StringUtils.isBlank(user.getMobile())) {
					user.setMobile(mobile);
					userInfoService.updateById(user);
				} else if(!user.getMobile().equals(mobile)) {
					//手机号不一致，说明被占用
					log.info("该微信小程序已绑定其他手机号, 当前登录手机号：{}, 用户已绑定手机号:{}", mobile, user.getMobile());
					throw new IllegalArgumentException("该微信小程序已绑定其他手机号");
				} else {
					log.info("该微信小程序已绑定手机号:{}", user.getMobile());
				}
				return userInfoService.findUserInfo(user);
			} else {
				//手机号未注册，创建新用户
				log.info("微信小程序手机号未注册:{},创建新的用户", mobile);
				return userInfoService.saveOrUpdateByLoginType(LoginTypeEnum.MINI_APP, jscode2Session.getOpenid(), mobile,
						null, null, jscode2Session.getUnionid(), 1, null);
			}
		}
	}

//	@Override
//	public AppUserInfo info(String openIdStr) {
//
//		String mobile = "";
//		String openId = "";
//		if(openIdStr.indexOf("|") > 0) {
//			mobile = openIdStr.split("\\|")[0];
//			openId = openIdStr.split("\\|")[1];
//		} else {
//			openId = openIdStr;
//		}
//		log.info("-------手机号: {}, 微信小程序的openid: {}", mobile, openId);
//
//		UserInfo user = userInfoService.getOne(Wrappers.<UserInfo>query().lambda().eq(UserInfo::getMobile, mobile));
//		if(user != null) {
//			if(user.getOpenid() == null || user.getOpenid().isEmpty()) {
//				user.setOpenid(openId);
//				userInfoService.updateById(user);
//			}
//			return userInfoService.findUserInfo(user);
//		} else {
//			user = userInfoService.getOne(Wrappers.<UserInfo>query().lambda().eq(UserInfo::getOpenid, openId));
//			if(user != null) {
//				//绑定手机号码
//				if(StringUtils.isBlank(user.getMobile())) {
//					user.setMobile(mobile);
//					userInfoService.updateById(user);
//				} else if(!user.getMobile().equals(mobile)) {
//					//手机号不一致，说明被占用
//					log.info("该微信小程序已绑定其他手机号:{}", user.getMobile());
//					throw new IllegalArgumentException("该微信小程序已绑定其他手机号");
//				} else {
//					log.info("该微信小程序已绑定手机号:{}", user.getMobile());
//				}
//				return userInfoService.findUserInfo(user);
//			} else {
//				//手机号未注册，创建新用户
//				log.info("微信小程序手机号未注册:{},创建新的用户", mobile);
//				return createAndSaveAppUserInfo(openId, mobile);
//			}
//		}
//	}

	/**
	 * 绑定逻辑
	 * @param user 用户实体
	 * @param identify 渠道返回唯一标识
	 * @return
	 */
	@Override
	public Boolean bind(UserInfo user, String identify) {
		user.setOpenid(identify);
		userInfoService.updateById(user);
		return true;
	}

	private AppUserInfo createAndSaveAppUserInfo(String openId, String mobile, String unionId) {
		return userInfoService.saveOrUpdateByLoginType(LoginTypeEnum.MINI_APP, openId,
				mobile, null, null, unionId, null, null);
	}

}
