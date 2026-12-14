/**
 * @项目名称:
 * @文件名称: ${model}Service 版本号：1.0
 * @创建日期: ${ctime}
 * <p>
 * Copyrights © 2021 瑜山网络 All rights reserved.
 * <p>
 * 注意：本内容仅限于瑜山网络科技有限公司技术内部传阅，禁止外泄以及用于其他的商业目的。
 */
package com.yshan.push.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.channel.OAuthStatePayload;
import com.yshan.push.channel.OAuthTokenResult;
import com.yshan.push.channel.ChannelTokenCipher;
import com.yshan.push.constants.PlatformCodes;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.entity.ChannelAccount;
import com.yshan.push.entity.ChannelPlatform;
import com.yshan.push.mapper.ChannelAccountMapper;
import com.yshan.push.service.ChannelAccountService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 平台账号绑定表
 *
 * @author Liuzl
 * @date 2026-11-23 16:46:50
 */
@Slf4j
@Service
public class ChannelAccountServiceImpl extends BaseServiceImpl<ChannelAccountMapper, ChannelAccount> implements ChannelAccountService {

    @Autowired
    private ChannelAccountMapper channelAccountMapper;

    @Autowired
    private ChannelTokenCipher secretCipher;

    @Override
    public boolean create(ChannelAccount record) {
        return this.save(record);
    }

    @Override
    public boolean update(ChannelAccount record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Long id) {
        return channelAccountMapper.delete(new LambdaQueryWrapper<ChannelAccount>()
                .eq(ChannelAccount::getDeleteMark, 1));
    }

    @Override
    public void deleteAll(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    public ChannelAccount getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<ChannelAccount>()
                .eq(ChannelAccount::getDeleteMark, 0)
        );
    }

    @Override
    public List<ChannelAccount> getByByTenantId(Integer userId, Integer tenantId) {
        return this.list(new LambdaQueryWrapper<ChannelAccount>()
                .eq(ChannelAccount::getDeleteMark, 0)
                .eq(ChannelAccount::getUserId, userId)
                .eq(ChannelAccount::getTenantId, tenantId)
        );
    }

    @Override
    public List<ChannelAccount> getByPlateformAndTenantId(String plateformCode, Integer tenantId) {
        return this.list(new LambdaQueryWrapper<ChannelAccount>()
                .eq(ChannelAccount::getDeleteMark, 0)
                .eq(ChannelAccount::getPlatformCode, plateformCode)
                .eq(ChannelAccount::getTenantId, tenantId)
        );
    }

    @Override
    public ChannelAccount getByPlateformAndUserId(String plateformCode, Integer userId) {
        return this.getOne(new LambdaQueryWrapper<ChannelAccount>()
                .eq(ChannelAccount::getDeleteMark, 0)
                .eq(ChannelAccount::getPlatformCode, plateformCode)
                .eq(ChannelAccount::getUserId, userId)
        );
    }

    @Override
    public void saveAccount(OAuthStatePayload payload, ChannelPlatform catalog, OAuthTokenResult token) {
        String code = PlatformCodes.apiCode(catalog.getPlatformCode());
        ChannelAccount account = findAccountByPlatformCode(payload.getTenantId(), payload.getUserId(), code);
        if (account == null) {
            account = new ChannelAccount();
            account.setTenantId(payload.getTenantId());
            account.setUserId(payload.getUserId());
            account.setDeleteMark(PushBizConstants.NOT_DELETED);
        }
        account.setPlatformCode(code);
        account.setAuthType(StringUtils.defaultIfBlank(catalog.getAuthType(), "oauth2"));
        account.setAccessTokenEnc(secretCipher.encrypt(token.getAccessToken()));
        if (StringUtils.isNotBlank(token.getRefreshToken())) {
            account.setRefreshTokenEnc(secretCipher.encrypt(token.getRefreshToken()));
        }
        account.setTokenExpireTime(token.getExpireTime());
        account.setScope(token.getScope());
        if (StringUtils.isNotBlank(token.getPlatformUserId())) {
            account.setPlatformUserId(token.getPlatformUserId());
        }
        if (StringUtils.isNotBlank(token.getPlatformUsername())) {
            account.setPlatformUsername(token.getPlatformUsername());
        }
        if (StringUtils.isNotBlank(token.getPlatformNickname())) {
            account.setPlatformNickname(token.getPlatformNickname());
        }
        if (StringUtils.isNotBlank(token.getAvatarUrl())) {
            account.setAvatarUrl(token.getAvatarUrl());
        }
        account.setAuthorizedTime(LocalDateTime.now());
        account.setStatus(PushBizConstants.CHANNEL_NORMAL);
        if (account.getId() == null) {
            this.save(account);
        } else {
            this.updateById(account);
        }
    }

    @Override
    public ChannelAccount findAccountByPlatformCode(Integer tenantId, Integer userId, String platformCode) {
        List<ChannelAccount> accounts = this.list(new LambdaQueryWrapper<ChannelAccount>()
                .eq(ChannelAccount::getTenantId, tenantId)
                .eq(ChannelAccount::getUserId, userId)
                .eq(ChannelAccount::getDeleteMark, PushBizConstants.NOT_DELETED)
                .apply("lower(platform_code) = {0}", platformCode)
                .orderByDesc(ChannelAccount::getId));
        return accounts == null || accounts.isEmpty() ? null : accounts.get(0);
    }

    @Override
    public Map<String, ChannelAccount> loadBindings(Integer tenantId, Integer userId) {
        List<ChannelAccount> accounts = this.list(new LambdaQueryWrapper<ChannelAccount>()
                .eq(ChannelAccount::getTenantId, tenantId)
                .eq(ChannelAccount::getUserId, userId)
                .eq(ChannelAccount::getDeleteMark, PushBizConstants.NOT_DELETED));
        Map<String, ChannelAccount> map = new HashMap<String, ChannelAccount>();
        for (ChannelAccount account : accounts) {
            String code = PlatformCodes.apiCode(account.getPlatformCode());
            ChannelAccount exist = map.get(code);
            if (exist == null || moreRecent(account, exist)) {
                map.put(code, account);
            }
        }
        return map;
    }

    private boolean moreRecent(ChannelAccount a, ChannelAccount b) {
        if (a.getAuthorizedTime() != null && b.getAuthorizedTime() != null) {
            return a.getAuthorizedTime().isAfter(b.getAuthorizedTime());
        }
        return a.getId() != null && b.getId() != null && a.getId() > b.getId();
    }


}
