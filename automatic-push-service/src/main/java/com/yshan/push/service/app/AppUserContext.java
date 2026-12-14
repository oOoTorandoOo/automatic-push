package com.yshan.push.service.app;

import com.yshan.common.security.service.HxjUser;
import com.yshan.common.security.util.SecurityUtils;
import com.yshan.push.entity.Tenant;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.service.UserInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 当前登录用户与租户上下文。
 */
@Component
@RequiredArgsConstructor
public class AppUserContext {

    private final UserInfoService userInfoService;
    private final TenantProvisionService tenantProvisionService;

    public HxjUser requireLogin() {
        HxjUser user = SecurityUtils.getUser();
        if (user == null || user.getId() == null) {
            throw new IllegalStateException("请先登录");
        }
        return user;
    }

    public Long userIdLong() {
        return requireLogin().getId();
    }

    public Integer userId() {
        return TenantProvisionService.toInt(userIdLong());
    }

    public UserInfo userInfo() {
        UserInfo userInfo = userInfoService.getById(userIdLong());
        if (userInfo == null) {
            throw new IllegalStateException("用户不存在");
        }
        return userInfo;
    }

    public Tenant tenant() {
        return tenantProvisionService.ensureFor(userInfo());
    }

    public Integer tenantId() {
        HxjUser hxjUser = SecurityUtils.getUser();
        if(hxjUser != null && hxjUser.getTenantId() != null) {
            return hxjUser.getTenantId().intValue();
        }
        return tenant().getId();
    }
}
