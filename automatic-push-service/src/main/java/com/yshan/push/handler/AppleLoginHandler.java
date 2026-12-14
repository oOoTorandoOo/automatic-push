package com.yshan.push.handler;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yshan.common.core.constant.enums.LoginTypeEnum;
import com.yshan.push.dto.apple.AppleUserClaims;
import com.yshan.push.dto.AppUserInfo;
import com.yshan.push.entity.SocialDetails;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.mapper.SocialDetailsMapper;
import com.yshan.push.service.UserInfoService;
import com.yshan.push.service.auth.AppleService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @description: 苹果登录处理器
 */
@Slf4j
@Component("APPLE")
@AllArgsConstructor
public class AppleLoginHandler extends AbstractLoginHandler {

    private final UserInfoService userInfoService;
    private final AppleService appleService;

    private final SocialDetailsMapper socialDetailsMapper;

    /**
     * 通过code 调用qq 获取唯一标识
     * @param code
     * @return
     */
    @Override
    public String identify(String code) {

        try {
            QueryWrapper<SocialDetails> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("type", LoginTypeEnum.APPLE.getType());
            queryWrapper.eq("del_flag", 0);
            SocialDetails socialDetails = socialDetailsMapper.selectOne(queryWrapper);

            if (socialDetails == null) {
                log.error("请先配置apple参数");
                throw new IllegalArgumentException("请先配置apple参数");
            }
            // 通过code 获取openid
            log.info("apple获取openid的code:{}", code);

//            Map<String, Object> map = new HashMap<>();
//            map.put("code", code);
//            map.put("appid", socialDetails.getAppId());
//            R<String> result = appleService.verifyAndGetAppleUserId(code);
//            log.info("调用远程获取apple用户信息结果: {}", JSONUtil.toJsonStr(result));

            String[] codeParts = code.split(StringPool.AT);
            String identityToken = "";
            String nickname = "";
            if(codeParts.length > 1) {
                identityToken = codeParts[0];
                nickname = codeParts[1];
            } else {
                identityToken = code;
            }
            // 1. 验 证 token
            AppleUserClaims claims = appleService.verifyAndGetClaims(identityToken, socialDetails.getAppId());
            log.info("调用远程获取apple用户【{}】信息结果: {}", nickname, JSONUtil.toJsonStr(claims));

            if(claims != null) {
                if(StringUtils.isBlank(nickname)) {
                    nickname = claims.getEmail();
                }
                claims.setNickname(nickname);
                return JSONUtil.toJsonStr(claims);
            } else {
                throw new IllegalArgumentException("获取apple用户信息失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalArgumentException("获取apple用户信息异常");
        }

    }

    /**
     * 获取用户信息
     * @param userClaims
     * @return
     */
    @Override
    public AppUserInfo info(String userClaims) {

        AppleUserClaims claims = JSON.parseObject(userClaims, AppleUserClaims.class);
         //查询微信登陆用户信息
        UserInfo user = userInfoService.getOne(Wrappers.<UserInfo>query().lambda()
                .eq(UserInfo::getUnionid, claims.getUserId())
        );
        if(user != null) {
            return userInfoService.findUserInfo(user);
        } else {
            //手机号未注册，创建新用户
            log.info("苹果 ID 未注册:{},创建新的用户", claims.getUserId());
            return userInfoService.saveOrUpdateByLoginType(LoginTypeEnum.APPLE, claims.getEmail(), "",
                    claims.getNickname(), "", claims.getUserId(), null, claims.getEmail());
        }
    }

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

//    private AppUserInfo createAndSaveAppUserInfo(String openId, String mobile) {
//        return userInfoService.saveOrUpdateByLoginType(LoginTypeEnum.WECHAT, openId, mobile);
//    }

}
