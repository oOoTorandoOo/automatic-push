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
@Component("WECHAT-H5")
@AllArgsConstructor
public class WechatH5LoginHandler extends AbstractLoginHandler {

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
        queryWrapper.eq("type", LoginTypeEnum.WECHAT.getType());
        queryWrapper.eq("del_flag", 0);
        SocialDetails socialDetails = socialDetailsMapper.selectOne(queryWrapper);
//		SocialDetails socialDetails = appSocialDetailsService.getByType(LoginTypeEnum.MINI_APP.getType());

        if (socialDetails == null) {
            log.error("请先配置微信公众号参数");
            throw new IllegalArgumentException("请先配置微信公众号参数");
        }
        // 通过code 获取openid
        log.info("auth传回的code:{}, 微信公众号获取openid的code:{}", code);

        Map<String, Object> map = new HashMap<>();
        map.put("code", code);
        map.put("appid", socialDetails.getAppId());
        R<String> result = remoteAccessTokenService.getUserinfo(map, SecurityConstants.FROM_IN);
        log.info("调用远程获取微信公众号用户信息结果: {}", JSONUtil.toJsonStr(result));
        if(result.getCode() == 0) {
            return result.getData();
        } else {
            throw new IllegalArgumentException("获取微信公众号用户信息失败");
        }
                //R.ok(JSONObject.toJSONString(wxOAuth2UserInfo)
//        String url = String.format(SecurityConstants.WXGZH_AUTHORIZATION_URL, socialDetails.getAppId(),
//                socialDetails.getAppSecret(), openCode);
//        String result = HttpUtil.get(url);//获取access_token
//        log.info("微信H5响应报文:{}", result);
//        Object obj = JSONUtil.parseObj(result).get("openid");
//        String returnStr = mobile + "|" + obj;
//        return returnStr;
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
        log.info("-------微信公众号的openid: {}", openId);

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
                    .eq(UserInfo::getSourceId, 3)
            );
        }
        if(user != null) {
            return userInfoService.findUserInfo(user);
        } else {
            //手机号未注册，创建新用户
            log.info("微信公众号openId未注册:{},创建新的用户", openId);
            return userInfoService.saveOrUpdateByLoginType(LoginTypeEnum.WECHAT, openId, "",
                    wxOAuth2UserInfo.getNickname(), wxOAuth2UserInfo.getHeadImgUrl(), wxOAuth2UserInfo.getUnionId(), 3, null);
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
