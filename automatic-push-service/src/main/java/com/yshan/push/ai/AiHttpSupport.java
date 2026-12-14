package com.yshan.push.ai;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yshan.push.http.RemoteHttpGateway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

/**
 * 统一发起 AI HTTP 请求，并按 UTF-8 读取正文。
 * is_proxy 为 1 时经 RemoteHttpGateway 走外网，否则本机直连。
 * 显式拒绝压缩，避免把 gzip 二进制当成 JSON。
 */
@Component
public class AiHttpSupport {

    static final int TIMEOUT_MS = 180000;

    @Autowired
    private RemoteHttpGateway remoteHttpGateway;

    public HttpText postJson(String url, Map<String, String> headers, String json, boolean remote) throws IOException {
        if (remote) {
            return postRemote(url, headers, json);
        }
        return postLocal(url, headers, json);
    }

    private HttpText postLocal(String url, Map<String, String> headers, String json) throws IOException {
        HttpRequest request = HttpRequest.post(url)
                .header("Content-Type", "application/json;charset=UTF-8")
                .header("Accept", "application/json")
                .header("Accept-Encoding", "identity")
                .charset(StandardCharsets.UTF_8)
                .body(json)
                .timeout(TIMEOUT_MS);
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                request.header(entry.getKey(), entry.getValue());
            }
        }
        HttpResponse response = request.execute();
        return new HttpText(response.getStatus(), response.isOk(), readBody(response));
    }

    private HttpText postRemote(String url, Map<String, String> headers, String json) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set("Content-Type", "application/json;charset=UTF-8");
        httpHeaders.set("Accept", "application/json");
        httpHeaders.set("Accept-Encoding", "identity");
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                httpHeaders.set(entry.getKey(), entry.getValue());
            }
        }
        JSONObject body = json == null || json.trim().isEmpty() ? new JSONObject() : JSON.parseObject(json);
        ResponseEntity<String> response = remoteHttpGateway.postResponse(url, httpHeaders, body);
        int status = response.getStatusCodeValue();
        String responseBody = response.getBody() == null ? "" : response.getBody();
        return new HttpText(status, status >= 200 && status < 300, responseBody);
    }

    private static String readBody(HttpResponse response) throws IOException {
        byte[] bytes = response.bodyBytes();
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        return new String(unwrapCompressed(bytes), StandardCharsets.UTF_8);
    }

    private static byte[] unwrapCompressed(byte[] bytes) throws IOException {
        if (bytes.length >= 2 && (bytes[0] & 0xFF) == 0x1F && (bytes[1] & 0xFF) == 0x8B) {
            try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(bytes))) {
                return readAll(in);
            }
        }
        int second = bytes.length >= 2 ? (bytes[1] & 0xFF) : -1;
        if ((bytes[0] & 0xFF) == 0x78 && (second == 0x01 || second == 0x9C || second == 0xDA)) {
            try (InflaterInputStream in = new InflaterInputStream(new ByteArrayInputStream(bytes))) {
                return readAll(in);
            }
        }
        return bytes;
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int n;
        while ((n = in.read(buffer)) != -1) {
            out.write(buffer, 0, n);
        }
        return out.toByteArray();
    }

    public static final class HttpText {
        private final int status;
        private final boolean ok;
        private final String body;

        HttpText(int status, boolean ok, String body) {
            this.status = status;
            this.ok = ok;
            this.body = body;
        }

        public int getStatus() {
            return status;
        }

        public boolean isOk() {
            return ok;
        }

        public String getBody() {
            return body;
        }
    }
}
