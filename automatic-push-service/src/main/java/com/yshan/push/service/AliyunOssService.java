package com.yshan.push.service;

import java.io.File;
import java.io.InputStream;

public interface AliyunOssService {

    String uploadSuffix(byte[] data, String suffix,String prefix);

    String uploadSpecifyPath(byte[] data, String path);

    String uploadSzSuffix(byte[] fileBytes, String suffix);

    String upload(byte[] data, String path);

    String uploadByType(byte[] data, String path, String contentType);

    String upload(InputStream inputStream, String path);

    String uploadByType(InputStream inputStream, String path, String contentType);

    InputStream downLoad(String url);

    String uploadAudio(File audioFile);

    String uploadAudioStream(byte[] data, String fileExtension);
}
