package com.yshan.push.service.impl;

import com.aliyun.oss.OSSClient;
import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.ObjectMetadata;
import com.yshan.push.exception.ErrorCodeFile;
import com.yshan.push.exception.FileException;
import com.yshan.push.service.AliyunOssService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * @Author: Liuzl
 * @Date: 2025/10/21 18:43
 */
@Service
@Slf4j
public class AliyunOssServiceImpl implements AliyunOssService {

    private OSSClient client;

    @Value("${oss.domain}")
    public String aliyunDomain;
    @Value("${oss.endpoint}")
    public String aliyunEndPoint;
    @Value("${oss.access-key}")
    public String aliyunAccessKeyId;
    @Value("${oss.secret-key}")
    public String aliyunAccessKeySecret;
    @Value("${oss.bucket-name}")
    public String aliyunBucketName;
    @Value("${oss.prefix}")
    public String aliyunPrefix;

    @PostConstruct
    public void init() {
        client = new OSSClient(aliyunEndPoint, aliyunAccessKeyId, aliyunAccessKeySecret);
    }

    @Override
    public String uploadSuffix(byte[] data, String suffix, String prefix) {
        String prefixUrl="";
        if(StringUtils.isNotBlank(prefix)){
            prefixUrl=aliyunPrefix+"/"+prefix;
        }else {
            prefixUrl=aliyunPrefix;
        }
        return upload(data, getPath(prefixUrl, suffix));
    }

    @Override
    public String uploadSpecifyPath(byte[] data, String path) {
        path = aliyunPrefix + path;

        return upload(data, path);

    }

    /**
     * 苏州单独使用
     * @param data
     * @param suffix
     * @return
     */
    @Override
    public String uploadSzSuffix(byte[] data, String suffix) {
        //生成uuid
        String uuid = UUID.randomUUID().toString().replaceAll("-", "");
        //文件路径
        String path = aliyunPrefix + "/file/" + uuid + suffix;
        return upload(data, path);
    }

    @Override
    public String upload(byte[] data, String path) {
        return upload(new ByteArrayInputStream(data), path);
    }

    @Override
    public String uploadByType(byte[] data, String path, String contentType) {
        return uploadByType(new ByteArrayInputStream(data), path, contentType);
    }

    @Override
    public String upload(InputStream inputStream, String path) {
        try {
            ObjectMetadata objectMetadata = new ObjectMetadata();
            objectMetadata.setContentLength(inputStream.available());
            objectMetadata.setCacheControl("no-cache");
            objectMetadata.setContentType("image/jpg");
            client.putObject(aliyunBucketName, path, inputStream, objectMetadata);
        } catch (Exception e) {
            log.info("", e);
        }

        return aliyunDomain + "/" + path;
    }

    @Override
    public String uploadByType(InputStream inputStream, String path, String contentType) {
        try {
            ObjectMetadata objectMetadata = new ObjectMetadata();
            objectMetadata.setContentLength(inputStream.available());
            objectMetadata.setCacheControl("no-cache");
//            objectMetadata.setContentType("audio/mp3");
            objectMetadata.setContentType(contentType);
            client.putObject(aliyunBucketName, path, inputStream, objectMetadata);
        } catch (Exception e) {
            log.info("", e);
        }

        return aliyunDomain + "/" + path;
    }



    @Override
    public InputStream downLoad(String url) {
        try {
            url = org.apache.commons.lang3.StringUtils.removePattern(url , aliyunDomain+ "/");
            OSSObject ossObject = client.getObject(aliyunBucketName, url);
            // 调用ossObject.getObjectContent获取文件输入流，可读取此输入流获取其内容。
            return ossObject.getObjectContent();
        } catch (Exception e) {
            log.info("", e);
            throw new FileException(ErrorCodeFile.ERROR_UNKNOWN);
        }
    }

    /**
     * 文件路径
     *
     * @param prefix 前缀
     * @param suffix 后缀
     * @return 返回上传路径
     */
    public String getPath(String prefix, String suffix) {
        //生成uuid
        String uuid = UUID.randomUUID().toString().replaceAll("-", "");
        //文件路径
        String path = new SimpleDateFormat("yyyyMMdd").format(new Date()) + "/" + uuid;

        if (StringUtils.isNotBlank(prefix)) {
            path = prefix + "/" + path;
        }
        return path + suffix;
    }

    /**
     * 上传本地文件到 OSS 并返回访问链接
     */
    @Override
    public String uploadAudio(File audioFile) {
        // 生成按日期划分的路径，避免单个目录文件过多
        String objectName = aliyunPrefix + "/audio/" + audioFile.getName();

        try {
            client.putObject(aliyunBucketName, objectName, audioFile);
            // 拼接并返回音频文件的访问 URL
            return aliyunDomain + "/" + objectName;
        } catch (Exception e){
            log.error("上传音频文件失败", e);
            throw new FileException(ErrorCodeFile.ERROR_UNKNOWN);
        } finally {
//            if (client != null) {
//                client.shutdown();
//            }
        }
    }

    @Override
    public String uploadAudioStream(byte[] data, String fileExtension) {
//        String objectName = "reports/audio/" + UUID.randomUUID().toString().replace("-", "") + fileExtension;
        String objectName = aliyunPrefix + "/audio/" + fileExtension;

        try {
            // 直接将内存中的流推送到阿里云 OSS
            uploadByType(data, objectName, "audio/mpeg");
            return aliyunDomain + "/" + objectName;
        } catch (Exception e) {
            log.error("上传音频流失败", e);
            throw new FileException(ErrorCodeFile.ERROR_UNKNOWN);
        }
    }


}
