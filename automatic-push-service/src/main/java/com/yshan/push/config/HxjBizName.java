package com.yshan.push.config;

import cn.hutool.core.date.DateUtil;
import com.yshan.common.sequence.range.BizName;

/**
 * @author shilei
 * @date 2024-07-01
 */
public class HxjBizName  implements BizName {
	/**
	 * 生成名称
	 */
	@Override
	public String create() {
		return DateUtil.today();
	}
}
