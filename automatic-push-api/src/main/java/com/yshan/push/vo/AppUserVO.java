package com.yshan.push.vo;

import com.yshan.common.core.sensitive.Sensitive;
import com.yshan.common.core.sensitive.SensitiveTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AppUserVO implements Serializable {

	/**
	 * 主键
	 */
	@Schema(description = "主键")
	private Long id;

	private Integer tenantId;
	/**
	 * 用户名
	 */
	@Schema(description = "用户名")
	private String username;

	/**
	 * 密码
	 */
	@Schema(description = "密码")
	private String password;

	/**
	 * 手机号
	 */
	@Schema(description = "手机号")
	@Sensitive(type = SensitiveTypeEnum.MOBILE_PHONE)
	private String mobile;

	/**
	 * 头像
	 */
	@Schema(description = "头像")
	private String avatar;

	/**
	 * 昵称
	 */
	@Schema(description = "拓展字段:昵称")
	private String nickname;

	/**
	 * 邮箱
	 */
	@Schema(description = "拓展字段:邮箱")
	private String email;

	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	private LocalDateTime createdTime;
	/**
	 * 修改时间
	 */
	@Schema(description = "修改时间")
	private LocalDateTime updatedTime;

	/**
	 * 删除标记
	 */
	@Schema(description = "删除标记,1:已删除,0:正常")
	private String deleteMark;


	/**
	 * 锁定标记
	 */
	@Schema(description = "锁定标记")
	private String status;

	/**
	 * 角色列表
	 */
//	@Schema(description = "拥有的角色列表")
//	private List<AppRole> roleList;

}
