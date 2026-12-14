package com.yshan.push.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.util.*;

/**
 * String字符串工具类.
 */
@Slf4j
public final class StringUtil {

	/**
	 * 私有构造方法,将该工具类设为单例模式.
	 */
	private StringUtil() {
	}

	public static String filterSpecialStr(String beforStr) {
		//1. 可以在中括号内加上任何想要删除的字符，实际上是一个正则表达式
		String regExp="[\n`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。， 、？]";
		//2. 这里是将特殊字符换为空字符串,""代表直接去掉
		String replace = "";
		String afterStr = beforStr.replaceAll(regExp,replace);

		return afterStr;

	}

	/**
	 * 判断字符串是否为空
	 * 
	 * @param str
	 * @return
	 */
	public static boolean isNotNull(String str) {
		if (str != null && !"".equals(str.trim())) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 判断对象是否为空
	 * 
	 * @param obj
	 * @return
	 */
	public static boolean isNotNull(Object obj) {
		if (obj != null && obj.toString() != null && !"".equals(obj.toString().trim())) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 函数功能说明 ： 判断字符串是否为空 . 修改者名字： 修改日期： 修改内容：
	 * 
	 * @参数： @param str
	 * @参数： @return
	 * @return boolean
	 * @throws
	 */
	public static boolean isEmpty(String str) {
		return null == str || "".equals(str.trim());
	}

	/**
	 * 函数功能说明 ： 判断对象数组是否为空. 修改者名字： 修改日期： 修改内容：
	 * 
	 * @参数： @param obj
	 * @参数： @return
	 * @return boolean
	 * @throws
	 */
	public static boolean isEmpty(Object[] obj) {
		return null == obj || 0 == obj.length;
	}

	/**
	 * 函数功能说明 ： 判断对象是否为空. 修改者名字： 修改日期： 修改内容：
	 * 
	 * @参数： @param obj
	 * @参数： @return
	 * @return boolean
	 * @throws
	 */
	public static boolean isEmpty(Object obj) {
		if (null == obj) {
			return true;
		}
		if (obj instanceof String) {
			return ((String) obj).trim().isEmpty();
		}
		return !(obj instanceof Number) ? false : false;
	}

	/**
	 * 函数功能说明 ： 判断集合是否为空. 修改者名字： 修改日期： 修改内容：
	 * 
	 * @参数： @param obj
	 * @参数： @return
	 * @return boolean
	 * @throws
	 */
	public static boolean isEmpty(List<?> obj) {
		return null == obj || obj.isEmpty();
	}

	/**
	 * 函数功能说明 ： 判断Map集合是否为空. 修改者名字： 修改日期： 修改内容：
	 * 
	 * @参数： @param obj
	 * @参数： @return
	 * @return boolean
	 * @throws
	 */
	public static boolean isEmpty(Map<?, ?> obj) {
		return null == obj || obj.isEmpty();
	}

	/**
	 * 函数功能说明 ： 获得文件名的后缀名. 修改者名字： 修改日期： 修改内容：
	 * 
	 * @参数： @param fileName
	 * @参数： @return
	 * @return String
	 * @throws
	 */
	public static String getExt(String fileName) {
		return fileName.substring(fileName.lastIndexOf(".") + 1);
	}

	/**
	 * 获取去掉横线的长度为32的UUID串.
	 * 
	 * @author WuShuicheng.
	 * @return uuid.
	 */
	public static String get32UUID() {
		return UUID.randomUUID().toString().replace("-", "");
	}

	/**
	 * 获取带横线的长度为36的UUID串.
	 * 
	 * @author WuShuicheng.
	 * @return uuid.
	 */
	public static String get36UUID() {
		return UUID.randomUUID().toString();
	}

	/**
	 * 验证一个字符串是否完全由纯数字组成的字符串，当字符串为空时也返回false.
	 * 
	 * @author WuShuicheng .
	 * @param str
	 *            要判断的字符串 .
	 * @return true or false .
	 */
	public static boolean isNumeric(String str) {
		if (StringUtils.isBlank(str)) {
			return false;
		} else {
			return str.matches("\\d*");
		}
	}

	/**
	 * 计算采用utf-8编码方式时字符串所占字节数
	 * 
	 * @param content
	 * @return
	 */
	public static int getByteSize(String content) {
		int size = 0;
		if (null != content) {
			try {
				// 汉字采用utf-8编码时占3个字节
				size = content.getBytes("utf-8").length;
			} catch (UnsupportedEncodingException e) {
				log.error("UnsupportedEncodingException:" , e);
			}
		}
		return size;
	}

	/**
	 * 函数功能说明 ： 截取字符串拼接in查询参数. 修改者名字： 修改日期： 修改内容：
	 * 
	 * @参数： @param ids
	 * @参数： @return
	 * @return String
	 * @throws
	 */
	public static List<String> getInParam(String param) {
		boolean flag = param.contains(",");
		List<String> list = new ArrayList<String>();
		if (flag) {
			list = Arrays.asList(param.split(","));
		} else {
			list.add(param);
		}
		return list;
	}

	/**
	 * 将字符串解析成Map , 只适用于键值对拼接的字符串,例如:
	 * ssss=222&bbb=333&ccc=888
	 * @return
	 */
	public static Map<String , Object> parseStringToMap(String sourceString){

		return parseStringToMap(sourceString , "&");
	}

	/**
	 * 将字符串解析成Map , 只适用于键值对拼接的字符串,例如:
	 *
	 * @return
	 */
	public static Map<String , Object> parseStringToMap(String sourceString , String splitChar){
		if (isEmpty(sourceString)){
			return null;
		}

		Map<String , Object> resultMap = new HashMap<String , Object>();
		String[] sourceArr = sourceString.split(splitChar);
		for (String s : sourceArr){
			int firstIndex = s.indexOf("=");
			if (firstIndex > 0){
				String key = s.substring(0 , s.indexOf("="));
				String value = s.substring(s.indexOf("=") + 1);
				resultMap.put(key,value);
			}
		}
		return resultMap;
	}


	/**
	 *	根据传入的实体获得到toString 方法
	 * @param classObj
	 * @return
	 */
	public static String getObjectToStringCode(Class classObj){
		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append("@Override\r");
		stringBuilder.append("\t\tpublic String toString() {").append("\r");
		stringBuilder.append("\t\t\tStringBuilder sb = new StringBuilder();").append("\r");
//		stringBuilder.append("\t\t\tsb.append(getClass().getSimpleName());").append("\r");
		stringBuilder.append("\t\t\tsb.append(\"").append(classObj.getSimpleName()).append("\");\r");
		stringBuilder.append("\t\t\tsb.append(\" [\");").append("\r");
		stringBuilder.append("\t\t\tsb.append(\"Hash = \").append(hashCode());").append("\r");

		Field[] fields = classObj.getDeclaredFields();
		for (Field f : fields){
			f.setAccessible(true);
			stringBuilder.append("\t\t\tsb.append(\", ").append(f.getName()).append("=\").append(").append(f.getName()).append(");").append("\r");
		}

		stringBuilder.append("\t\t\tsb.append(\"]\");").append("\r");
		stringBuilder.append("\t\t\treturn sb.toString();").append("\r");
		stringBuilder.append("\t\t}").append("\r");

		return stringBuilder.toString();
	}

	/**
	 * 生成Form表单字符串
	 * @param url
	 * @param method
	 * @param paramMap
	 * @return
	 */
	public static String generateFormString(String url , String method , Map<String, Object> paramMap ,String codeType){
		String html = "<form action=\"" + url + "\"" + " id=\"toPay\" method=\""+method+"\" accept-charset=\""+codeType+"\">";
		for (String key : paramMap.keySet()) {
			html += "<input name=\"" + key + "\" value=\"" + paramMap.get(key) + "\" type=\"hidden\" />";
		}
		html += "</form><script type=\"text/javascript\">document.getElementById(\"toPay\").submit();</script>";
		return html;
	}


	/**
	 * 编码类型转换
	 * @param sourceString	源字符串
	 * @param sourceCodeType	源编码类型
	 * @param targetCodeType	目标编码类型
	 * @return
	 */
	public static String codeTypeChange(String sourceString , String sourceCodeType , String targetCodeType){

		try {
			byte[] sourceStringBytes = sourceString.getBytes(sourceCodeType);

			return new String(sourceStringBytes, targetCodeType);
		} catch (UnsupportedEncodingException e) {
			log.info("原字符串{} 做编码转换{} ===> {} 异常" ,  sourceString ,  sourceCodeType , targetCodeType);
			return null;
		}
	}
	/**
	 * 将字符串转换成指定长度的缩略，例如：
	 * 将"Now is the time for all good men"转换成"Now is the time for..."。
	 *
	 * <ul>
	 * <li>
	 * 如果<code>str</code>比<code>maxWidth</code>短，直接返回；</li>
	 * <li>
	 * 否则将它转换成缩略：<code>substring(str, 0, max-3) + "..."</code>；</li>
	 * <li>
	 * 如果<code>maxWidth</code>小于<code>4</code>抛出
	 * <code>IllegalArgumentException</code>；</li>
	 * <li>
	 * 返回的字符串不可能长于指定的<code>maxWidth</code>。</li>
	 * </ul>
	 *
	 * <pre>
	 * StringUtil.abbreviate(null, *)      = null
	 * StringUtil.abbreviate("", 4)        = ""
	 * StringUtil.abbreviate("abcdefg", 6) = "abc..."
	 * StringUtil.abbreviate("abcdefg", 7) = "abcdefg"
	 * StringUtil.abbreviate("abcdefg", 8) = "abcdefg"
	 * StringUtil.abbreviate("abcdefg", 4) = "a..."
	 * StringUtil.abbreviate("abcdefg", 3) = IllegalArgumentException
	 * </pre>
	 *
	 * @param str
	 *            要检查的字符串
	 * @param maxWidth
	 *            最大长度，不小于<code>4</code>，如果小于<code>4</code>，则看作<code>4</code>
	 *
	 * @return 字符串缩略，如果原始字符串为<code>null</code>则返回<code>null</code>
	 */
	public static String abbreviate(String str, int maxWidth) {
		return abbreviate(str, 0, maxWidth);
	}

	/**
	 * 将字符串转换成指定长度的缩略，例如：
	 * 将"Now is the time for all good men"转换成"...is the time for..."。
	 *
	 * <p>
	 * 和<code>abbreviate(String, int)</code>类似，但是增加了一个“左边界”偏移量。
	 * 注意，“左边界”处的字符未必出现在结果字符串的最左边，但一定出现在结果字符串中。
	 * </p>
	 *
	 * <p>
	 * 返回的字符串不可能长于指定的<code>maxWidth</code>。
	 *
	 * <pre>
	 * StringUtil.abbreviate(null, *, *)                = null
	 * StringUtil.abbreviate("", 0, 4)                  = ""
	 * StringUtil.abbreviate("abcdefghijklmno", -1, 10) = "abcdefg..."
	 * StringUtil.abbreviate("abcdefghijklmno", 0, 10)  = "abcdefg..."
	 * StringUtil.abbreviate("abcdefghijklmno", 1, 10)  = "abcdefg..."
	 * StringUtil.abbreviate("abcdefghijklmno", 4, 10)  = "abcdefg..."
	 * StringUtil.abbreviate("abcdefghijklmno", 5, 10)  = "...fghi..."
	 * StringUtil.abbreviate("abcdefghijklmno", 6, 10)  = "...ghij..."
	 * StringUtil.abbreviate("abcdefghijklmno", 8, 10)  = "...ijklmno"
	 * StringUtil.abbreviate("abcdefghijklmno", 10, 10) = "...ijklmno"
	 * StringUtil.abbreviate("abcdefghijklmno", 12, 10) = "...ijklmno"
	 * StringUtil.abbreviate("abcdefghij", 0, 3)        = IllegalArgumentException
	 * StringUtil.abbreviate("abcdefghij", 5, 6)        = IllegalArgumentException
	 * </pre>
	 *
	 * </p>
	 *
	 * @param str
	 *            要检查的字符串
	 * @param offset
	 *            左边界偏移量
	 * @param maxWidth
	 *            最大长度，不小于<code>4</code>，如果小于<code>4</code>，则看作<code>4</code>
	 *
	 * @return 字符串缩略，如果原始字符串为<code>null</code>则返回<code>null</code>
	 */
	public static String abbreviate(String str, int offset, int maxWidth) {
		if (str == null) {
			return null;
		}

		// 调整最大宽度
		if (maxWidth < 4) {
			maxWidth = 4;
		}

		if (str.length() <= maxWidth) {
			return str;
		}

		if (offset > str.length()) {
			offset = str.length();
		}

		if ((str.length() - offset) < (maxWidth - 3)) {
			offset = str.length() - (maxWidth - 3);
		}

		if (offset <= 4) {
			return str.substring(0, maxWidth - 3) + "...";
		}

		// 调整最大宽度
		if (maxWidth < 7) {
			maxWidth = 7;
		}

		if ((offset + (maxWidth - 3)) < str.length()) {
			return "..." + abbreviate(str.substring(offset), maxWidth - 3);
		}

		return "..." + str.substring(str.length() - (maxWidth - 3));
	}

	public static void main(String[] args) {
		StringUtil su = new StringUtil();
		System.out.println( su.abbreviate("星佰蓓 儿童口罩 夏季一次性婴幼儿口罩三层含熔喷布学生卡通图案透气防沙防尘立体口罩4-12岁 20片/盒",45));
	}

}
