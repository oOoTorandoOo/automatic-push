package com.yshan.push.utils;

import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;

public class UrlUtils {

    private final static String ENCODE = "utf-8";

    /**
     *
     * @return void
     */
    public static void main(String[] args) {
        String str = "测试1";
        System.out.println(getURLEncoderString(str));
        System.out.println(getURLDecoderString(str));

    }


    /**
     * URL 解码
     *
     * @return String
     */
    public static String getURLDecoderString(String str) {
        String result = "";
        if (null == str) {
            return "";
        }
        try {
            result = URLDecoder.decode(str, ENCODE);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return result;
    }
    /**
     * URL 转码
     *
     * @return String
     */
    public static String getURLEncoderString(String str) {
        String result = "";
        if (null == str) {
            return "";
        }
        try {
            result = URLEncoder.encode(str, ENCODE);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return result;
    }



    public static String urlEncode(String url) {
        if(StringUtils.isBlank(url)) {
            return "";
        }

        String encodeUrl = "";
        try {
            final String reserved_char = ";/?:@=&";
            String ret = "";
            for(int i=0; i < url.length(); i++) {
                String cs = String.valueOf( url.charAt(i) );
                if(reserved_char.contains(cs)){
                    ret += cs;
                }else{
                    ret += URLEncoder.encode(cs, "utf-8");
                }
            }
            encodeUrl = ret.replace("+", "%20");
        } catch (Exception e) {
            e.printStackTrace();
        }

        return encodeUrl;
    }

}
