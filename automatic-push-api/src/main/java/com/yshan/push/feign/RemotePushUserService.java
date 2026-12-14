package com.yshan.push.feign;

import com.yshan.common.core.constant.SecurityConstants;
import com.yshan.common.core.constant.ServiceNameConstants;
import com.yshan.common.core.util.R;
import com.yshan.push.dto.AppUserInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @author  lzl
 * @date 2024/7/2
 */
@FeignClient(contextId = "remotePushUserService", value = ServiceNameConstants.PUSH_SERVICE)
public interface RemotePushUserService {

    /**
     * 通过用户名查询用户、角色信息
     * @param username 用户名
     * @param from 调用标志
     * @return R
     */
    @GetMapping("/appuser/info/{username}")
    R<AppUserInfo> info(@PathVariable("username") String username, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 通过社交账号或手机号查询用户、角色信息
     * @param inStr appid@code
     * @param from 调用标志
     * @return
     */
    @GetMapping("/appsocial/info/{inStr}")
    R<AppUserInfo> social(@PathVariable("inStr") String inStr, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 锁定用户
     * @param username 用户名
     * @param from 调用标识
     * @return
     */
    @PutMapping("/appuser/lock/{username}")
    R<Boolean> lockUser(@PathVariable("username") String username, @RequestHeader(SecurityConstants.FROM) String from);


}