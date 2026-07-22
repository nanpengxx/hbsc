package com.ifacebox.web.modules;

import cn.hutool.core.date.DateUtil;
import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.symmetric.AES;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;

import java.util.HashMap;
import java.util.Map;

public class TianJinTest {


    public static void main(String[] args) {

        String key = "55fe711d87d024732a8606603a92ff77";
        String IV = "02936b20a8ca4df4";
        String baseUrl = "http://111.33.175.54:8882";
        String loginUrl = baseUrl + "/api/Devicemanage/loginAuth";

        String username = "cs";
        // String password="J15lhWslLTCg%2BCt%2BopI5lw%3D%3D";
        //Tm4cxc+fdMdb2ys2YOeULQ==
        String password = "4O39IpcLDg8AGjr0u28+VQ==";
        String appsecret = "8dd8f1bba";
        String imei = "C4845";
        String randomKey = "12";
        Integer type = 0;
        String timeStamp = DateUtil.currentSeconds() + "";


        String url = "appsecret=" + appsecret + "&imei=" + imei + "&password=" + password + "&randomKey=" + randomKey
                + "&timeStamp=" + timeStamp + "&type=" + type + "&username=" + username;
        System.out.println(url);
        String shaData = DigestUtil.sha256Hex(url);
        AES aes = new AES(Mode.CBC, Padding.PKCS5Padding, key.getBytes(), IV.getBytes());
        System.out.println(shaData);

        Map<String, Object> params = new HashMap<String, Object>();
        params.put("username", username);
        params.put("password", password);
        params.put("timeStamp", timeStamp);
        params.put("imei", imei);
        params.put("randomKey", randomKey);
        params.put("type", "0");
        params.put("signStr", DigestUtil.sha256Hex(url));
        String body = HttpUtil.createPost(loginUrl).body(JSONUtil.toJsonStr(params)).execute().body();
        System.out.println(body);
    }

}
