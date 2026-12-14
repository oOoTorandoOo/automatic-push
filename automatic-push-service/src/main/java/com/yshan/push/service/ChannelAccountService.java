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

import com.yshan.common.core.service.BaseService;
import com.yshan.push.channel.OAuthStatePayload;
import com.yshan.push.channel.OAuthTokenResult;
import com.yshan.push.entity.ChannelAccount;
import com.yshan.push.entity.ChannelPlatform;

import java.util.List;
import java.util.Map;

/**
 * 平台账号绑定表
 *
 * @author Liuzl
 * @date 2026-11-23 16:46:50
 */
public interface ChannelAccountService extends BaseService<ChannelAccount> {

    boolean create(ChannelAccount record);

    boolean update(ChannelAccount record);

    int deleteById(Long id);

    void deleteAll(List<Long> ids);

    /**
     * 根据属性获取信息
     * @param property 表字段名，如：id，code等
     * @param value 字段值
     * @return
    */
    ChannelAccount getByProperty(String property, Object value);

    List<ChannelAccount> getByByTenantId(Integer userId, Integer tenantId);

    List<ChannelAccount> getByPlateformAndTenantId(String plateformCode, Integer tenantId);

    ChannelAccount getByPlateformAndUserId(String plateformCode, Integer userId);

    void saveAccount(OAuthStatePayload payload, ChannelPlatform catalog, OAuthTokenResult token);

    ChannelAccount findAccountByPlatformCode(Integer tenantId, Integer userId, String platformCode);

    Map<String, ChannelAccount> loadBindings(Integer tenantId, Integer userId);

}
