package com.yshan.push.service.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.entity.Tenant;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.mapper.TenantMapper;
import com.yshan.push.mapper.UserInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * MVP 一用户一租户：注册或首次进入业务接口时补齐 tb_tenant 并回写 user.tenant_id。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantProvisionService {

    private final TenantMapper tenantMapper;
    private final UserInfoMapper userInfoMapper;

    @Transactional(rollbackFor = Exception.class)
    public Tenant ensureFor(UserInfo user) {
        if (user == null || user.getId() == null) {
            throw new IllegalStateException("用户不存在");
        }
        if (user.getTenantId() != null && user.getTenantId() > 0) {
            Tenant tenant = tenantMapper.selectById(user.getTenantId());
            if (tenant != null && !Integer.valueOf(PushBizConstants.DELETED).equals(tenant.getDeleteMark())) {
                return tenant;
            }
        }
        Integer ownerId = toInt(user.getId());
        Tenant existing = tenantMapper.selectOne(new LambdaQueryWrapper<Tenant>()
                .eq(Tenant::getOwnerUserId, ownerId)
                .eq(Tenant::getDeleteMark, PushBizConstants.NOT_DELETED)
                .last("limit 1"));
        if (existing != null) {
            bindTenant(user, existing.getId());
            return existing;
        }
        Tenant tenant = new Tenant();
        String name = StringUtils.defaultIfBlank(user.getNickname(), user.getUsername());
        if (StringUtils.isBlank(name)) {
            name = "用户" + user.getId();
        }
        if (name.length() > 60) {
            name = name.substring(0, 60);
        }
        tenant.setTenantName(name);
        tenant.setOwnerUserId(ownerId);
        tenant.setTimezone(PushBizConstants.DEFAULT_TIMEZONE);
        tenant.setLocale(PushBizConstants.DEFAULT_LOCALE);
        tenant.setStatus(0);
        tenant.setDeleteMark(PushBizConstants.NOT_DELETED);
        tenantMapper.insert(tenant);
        bindTenant(user, tenant.getId());
        log.info("已为用户 {} 创建租户 {}", user.getId(), tenant.getId());
        return tenant;
    }

    private void bindTenant(UserInfo user, Integer tenantId) {
        if (!tenantId.equals(user.getTenantId())) {
            user.setTenantId(tenantId);
            userInfoMapper.updateById(user);
        }
    }

    public static Integer toInt(Long id) {
        if (id == null) {
            return null;
        }
        return id.intValue();
    }
}
