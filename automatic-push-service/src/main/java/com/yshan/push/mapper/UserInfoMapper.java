package com.yshan.push.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.data.datascope.FxBaseMapper;
import com.yshan.push.dto.AppUserDTO;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.vo.AppUserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户表
 *
 * @author Liuzl
 * @date 2024-11-13 10:26:24
 */
@Mapper
public interface UserInfoMapper extends FxBaseMapper<UserInfo> {

	IPage<AppUserVO> getUserVosPage(Page page, @Param("query") AppUserDTO appUserDTO);

	AppUserVO getUserVoById(Long userId);

}
