package com.yshan.push.handler;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lchj.wx.feign.RemoteAccessTokenService;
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
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component("WECHAT-APP")
@AllArgsConstructor
public class WechatAppLoginHandler extends AbstractLoginHandler {

    private final UserInfoService userInfoService;
    private final RemoteAccessTokenService remoteAccessTokenService;

    private final SocialDetailsMapper socialDetailsMapper;

    /**
     * APP登录传入code
     *
     * <p>
     * 通过code 调用qq 获取唯一标识
     * @param code
     * @return
     */
    @Override
    public String identify(String code) {
        QueryWrapper<SocialDetails> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", LoginTypeEnum.WECHAT_APP.getType());
        queryWrapper.eq("del_flag", 0);
        SocialDetails socialDetails = socialDetailsMapper.selectOne(queryWrapper);

        if (socialDetails == null) {
            log.error("请先配置微信APP登录参数");
            throw new IllegalArgumentException("请先配置微信APP登录参数");
        }
        // 通过code 获取openid
        log.info("auth传回的code:{}", code);

        Map<String, Object> map = new HashMap<>();
        map.put("code", code);
        map.put("appid", socialDetails.getAppId());
        R<String> result = remoteAccessTokenService.getUserinfo(map, SecurityConstants.FROM_IN);
        log.info("调用远程获取微信APP登录用户信息结果: {}", JSONUtil.toJsonStr(result));
        if(result.getCode() == 0) {
            return result.getData();
        } else {
            throw new IllegalArgumentException("获取微信App登录用户信息失败");
        }

    }

    /**
     * openId 获取用户信息
     * @param openIdStr
     * @return
     */
    @Override
    public AppUserInfo info(String openIdStr) {

        WxOAuth2UserInfo wxOAuth2UserInfo = JSONUtil.toBean(openIdStr, WxOAuth2UserInfo.class);


        String openId = wxOAuth2UserInfo.getOpenid();
        log.info("-------微信APP登录的openid: {}", openId);

        //查询微信登陆用户信息
        //先通过 unionId 查询用户信息，如果没有unionId，则通过 openId 查询用户信息
        UserInfo user = null;
        if(StringUtils.isNotBlank(wxOAuth2UserInfo.getUnionId())) {
            user = userInfoService.getOne(Wrappers.<UserInfo>query().lambda()
                    .eq(UserInfo::getUnionid, wxOAuth2UserInfo.getUnionId())
                    .orderByAsc(UserInfo::getId)
                    .last("limit 1")
            );
        } else {
            user = userInfoService.getOne(Wrappers.<UserInfo>query().lambda()
                    .eq(UserInfo::getOpenid, openId)
                    .eq(UserInfo::getSourceId, 2)
            );
        }
        if(user != null) {
            return userInfoService.findUserInfo(user);
        } else {
            //手机号未注册，创建新用户
            log.info("微信APP登录openId未注册:{},创建新的用户", openId);
            return userInfoService.saveOrUpdateByLoginType(LoginTypeEnum.WECHAT, openId, "",
                    wxOAuth2UserInfo.getNickname(), wxOAuth2UserInfo.getHeadImgUrl(), wxOAuth2UserInfo.getUnionId(), 2, null);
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
