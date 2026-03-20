package com.yourcompany.restaurant.service;

import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@Service
public class WxMiniappCodeService {

    @Value("${wx.miniapp.appid:}")
    private String appId;

    @Value("${wx.miniapp.secret:}")
    private String secret;

    private volatile String cachedAccessToken;
    private volatile long cachedAccessTokenExpireAtMs;

    public byte[] createTableMenuCode(Long shopId, String tableNo) {
        if (appId == null || appId.trim().isEmpty() || secret == null || secret.trim().isEmpty()) {
            throw new IllegalStateException("未配置 wx.miniapp.appid/secret");
        }
        String scene = "shopId=" + shopId + "&tableNo=" + tableNo;
        String page = "pages/menu/menu";
        String accessToken = getAccessToken();
        return requestWxacodeUnlimit(accessToken, scene, page);
    }

    private String getAccessToken() {
        long now = System.currentTimeMillis();
        String token = cachedAccessToken;
        if (token != null && now < cachedAccessTokenExpireAtMs - 60_000) {
            return token;
        }
        synchronized (this) {
            now = System.currentTimeMillis();
            token = cachedAccessToken;
            if (token != null && now < cachedAccessTokenExpireAtMs - 60_000) {
                return token;
            }
            String url = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + encode(appId) + "&secret=" + encode(secret);
            String json = httpGet(url);
            JSONObject obj = JSONObject.parseObject(json);
            String accessToken = obj.getString("access_token");
            Integer expiresIn = obj.getInteger("expires_in");
            if (accessToken == null || accessToken.trim().isEmpty() || expiresIn == null) {
                throw new IllegalStateException("获取 access_token 失败");
            }
            cachedAccessToken = accessToken;
            cachedAccessTokenExpireAtMs = System.currentTimeMillis() + expiresIn.longValue() * 1000;
            return accessToken;
        }
    }

    private byte[] requestWxacodeUnlimit(String accessToken, String scene, String page) {
        String url = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=" + encode(accessToken);
        JSONObject body = new JSONObject();
        body.put("scene", scene);
        body.put("page", page);
        body.put("width", 430);
        byte[] resp = httpPostBytes(url, body.toJSONString());
        if (looksLikeJson(resp)) {
            JSONObject obj = JSONObject.parseObject(new String(resp, StandardCharsets.UTF_8));
            Integer errcode = obj.getInteger("errcode");
            if (errcode != null && errcode != 0) {
                throw new IllegalStateException(obj.getString("errmsg"));
            }
        }
        return resp;
    }

    private String httpGet(String url) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(8000);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            byte[] data = readAll(is);
            return new String(data, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("请求微信接口失败");
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private byte[] httpPostBytes(String url, String jsonBody) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(15000);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
            byte[] bodyBytes = jsonBody.getBytes(StandardCharsets.UTF_8);
            conn.setRequestProperty("Content-Length", String.valueOf(bodyBytes.length));
            OutputStream os = conn.getOutputStream();
            os.write(bodyBytes);
            os.flush();
            int code = conn.getResponseCode();
            InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            return readAll(is);
        } catch (Exception e) {
            throw new IllegalStateException("请求微信接口失败");
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private byte[] readAll(InputStream is) {
        if (is == null) return new byte[0];
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) != -1) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (Exception e) {
            return new byte[0];
        }
    }

    private boolean looksLikeJson(byte[] data) {
        if (data == null || data.length < 2) return false;
        int i = 0;
        while (i < data.length && (data[i] == ' ' || data[i] == '\n' || data[i] == '\r' || data[i] == '\t')) i++;
        return i < data.length && data[i] == '{';
    }

    private String encode(String s) {
        if (s == null) return "";
        return s.replace("%", "%25").replace(" ", "%20").replace("&", "%26").replace("=", "%3D").replace("?", "%3F");
    }
}

