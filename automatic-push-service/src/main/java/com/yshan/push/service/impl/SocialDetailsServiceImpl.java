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

package com.yshan.push.service.impl;

import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yshan.common.core.constant.CacheConstants;
import com.yshan.common.security.util.SecurityUtils;
import com.yshan.push.dto.AppUserInfo;
import com.yshan.push.entity.SocialDetails;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.handler.LoginHandler;
import com.yshan.push.mapper.SocialDetailsMapper;
import com.yshan.push.mapper.UserInfoMapper;
import com.yshan.push.service.SocialDetailsService;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author Liuzl
 * @date 2018年08月16日
 */
@Slf4j
@AllArgsConstructor
@Service
public class SocialDetailsServiceImpl extends ServiceImpl<SocialDetailsMapper, SocialDetails>
		implements SocialDetailsService {

	private final Map<String, LoginHandler> loginHandlerMap;

	private final CacheManager cacheManager;

	private final UserInfoMapper userInfoMapper;

	/**
	 * 绑定社交账号
	 * 
	 * @param type type
	 * @param code code
	 * @return
	 */
	@Override
	public Boolean bindSocial(String type, String code) {
		LoginHandler loginHandler = loginHandlerMap.get(type);
		// 绑定逻辑
		String identify = loginHandler.identify(code);
		UserInfo user = userInfoMapper.selectById(SecurityUtils.getUser().getId());
		loginHandler.bind(user, identify);

		// 更新緩存
		cacheManager.getCache(CacheConstants.USER_DETAILS_MINI).evict(user.getUsername());
		return Boolean.TRUE;
	}

	/**
	 * 根据入参查询用户信息
	 * 
	 * @param inStr TYPE@code
	 * @return
	 */
	@Override
	public AppUserInfo getUserInfo(String inStr) {
		String[] inStrs = inStr.split(StringPool.AT);
		String type = inStrs[0];
		String loginStr = inStr.substring(type.length() + 1);
		LoginHandler loginHandler = loginHandlerMap.get(type);
		AppUserInfo appUserInfo = loginHandler.handle(loginStr);
		return appUserInfo;
	}

	@Override
	public SocialDetails getByType(String type) {
		return this.getOne(lambdaQuery().eq(SocialDetails::getType, type));
	}
}
