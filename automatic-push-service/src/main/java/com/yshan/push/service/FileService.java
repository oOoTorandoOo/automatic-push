package com.yshan.push.service;

import cn.hutool.core.io.FileTypeUtil;
import com.hzt.merchant.entity.UploadInfo;
import com.yshan.push.utils.AliYunOssUtil;
import com.yshan.trading.dto.FileDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;

@Slf4j
@Service
public class FileService {

    @Resource
    private AliYunOssUtil aliYunOssUtil;

    @Value("${oss.prefix}")
    private String prefix;

    /**
     * 需要根据不同的渠道上传到不同的地址
     *  如易宝需要调用易宝的上传接口
     * @param file
     * @return
     * @throws IOException
     */
    public FileDTO upload(MultipartFile file) {
        try {
            String suffix = FileTypeUtil.getType(file.getInputStream());
            /**
             * 上传的图片后缀没取到值，默认给jpg
             */
            if(StringUtils.isBlank(suffix) || "null".equals(suffix)) {
                log.info("--------上传文件:{}，没有获取到后缀名，默认为jpg", file.getName());
                suffix = "jpg";
            }
            String ossUrl = aliYunOssUtil.uploadSuffix(file.getBytes(), "." + suffix, prefix);
            log.info("--------上传文件成功，返回地址:{}", ossUrl);

//            String merchantNo = rpUserInfo.getUserNo();
//            UploadInfo uploadInfo = saveUploadInfo(file, ossUrl, channelUrl, merchantNo, rpUserInfo.getChannelCode());
            FileDTO fileDto = new FileDTO();
//            fileDto.setFileId(String.valueOf(uploadInfo.getId()));
            fileDto.setFileUrl(ossUrl);
            fileDto.setFileType(file.getContentType());
            fileDto.setFileName(file.getName());
            return fileDto;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private UploadInfo saveUploadInfo(MultipartFile file, String ossUrl, String channelUrl, String merchantNo, String channelCoe) {
        UploadInfo uploadInfo = new UploadInfo();
        if(StringUtils.isNotBlank(merchantNo)) {
            uploadInfo.setMerchantNo(merchantNo);
        }
        uploadInfo.setName(file.getName());
        uploadInfo.setType(file.getContentType());
        uploadInfo.setUrl(ossUrl);
        uploadInfo.setChannelUrl(channelUrl);
        uploadInfo.setHost("");
        uploadInfo.setRemark(channelCoe);
        uploadInfo.setCreateTime(LocalDateTime.now());
        uploadInfo.setUpdateTime(LocalDateTime.now());
//        uploadInfoService.save(uploadInfo);
        return uploadInfo;
    }


}
