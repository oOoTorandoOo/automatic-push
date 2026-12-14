package com.yshan.push.config;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.yshan.common.sequence.sequence.Sequence;

import java.util.Date;

/**
 * @author shilei
 * @date 2024-07-01
 */
public class AdminSequence {

	private Sequence sequence;

	public AdminSequence(Sequence sequence) {
		this.sequence = sequence;
	}

	/**
	 * 生成机构编码
	 * @return String 机构编码
	 */
	public String getDeptCode() {
		return "JG"+String.format("%s%04d", DateUtil.format(new Date(), DatePattern.PURE_DATE_FORMAT), sequence.nextValue());
	}

	/**
	 * 获取发号器具
	 * @return
	 */
	public Sequence getSequence(){
		return this.sequence;
	}
}
