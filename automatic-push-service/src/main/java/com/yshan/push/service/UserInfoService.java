/**
 * @项目名称:
 * @文件名称: ${model}Service 版本号：1.0
 * @创建日期: ${ctime}
 * <p>
 * Copyrights © 2021 瑜山网络 All rights reserved.
 * <p>
 * 注意：本内容仅限于瑜山网络科技有限公司技术内部传阅，禁止外泄以及用于其他的商业目的。
 */
package com.yshan.push.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.constant.enums.LoginTypeEnum;
import com.yshan.common.core.service.BaseService;
import com.yshan.common.core.util.R;
import com.yshan.push.dto.AppUserDTO;
import com.yshan.push.dto.AppUserInfo;
import com.yshan.push.dto.app.ForgotPasswordDTO;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.vo.AppUserVO;

import java.util.List;

/**
 * 用户表
 *
 * @author Liuzl
 * @date 2024-11-13 10:26:24
 */
public interface UserInfoService extends BaseService<UserInfo> {

    boolean create(UserInfo record);

    boolean update(UserInfo record);

    int deleteById(Long id);

    void deleteAll(List<Long> ids);

    /**
     * 根据属性获取信息
     * @param property 表字段名，如：id，code等
     * @param value 字段值
     * @return
    */
    UserInfo getByProperty(String property, Object value);

    List<UserInfo> getListByMemberType(int memberType);

    UserInfo getByMobile(String mobile);
    UserInfo getByUsername(String username);

    Boolean updateUser(AppUserDTO appUser);

    Boolean saveUser(AppUserDTO appUser);

    IPage getUsersWithRolePage(Page page, AppUserDTO appUserDTO);

    AppUserInfo findUserInfo(UserInfo user);

    R updateUserInfo(AppUserDTO userDto);

    AppUserVO selectUserVoById(Long userId);

    Boolean deleteAppUserByIds(Long[] ids);

    R registerAppUser(AppUserDTO appUser);

    R forgotPassword(ForgotPasswordDTO dto);

//    AppUserInfo saveOrUpdateByLoginType(LoginTypeEnum loginType, String userName, String mobile, UserInfo appUser);
    AppUserInfo saveOrUpdateByLoginType(LoginTypeEnum loginType, String userName,
                                        String mobile, String nickname, String avatar, String unionid,
                                        Integer source, String email);




}
