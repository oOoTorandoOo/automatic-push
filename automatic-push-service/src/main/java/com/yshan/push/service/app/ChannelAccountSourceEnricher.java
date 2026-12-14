//package com.yshan.push.service.app;
//
//import com.alibaba.fastjson.JSONObject;
//import com.yshan.common.security.service.HxjUser;
//import com.yshan.common.security.util.SecurityUtils;
//import com.yshan.push.entity.ChannelAccount;
//import com.yshan.push.assets.entity.ContentSource;
//import com.yshan.push.enums.ChannelTypeEnum;
//import com.yshan.push.enums.ProviderTypeEnum;
//import com.yshan.push.fetch.ContentSourceEnricher;
//import com.yshan.push.service.ChannelAccountService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
///**
// * X 官方源拉取前，把当前用户的渠道账号写到内容源的非表字段。
// */
//@Component
//public class ChannelAccountSourceEnricher implements ContentSourceEnricher {
//
//    @Autowired
//    private ChannelAccountService channelAccountService;
//
//    @Override
//    public void enrich(ContentSource source) {
//        if (source == null || !ProviderTypeEnum.CHANNEL_X.getCode().equals(source.getProvider())) {
//            return;
//        }
//        HxjUser user = SecurityUtils.getUser();
//        Integer userId = 1;
//        if (user != null && user.getId() != null) {
//            userId = user.getId().intValue();
//        }
//        ChannelAccount account = channelAccountService.getByPlateformAndUserId(
//                ChannelTypeEnum.CHANNEL_X.getCode(), userId);
//        if (account == null) {
//            return;
//        }
//        JSONObject channelAccount = new JSONObject();
//        channelAccount.put("clientId", account.getClientId());
//        channelAccount.put("clientSecret", account.getClientSecret());
//        channelAccount.put("userId", account.getUserId() == null ? userId : account.getUserId());
//        source.setChannelAccount(channelAccount);
//    }
//}
