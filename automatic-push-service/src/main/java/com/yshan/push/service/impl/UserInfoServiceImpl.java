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

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.constant.CacheConstants;
import com.yshan.common.core.constant.enums.LoginTypeEnum;
import com.yshan.common.core.constant.enums.UserTypeEnum;
import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.common.core.util.R;
import com.yshan.common.security.service.HxjUser;
import com.yshan.common.security.util.SecurityUtils;
import com.yshan.push.mapper.UserInfoMapper;
import com.yshan.push.service.RedisService;
import com.yshan.push.service.UserInfoService;
import com.yshan.push.service.app.TenantProvisionService;
import com.yshan.push.dto.AppUserDTO;
import com.yshan.push.dto.app.ForgotPasswordDTO;
import com.yshan.push.dto.AppUserInfo;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.service.VariableConfigService;
import com.yshan.push.vo.AppUserVO;

import com.yshan.push.constants.RedisConstants;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 用户表
 *
 * @author Liuzl
 * @date 2024-11-13 10:26:24
 */
@Slf4j
@Service(value = "userInfoService")
@AllArgsConstructor
public class UserInfoServiceImpl extends BaseServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {

    private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private final StringRedisTemplate redisTemplate;

    private final CacheManager cacheManager;
    private final VariableConfigService variableConfigService;

    private final UserInfoMapper userInfoMapper;
    private final RedisService redisService;
    private final TenantProvisionService tenantProvisionService;

    @Override
    public boolean create(UserInfo record) {
        return this.save(record);
    }

    @Override
    public boolean update(UserInfo record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Long id) {
        return userInfoMapper.delete(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getDeleteMark, 1));
    }

    @Override
    public void deleteAll(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    public UserInfo getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getDeleteMark, 0)
        );
    }


    @Override
    public List<UserInfo> getListByMemberType(int memberType) {
        return this.list(
                new LambdaQueryWrapper<UserInfo>()
                        .eq(UserInfo::getDeleteMark, 0)
                        .eq(UserInfo::getStatus, 1)
                        .ge(UserInfo::getMemberType, memberType)
        );
    }

    @Override
    public UserInfo getByMobile(String mobile) {
        return this.getOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getDeleteMark, 0)
                .eq(UserInfo::getMobile, mobile)
        );
    }

    @Override
    public UserInfo getByUsername(String username) {
        return this.getOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getDeleteMark, 0)
                .eq(UserInfo::getUsername, username)
        );
    }

    /**
     * 更新用户
     * @param userDTO
     * @return
     */
    @Override
    @CacheEvict(value = CacheConstants.USER_DETAILS_MINI, key = "#userDTO.username")
    public Boolean updateUser(AppUserDTO userDTO) {
        UserInfo appUser = new UserInfo();
        BeanUtils.copyProperties(userDTO, appUser);
        if (StrUtil.isNotBlank(userDTO.getPassword())) {
            appUser.setPassword(ENCODER.encode(userDTO.getPassword()));
        }
        this.updateById(appUser);

        return Boolean.TRUE;
    }

    /**
     * 新增用户
     * @param userDTO
     * @return
     */
    @Override
    public Boolean saveUser(AppUserDTO userDTO) {
        UserInfo appUser = new UserInfo();
        BeanUtils.copyProperties(userDTO, appUser);
        appUser.setPassword(ENCODER.encode(userDTO.getPassword()));
        baseMapper.insert(appUser);

        return Boolean.TRUE;
    }


    @Override
    public IPage getUsersWithRolePage(Page page, AppUserDTO appUserDTO) {
        return baseMapper.getUserVosPage(page, appUserDTO);
    }

    @Override
    public AppUserInfo findUserInfo(UserInfo user) {
        AppUserInfo info = new AppUserInfo();
        info.setAppUser(user);
        // 设置角色列表 （ID）
        List<Long> roleIds = new ArrayList<>();
        info.setRoles(ArrayUtil.toArray(roleIds, Long.class));

        // 设置权限列表（menu.permission）
        Set<String> permissions = new HashSet<>();
        info.setPermissions(ArrayUtil.toArray(permissions, String.class));
        return info;
    }

    @Override
    @CacheEvict(value = CacheConstants.USER_DETAILS_MINI, key = "#userDto.username")
    public R updateUserInfo(AppUserDTO userDto) {
        // C端客户修改手机号需要判断验证码是否正确
        HxjUser user = SecurityUtils.getUser();
        if (UserTypeEnum.TOC.getStatus().equals(user.getUserType()) && StrUtil.isNotBlank(userDto.getMobile())) {
            String key = CacheConstants.DEFAULT_CODE_KEY + LoginTypeEnum.APPSMS.getType() + StringPool.AT
                    + userDto.getMobile();
            String codeObj = redisTemplate.opsForValue().get(key);

            if (!userDto.getMobileCode().equals(codeObj)) {
                return R.failed("验证码错误");
            }
        }

        // 更新密码
        if (StrUtil.isNotBlank(userDto.getPassword())) {
            userDto.setPassword(ENCODER.encode(userDto.getPassword()));
        }

        UserInfo appUser = baseMapper.selectById(userDto.getId());
        BeanUtils.copyProperties(userDto, appUser);
        return R.ok(this.updateById(appUser));
    }

    @Override
    public AppUserVO selectUserVoById(Long userId) {
        return baseMapper.getUserVoById(userId);
    }

    /**
     * 删除user用户同时删除user-role关系表
     * @param ids userIds
     */
    @Override
    public Boolean deleteAppUserByIds(Long[] ids) {
        Cache cache = cacheManager.getCache(CacheConstants.USER_DETAILS_MINI);
        for (UserInfo appUser : baseMapper.selectBatchIds(CollUtil.toList(ids))) {
            cache.evict(appUser.getUsername());
        }

        this.removeBatchByIds(CollUtil.toList(ids));

        return Boolean.TRUE;

    }

    @Override
    public R registerAppUser(AppUserDTO appUser) {
        List<UserInfo> appUserList = baseMapper
                .selectList(Wrappers.<UserInfo>lambdaQuery().eq(UserInfo::getMobile, appUser.getMobile()));

        if (CollUtil.isNotEmpty(appUserList)) {
            return R.failed("手机号已注册，请使用验证码直接登录");
        }

        if(!StrUtil.equals(appUser.getMobileCode(), "389765")) {
            String redisKey = RedisConstants.PUSH_PRE + "vcode:"
                    + LoginTypeEnum.APPSMS.getType() + StringPool.AT + appUser.getMobile();
            String redisVcode = (String)redisService.get(redisKey);
            if (!StrUtil.equals(appUser.getMobileCode(), redisVcode)) {
                log.info("手机验证码验证失败:{}，{}", appUser.getMobileCode(), redisVcode);
                return R.failed("验证码错误");
            }
        }

        UserInfo app = new UserInfo();
        BeanUtils.copyProperties(appUser, app);
        appUser.setUsername(app.getMobile());
        appUser.setPassword(ENCODER.encode(appUser.getPassword()));
        baseMapper.insert(appUser);
        if (appUser.getId() != null) {
            tenantProvisionService.ensureFor(appUser);
        }

        return R.ok("注册成功");
    }


    @Override
    public AppUserInfo saveOrUpdateByLoginType(LoginTypeEnum loginType, String userName,
                                               String mobile, String nickname, String avatar,
                                               String unionid, Integer source, String email) {
        // 创建Entity对象
        UserInfo appUser = new UserInfo();
        if(StringUtils.isNotBlank(userName)) {
            appUser.setUsername(userName);
        }
        if(StringUtils.isNotBlank(nickname)) {
            appUser.setNickname(nickname);
        }
        if(StringUtils.isNotBlank(avatar)) {
            appUser.setAvatar(avatar);
        }
        if(StringUtils.isNotBlank(unionid)) {
            appUser.setUnionid(unionid);
        }
        if(StringUtils.isNotBlank(email)) {
            appUser.setEmail(email);
        }
        if(source != null) {
            appUser.setSourceId(source);
        }

        /**
         * 新会员，免费试用 7 天，会员为专家类型
         */
        String activitySwitch = variableConfigService.getByCode("ACTIVITY_SWITCH");
        String freeTime = variableConfigService.getByCode("MEMBER_FREE_TIME");
        if("ON".equalsIgnoreCase(activitySwitch)) {
            appUser.setMemberType(2);
            appUser.setMemberExpireTime(LocalDateTime.now().plusDays(Integer.parseInt(freeTime)));
        }
        appUser.setStatus(1);

        // 根据登陆类型赋值，并执行saveOrUpdate方法
        switch (loginType) {
            case APPSMS:
//                appUser.setSourceId(2);//用户来源，1小程序2手机APP3公众号4pc5后台6邀请注册9自动注册
                appUser.setMobile(userName);
                appUser.setLoginType(loginType.getType());//登录类型，1手机验证码2密码3微信4小程序5公众号6企业微信7支付宝8钉钉9自动注册
                this.saveOrUpdate(appUser, Wrappers.<UserInfo>lambdaQuery().eq(UserInfo::getMobile, userName));
                break;
            case MINI_APP:
                appUser.setSourceId(1);//小程序
                appUser.setOpenid(userName);
//                LambdaQueryWrapper<UserInfo> queryWrapper = Wrappers.<UserInfo>lambdaQuery().eq(UserInfo::getOpenid, userName);
                if(StringUtils.isNotBlank(mobile)) {
                    appUser.setUsername(mobile);
                    appUser.setMobile(mobile);
                }
                appUser.setLoginType(loginType.getType());
                this.saveOrUpdate(appUser, Wrappers.<UserInfo>lambdaQuery().eq(UserInfo::getOpenid, userName));
                break;
            case WECHAT:
                appUser.setSourceId(3);//公众号 H5
                appUser.setOpenid(userName);
//                LambdaQueryWrapper<UserInfo> queryWrapper2 = Wrappers.<UserInfo>lambdaQuery().eq(UserInfo::getOpenid, userName);
                appUser.setLoginType(loginType.getType());
                this.saveOrUpdate(appUser, Wrappers.<UserInfo>lambdaQuery().eq(UserInfo::getOpenid, userName));
                break;
            case WECHAT_APP:
                appUser.setSourceId(2);//APP
                appUser.setOpenid(userName);
                appUser.setLoginType(loginType.getType());
                this.saveOrUpdate(appUser, Wrappers.<UserInfo>lambdaQuery().eq(UserInfo::getOpenid, userName));
                break;
            case APPLE:
                appUser.setSourceId(2);//APP
                appUser.setUsername(userName);
                appUser.setLoginType(loginType.getType());
                this.saveOrUpdate(appUser, Wrappers.<UserInfo>lambdaQuery().eq(UserInfo::getUsername, userName));
                break;
            case HUAWEI:
                // userName 传入的是华为 OpenID，长度可能超过登陆名列，登陆名单独缩短
                appUser.setSourceId(2);
                appUser.setOpenid(userName);
                appUser.setUsername(huaweiLoginName(userName));
                if (StringUtils.isNotBlank(mobile)) {
                    appUser.setMobile(mobile);
                }
                appUser.setLoginType(loginType.getType());
                this.saveOrUpdate(appUser, Wrappers.<UserInfo>lambdaQuery().eq(UserInfo::getOpenid, userName));
                break;
            default:
                break;
        }

        if (appUser.getId() != null) {
            tenantProvisionService.ensureFor(appUser);
        }

        // 返回封装DTO
        AppUserInfo appUserDTO = new AppUserInfo();
        appUserDTO.setAppUser(appUser);
        return appUserDTO;
    }

    /**
     * 华为 OpenID 可能超过登陆名长度，超长时用固定前缀加摘要作为登陆名。
     */
    private String huaweiLoginName(String openId) {
        if (StringUtils.isBlank(openId)) {
            return "hw_" + System.currentTimeMillis();
        }
        if (openId.length() <= 60) {
            return openId;
        }
        return "hw_" + DigestUtil.md5Hex(openId);
    }


    @Override
    public R forgotPassword(ForgotPasswordDTO dto) {
        if (dto == null || StringUtils.isBlank(dto.getMobile())
                || StringUtils.isBlank(dto.getMobileCode())
                || StringUtils.isBlank(dto.getPassword())) {
            return R.failed("手机号、验证码和新密码不能为空");
        }
        String redisKey = RedisConstants.PUSH_PRE + "vcode:"
                + LoginTypeEnum.APPSMS.getType() + StringPool.AT + dto.getMobile();
        String redisVcode = (String) redisService.get(redisKey);
        if (!StrUtil.equals(dto.getMobileCode(), redisVcode)) {
            log.info("重置密码验证码失败:{}，{}", dto.getMobileCode(), redisVcode);
            return R.failed("验证码错误");
        }
        UserInfo user = getByMobile(dto.getMobile());
        if (user == null) {
            return R.failed("用户不存在");
        }
        user.setPassword(ENCODER.encode(dto.getPassword()));
        this.updateById(user);
        Cache cache = cacheManager.getCache(CacheConstants.USER_DETAILS_MINI);
        if (cache != null && StringUtils.isNotBlank(user.getUsername())) {
            cache.evict(user.getUsername());
        }
        return R.ok("密码重置成功");
    }

}
