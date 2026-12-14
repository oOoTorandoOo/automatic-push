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

package com.yshan.push.controller.api;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.constant.CommonConstants;
import com.yshan.common.core.constant.enums.LoginTypeEnum;
import com.yshan.common.core.exception.ErrorCodes;
import com.yshan.common.core.util.MsgUtils;
import com.yshan.common.core.util.R;
import com.yshan.common.excel.annotation.RequestExcel;
import com.yshan.common.excel.annotation.ResponseExcel;
import com.yshan.common.security.annotation.Inner;
import com.yshan.common.security.service.HxjUser;
import com.yshan.common.security.util.SecurityUtils;
import com.yshan.push.constants.RedisConstants;
import com.yshan.push.dto.AppUserDTO;
import com.yshan.push.dto.AppUserInfo;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.service.RedisService;
import com.yshan.push.service.UserInfoService;
import com.yshan.push.service.VariableConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * app用户表
 *
 * @author aeizzz
 * @date 2022-12-07 09:52:03
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/appuser")
@Tag(description = "appuser", name = "app用户表管理")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class AppUserController {

	private final UserInfoService userInfoService;
	private final RedisService redisService;
	private final VariableConfigService variableConfigService;

	@PostMapping("/bindCid")
	public R bindCid(@RequestBody Map<String, Object> map) {
		String cid = MapUtil.getStr(map, "cid");
		if(StringUtils.isBlank(cid)) {
			log.info("cid is blank");
			return R.failed("cid不能为空");
		}
		UserInfo userInfo = userInfoService.getById(SecurityUtils.getUser().getId());
		if(userInfo != null) {
			userInfo.setCid(cid);

			userInfoService.update(userInfo);
		}
		return R.ok();
	}

	@Inner
	@GetMapping("/info/{username}")
	public R info(@PathVariable String username) {
		UserInfo user = userInfoService.getOne(Wrappers.<UserInfo>query().lambda().eq(UserInfo::getUsername, username).or()
				.eq(UserInfo::getMobile, username));
		if (user == null) {
			return R.failed(MsgUtils.getMessage(ErrorCodes.APP_USER_USERINFO_EMPTY, username));
		}
		return R.ok(userInfoService.findUserInfo(user));
	}

	/**
	 * 获取当前用户全部信息
	 * @return 用户信息
	 */
//	@Inner(value = false)
	@GetMapping(value = { "/home" })
	public R info() {
		/**
		 * 获取用户信息
		 */
		HxjUser hxjUser = SecurityUtils.getUser();
		String username = hxjUser.getUsername();
//		String username = "13816638134";
		UserInfo user = userInfoService.getOne(Wrappers.<UserInfo>query().lambda().eq(UserInfo::getUsername, username));
		if (user == null) {
			return R.failed(MsgUtils.getMessage(ErrorCodes.SYS_USER_QUERY_ERROR));
		}
		user.setPassword("");// 密码置空
		AppUserInfo appUserInfo = userInfoService.findUserInfo(user);

		/**
		 * 获取持仓/订单/策略等统计信息
		 */
//		LocalDate tradingDay = tradingDayService.getTradingDay();
//		UserStatsDTO userStatsDTO = userInfoService.getUserStatsByStrategyId(hxjUser.getId(), 0, tradingDay);
//		//获取用户的持仓
//		if(user.getIsAutoTrade() == 1) {
//			Long positiongCnt = userPositionDetailService.getValidPositionCount(user.getId());
//			userStatsDTO.setPositionCnt(positiongCnt.intValue());
//		} else {
//			//查询用户订阅数量
//			int subscribeCnt = userSubscribeService.getUserSubscribeCount(user.getId());
//			userStatsDTO.setUserSubscribeCnt(subscribeCnt);
//		}
//
//		//用户站内消息
//		int notifyCnt = userMessageService.countUnread(user.getId(), null);
//		userStatsDTO.setNotifyCnt(notifyCnt);
//
//		appUserInfo.setUserStats(userStatsDTO);

		return R.ok(appUserInfo);
	}

	/**
	 * 分页查询
	 * @param page 分页对象
	 * @param appUserDTO app用户表
	 * @return
	 */
	@Operation(summary = "分页查询", description = "分页查询")
	@GetMapping("/page")
	public R getAppUserPage(Page page, AppUserDTO appUserDTO) {
		return R.ok(userInfoService.getUsersWithRolePage(page, appUserDTO));
	}

	/**
	 * 通过id查询app用户表
	 * @param userId id
	 * @return R
	 */
	@Operation(summary = "通过id查询", description = "通过id查询")
	@GetMapping("/details/{userId}")
	public R getById(@PathVariable("userId") Long userId) {
		return R.ok(userInfoService.selectUserVoById(userId));
	}

	/**
	 * @return R
	 */
	@Operation(summary = "通过userName查询", description = "通过userName查询")
	@GetMapping("/details")
	public R getByUserName(UserInfo user) {
		UserInfo one = userInfoService.getOne(Wrappers.query(user), false);
		return R.ok(one == null ? null : CommonConstants.SUCCESS);
	}

	/**
	 * 新增app用户表
	 * @param appUser app用户表
	 * @return R
	 */
	@Operation(summary = "新增app用户表", description = "新增app用户表")
	@PostMapping
	public R save(@RequestBody AppUserDTO appUser) {
		userInfoService.saveUser(appUser);
		return R.ok();
	}

	/**
	 * 修改app用户表
	 * @param appUser app用户表
	 * @return R
	 */
	@Operation(summary = "修改app用户表", description = "修改app用户表")
	@PutMapping
	public R updateById(@RequestBody AppUserDTO appUser) {
		return R.ok(userInfoService.updateUser(appUser));
	}

	/**
	 * 通过id删除app用户表
	 * @param ids userIds
	 * @return R
	 */
	@Operation(summary = "通过ids删除app用户表", description = "通过ids删除app用户表")
	@DeleteMapping
	public R removeById(@RequestBody Long[] ids) {
		return R.ok(userInfoService.deleteAppUserByIds(ids));
	}

	@PutMapping("/edit")
	public R updateUserInfo(@Valid @RequestBody AppUserDTO userDto) {
//		if (UserTypeEnum.TOC.getStatus().equals(SecurityUtils.getUser().getUserType())) {
//		}

		/**
		 * 修改手机号
		 * 验证短信验证码
		 */
		if(StringUtils.isNotBlank(userDto.getMobileCode())) {

			String redisKey = RedisConstants.PUSH_PRE + "vcode:" + LoginTypeEnum.APPSMS.getType() + StringPool.AT + userDto.getMobile();
			String code = (String)redisService.get(redisKey);
			if(code == null || !StrUtil.equals(code, userDto.getMobileCode())) {
				return R.failed("短信验证码错误");
			}

			/**
			 * 判断修改的手机号是否已经存在
			 */
			UserInfo userInfo = userInfoService.getByMobile(userDto.getMobile());
			if(userInfo != null && !userInfo.getId().equals(SecurityUtils.getUser().getId())) {
				return R.failed("手机号已存在");
			}
		}

		userDto.setId(SecurityUtils.getUser().getId());
		// TOC 以手机号为key
		userDto.setUsername(SecurityUtils.getUser().getUsername());

		return userInfoService.updateUserInfo(userDto);
	}

	@Inner(value = false)
	@PostMapping("/register")
	public R register(@RequestBody AppUserDTO appUser) {
		return userInfoService.registerAppUser(appUser);
	}


	/**
	 * 用户注销接口
	 * @return
	 */
	@PostMapping("/revoke")
	public R revoke() {
		UserInfo userInfo = userInfoService.getById(SecurityUtils.getUser().getId());
		if(userInfo == null) {
			return R.failed("用户不存在");
		}

		userInfo.setStatus(Integer.parseInt(CommonConstants.STATUS_LOCK));
		boolean isSucc = userInfoService.update(userInfo);
//		int index = userInfoService.deleteById(userInfo.getId());
		if(isSucc) {
			return R.ok("注销成功");
		} else {
			return R.failed("注销失败");
		}
	}


}
