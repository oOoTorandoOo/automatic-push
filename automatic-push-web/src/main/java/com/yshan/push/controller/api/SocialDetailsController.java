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

import cn.hutool.core.collection.CollUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lchj.wx.feign.RemoteAccessTokenService;
import com.lchj.wx.param.MiniappLoginParam;
import com.yshan.common.core.constant.SecurityConstants;
import com.yshan.common.core.constant.enums.LoginTypeEnum;
import com.yshan.common.core.util.R;
import com.yshan.common.core.util.ValidGroup;
import com.yshan.common.excel.annotation.ResponseExcel;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.common.security.annotation.Inner;
import com.yshan.push.mapper.SocialDetailsMapper;
import com.yshan.push.service.SocialDetailsService;
import com.yshan.push.dto.AppUserInfo;
import com.yshan.push.entity.SocialDetails;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/appsocial")
@AllArgsConstructor
@Tag(description = "social", name = "三方账号管理模块")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class SocialDetailsController {

	private final SocialDetailsService socialDetailsService;
	private final SocialDetailsMapper socialDetailsMapper;
	private final RemoteAccessTokenService remoteAccessTokenService;


	/**
	 * @return
	 */
	@GetMapping("/getOpenId")
	public R getOpenI(String code) {
		SocialDetails condition = new SocialDetails();
		condition.setType(LoginTypeEnum.MINI_APP.getType());
		QueryWrapper<SocialDetails> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("type", LoginTypeEnum.MINI_APP.getType());
		queryWrapper.eq("del_flag", 0);
		SocialDetails socialDetails = socialDetailsMapper.selectOne(queryWrapper);
		if (socialDetails == null) {
			return R.failed("请先配置小程序信息");
		}

		String url = String.format(SecurityConstants.MINI_APP_AUTHORIZATION_CODE_URL, socialDetails.getAppId(),
				socialDetails.getAppSecret(), code);
		String result = HttpUtil.get(url);
		log.info("微信小程序响应报文:{}", result);

		Object obj = JSONUtil.parseObj(result).get("openid");
		return R.ok(obj.toString());

	}

	@Inner(value = false)
	@PostMapping("/miniapp/phone")
	public R getUserPhone(@RequestBody MiniappLoginParam loginParam) {
		SocialDetails condition = new SocialDetails();
		condition.setType(LoginTypeEnum.MINI_APP.getType());
		QueryWrapper<SocialDetails> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("type", LoginTypeEnum.MINI_APP.getType());
		queryWrapper.eq("del_flag", 0);
		SocialDetails socialDetails = socialDetailsMapper.selectOne(queryWrapper);
		if (socialDetails == null) {
			return R.failed("请先配置小程序信息");
		}
		String appCode = socialDetails.getAppId();

		R result = remoteAccessTokenService.getMiniappUserPhone(appCode, loginParam, SecurityConstants.FROM_IN);
		log.info("调用微信服务获取小程序手机号接口，返回报文：{}", JSONObject.toJSONString(result));
		if(result.getCode() != 0) {
			return R.failed(result.getMsg());
		}

		return R.ok(result.getData());

	}

	/**
	 * 社交登录账户简单分页查询
	 * @param page 分页对象
	 * @param appSocialDetails 社交登录
	 * @return
	 */
	@GetMapping("/page")
	public R getSocialDetailsPage(Page page, SocialDetails appSocialDetails) {
		return R.ok(socialDetailsService.page(page, Wrappers.query(appSocialDetails)));
	}

	/**
	 * 信息
	 * @param id id
	 * @return R
	 */
	@GetMapping("/{id}")
	public R getinfo(@PathVariable("id") Long id) {
		return R.ok(socialDetailsService.getById(id));
	}

	/**
	 * 保存
	 * @param appSocialDetails
	 * @return R
	 */
	@SysLog("保存三方信息")
	@PostMapping
	@PreAuthorize("@pms.hasPermission('app_social_details_add')")
	public R save(@Valid @RequestBody SocialDetails appSocialDetails) {
		return R.ok(socialDetailsService.save(appSocialDetails));
	}

	/**
	 * 修改
	 * @param appSocialDetails
	 * @return R
	 */
	@SysLog("修改三方信息")
	@PutMapping
	@PreAuthorize("@pms.hasPermission('app_social_details_edit')")
	public R updateById(@Validated({ ValidGroup.Update.class }) @RequestBody SocialDetails appSocialDetails) {
		socialDetailsService.updateById(appSocialDetails);
		return R.ok(Boolean.TRUE);
	}

	/**
	 * 删除
	 * @param ids
	 * @return R
	 */
	@SysLog("删除三方信息")
	@DeleteMapping
	@PreAuthorize("@pms.hasPermission('app_social_details_del')")
	public R removeById(@RequestBody Long[] ids) {
		return R.ok(socialDetailsService.removeBatchByIds(CollUtil.toList(ids)));
	}

	/**
	 * 通过社交账号、手机号查询用户、角色信息
	 * @param inStr appid@code
	 * @return
	 */
	@Inner
	@GetMapping("/info/{inStr}")
	public R getUserInfo(@PathVariable String inStr) {
		AppUserInfo userInfo = socialDetailsService.getUserInfo(inStr);
		return R.ok(userInfo);
//		if(userInfo != null) {
//		} else {
//			return R.failed("用户不存在");
//		}
	}

	/**
	 * 绑定社交账号
	 * @param state 类型
	 * @param code code
	 * @return
	 */
	@PostMapping("/bind")
	public R bindSocial(String state, String code) {
		return R.ok(socialDetailsService.bindSocial(state, code));
	}

	/**
	 * 导出
	 */
	@GetMapping("/export")
	@ResponseExcel
	public List<SocialDetails> export(SocialDetails appSocialDetails) {
		return socialDetailsService.list(Wrappers.query(appSocialDetails));
	}

}
