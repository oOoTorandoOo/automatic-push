package com.yshan.push.params.pay;

import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * <b>功能说明:通知结果验签参数 </b>
 *
 * @author Peter 
 */
@Data
public class NotifyVerifyParam implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 支付接口（非空） */
	private String bankChannelCode;

	/**
	 * 银行返回的原始串
	 */
	private String url;

	private Map<String, Object> paramMap = new HashMap<String, Object>();

	@Override
	public String toString() {
		return "NotifyVerifyParam [bankChannelCode=" + bankChannelCode + ", url=" + url + ", paramMap=" + paramMap + "]";
	}
}
