package com.yshan.push.controller.api;

import com.yshan.common.core.util.R;
import com.yshan.push.service.FileService;
import com.yshan.trading.dto.FileDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("file")
@Slf4j
@Tag(description = "FileController", name = "文件上传")
public class FileController {

    @Autowired
    private FileService fileService;


    @PostMapping("upload")
    @Schema(description = "文件上传", title = "文件上传")
    public R<FileDTO> upload(@RequestParam("file") MultipartFile file) throws IOException {
        return R.ok(fileService.upload(file));
//        return R.ok(merchantFileService.uploadByChannel(file, rpUserInfo));
    }
}
