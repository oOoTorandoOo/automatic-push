package com.yshan.push.params.pay;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <b>功能说明:银行渠道通信状态枚举类
 * </b>
 *
 * @author Peter
 */
public enum BankLinkNetWorkStatusEnum {

    /**
     * 交易成功
     * 微信\支付宝\B2C 支付代表获取请求连接成功
     * 快捷支付\代扣业务代表支付扣款成功
     */
    SUCCESS("交易成功"),

    /**
     * 支付中
     * 该接口用在快捷支付\代扣等交易.
     * 当状态为PAYING时,代表需要平台发起查询接口确认支付结果
     */
    PAYING("支付扣款中"),

    /**
     * 等待支付确认
     * 该字段用在快捷支付,上游需要短信确认的接口
     */
    WAITING_CONFIRM("等待支付确认"),

    /**
     * 交易失败
     */
    FAILED("交易失败");

    /** 描述 */
    private String desc;

    private BankLinkNetWorkStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public static Map<String, Map<String, Object>> toMap() {
        BankLinkNetWorkStatusEnum[] ary = BankLinkNetWorkStatusEnum.values();
        Map<String, Map<String, Object>> enumMap = new HashMap<String, Map<String, Object>>();
        for (int num = 0; num < ary.length; num++) {
            Map<String, Object> map = new HashMap<String, Object>();
            String key = ary[num].name();
            map.put("desc", ary[num].getDesc());
            enumMap.put(key, map);
        }
        return enumMap;
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static List toList() {
        BankLinkNetWorkStatusEnum[] ary = BankLinkNetWorkStatusEnum.values();
        List list = new ArrayList();
        for (int i = 0; i < ary.length; i++) {
            Map<String, String> map = new HashMap<String, String>();
            map.put("desc", ary[i].getDesc());
            map.put("name", ary[i].name());
            list.add(map);
        }
        return list;
    }

    public static BankLinkNetWorkStatusEnum getEnum(String name) {
        BankLinkNetWorkStatusEnum[] arry = BankLinkNetWorkStatusEnum.values();
        for (int i = 0; i < arry.length; i++) {
            if (arry[i].name().equalsIgnoreCase(name)) {
                return arry[i];
            }
        }
        return null;
    }

    /**
     * 取枚举的json字符串
     *
     * @return
     */
    public static String getJsonStr() {
        BankLinkNetWorkStatusEnum[] enums = BankLinkNetWorkStatusEnum.values();
        StringBuffer jsonStr = new StringBuffer("[");
        for (BankLinkNetWorkStatusEnum senum : enums) {
            if (!"[".equals(jsonStr.toString())) {
                jsonStr.append(",");
            }
            jsonStr.append("{id:'").append(senum).append("',desc:'").append(senum.getDesc()).append("'}");
        }
        jsonStr.append("]");
        return jsonStr.toString();
    }
}
