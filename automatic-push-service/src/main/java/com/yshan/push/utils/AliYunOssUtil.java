package com.yshan.push.utils;

import com.yshan.push.service.AliyunOssService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.InputStream;

/**
 * @author Liuzl
 */
@Component
public class AliYunOssUtil {

    @Resource
    private AliyunOssService aliyunOssService;

    public String uploadSuffix(byte[] data, String suffix, String prefix) {
        return aliyunOssService.uploadSuffix(data, suffix, prefix);
    }

    public String uploadSpecifyPath(byte[] data, String path) {
        return aliyunOssService.uploadSpecifyPath(data, path);
    };

    public String uploadSzSuffix(byte[] fileBytes, String suffix) {
        return aliyunOssService.uploadSpecifyPath(fileBytes, suffix);
    }

    public String upload(InputStream inputStream, String path) {
        return aliyunOssService.upload(inputStream, path);
    }

    public InputStream downLoad(String url) {
        return aliyunOssService.downLoad(url);
    }
}
