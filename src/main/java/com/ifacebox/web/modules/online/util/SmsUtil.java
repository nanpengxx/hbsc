package com.ifacebox.web.modules.online.util;

import cn.hutool.core.util.RandomUtil;
import com.aliyun.tea.*;
import com.aliyun.dysmsapi20170525.*;
import com.aliyun.dysmsapi20170525.models.*;
import com.aliyun.teaopenapi.*;
import com.aliyun.teaopenapi.models.*;
import com.ifacebox.web.common.manager.RedisManager;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.utils.JsonUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Component
public class SmsUtil {

    @Value("${sms.accessKeyId}")
    private String accessKeyId;

    @Value("${sms.accessKeySecret}")
    private String accessKeySecret;

    @Value("${sms.signName}")
    private String signName;

    @Value("${sms.templateCode}")
    private String templateCode;

    @Resource
    private RedisManager redisManager;

    public com.aliyun.dysmsapi20170525.Client createClient(String accessKeyId, String accessKeySecret) throws Exception {
        Config config = new Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret);
        config.endpoint = "dysmsapi.aliyuncs.com";
        return new com.aliyun.dysmsapi20170525.Client(config);
    }

    public boolean send(String phone, String templateParam) {
        try {
            com.aliyun.dysmsapi20170525.Client client = createClient(accessKeyId, accessKeySecret);
            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(phone)
                    .setSignName(signName)
                    .setTemplateCode(templateCode)
                    .setTemplateParam("{\"code\":" + templateParam + "}");
            // 复制代码运行请自行打印 API 的返回值
            SendSmsResponse response = client.sendSms(sendSmsRequest);
            if (response.getBody().getMessage().equalsIgnoreCase("OK")) {
                return true;
            }
        } catch (Exception e) {

        }
        return false;
    }

    public BaseResponse send2(String phone,String baseKey) {
        try {
            String key = baseKey+"_"+phone;
            Integer code = RandomUtil.randomInt(100000, 999999);
            redisManager.set(key, code, 15, TimeUnit.MINUTES);
            com.aliyun.dysmsapi20170525.Client client = createClient(accessKeyId, accessKeySecret);
            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(phone)
                    .setSignName(signName)
                    .setTemplateCode(templateCode)
                    .setTemplateParam("{\"code\":" + code + "}");
            // 复制代码运行请自行打印 API 的返回值
            SendSmsResponse response = client.sendSms(sendSmsRequest);
            if (response.getBody().getMessage().equalsIgnoreCase("OK")) {
                return new BaseResponse(StatusResponse.SUCCESS, code + "");
            }else{
                return new BaseResponse(StatusResponse.EXCEPTION,response.getBody().getMessage());
            }
        } catch (Exception e) {
            return new BaseResponse(StatusResponse.EXCEPTION, e.getMessage());
        }
    }

    public boolean codeYz(String phone,String baseKey,String code){
        String key = baseKey+"_"+phone;
        if (redisManager.exists(key)){
            if (code.equals(redisManager.get(key).toString())){
                return true;
            }else {
                return false;
            }
        }else {
            return false;
        }
    }
}