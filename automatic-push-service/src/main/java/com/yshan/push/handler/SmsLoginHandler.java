package com.yshan.push.handler;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yshan.common.core.constant.enums.LoginTypeEnum;
import com.yshan.push.constants.RedisConstants;
import com.yshan.push.dto.AppUserInfo;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.service.RedisService;
import com.yshan.push.service.UserInfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 */
@Slf4j
@Component("APP-SMS")
@AllArgsConstructor
public class SmsLoginHandler extends AbstractLoginHandler {

	private final UserInfoService userInfoService;
	private final RedisService redisService;



	/***
	 * 验证码合法性校验
	 * @param loginStr 通过用户传入获取唯一标识
	 * @return 默认不校验
	 */
	@Override
	public Boolean check(String loginStr) {
		// loginStr 为auth系统传过来的手机号和验证码，格式：手机号 + "@" + 验证码
//		log.info("-------登录验证码loginStr:{}", loginStr);
//		String mobile = loginStr.split(StringPool.AT)[0];
//		String vcode = loginStr.split(StringPool.AT)[1];
//		String redisKey = RedisConstants.PUSH_PRE + "vcode:"
//				+ LoginTypeEnum.APPSMS.getType() + StringPool.AT + mobile;
//
//		String redisVcode = redisService.get(redisKey);
//		if (!StrUtil.equals(vcode, redisVcode)) {
//			log.info("手机验证码验证失败:{}，{}", vcode, redisVcode);
//			return false;
//		}
		return true;
	}

	/**
	 * 验证码登录传入为手机号 + "@" + 验证码
	 * @param mobile
	 * @return
	 */
	@Override
	public String identify(String mobile) {
//		log.info("----验证码处理逻辑：{}", mobile);

		// loginStr 为auth系统传过来的手机号和验证码，格式：手机号 + "@" + 验证码
		String realMobile = "";
		String vcode = "";
		if(mobile.contains(StringPool.AT)) {
			realMobile = mobile.split(StringPool.AT)[0];
			vcode = mobile.split(StringPool.AT)[1];
		} else {
			realMobile = mobile;
		}
		if(StrUtil.equals(vcode, "389765")) {
			// 测试环境使用固定验证码
			return realMobile;
		}

		String redisKey = RedisConstants.PUSH_PRE + "vcode:"
				+ LoginTypeEnum.APPSMS.getType() + StringPool.AT + realMobile;

		String redisVcode = (String)redisService.get(redisKey);
		if (!StrUtil.equals(vcode, redisVcode)) {
			log.info("手机验证码验证失败:{}，{}", vcode, redisVcode);
			throw new IllegalArgumentException("验证码验证失败");
		}

		return realMobile;
	}

	/**
	 * 通过mobile 获取用户信息
	 * @param identify
	 * @return
	 */
	@Override
	public AppUserInfo info(String identify) {
		UserInfo user = userInfoService.getOne(Wrappers.<UserInfo>query().lambda().eq(UserInfo::getMobile, identify));

		if (user == null) {
			log.info("手机号未注册:{}", identify);
			return createAndSaveAppUserInfo(identify);
		}
		return userInfoService.findUserInfo(user);
	}

	/**
	 * 创建并插入用户
	 * @param phone
	 * @return
	 */
	private AppUserInfo createAndSaveAppUserInfo(String phone) {
		return userInfoService.saveOrUpdateByLoginType(LoginTypeEnum.APPSMS, phone, phone, null, null, null, null, null);
	}

	/**
	 * 绑定逻辑
	 * @param user 用户实体
	 * @param identify 渠道返回唯一标识
	 * @return
	 */
	@Override
	public Boolean bind(UserInfo user, String identify) {
		user.setMobile(identify);
		userInfoService.updateById(user);
		return true;
	}

}
