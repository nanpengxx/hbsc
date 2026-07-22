package com.ifacebox.web.modules.online.controller;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.manager.RedisManager;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.online.util.SmsUtil;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Controller
public class SmsController {

    @Resource
    private SmsUtil smsUtil;

    @Resource
    private RedisManager redisManager;

    @PostMapping("/online/sms.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, String phone, String type) {
        if (StringUtils.isEmpty(type)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "非法请求");
        }
        if (!type.equals("ifacebox")) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "非法请求");
        }
        if (StrUtil.isNotEmpty(phone)) {
            Integer num = RandomUtil.randomInt(100000, 999999);
            boolean isExist = redisManager.exists(phone);
            redisManager.set(phone, num, 15, TimeUnit.MINUTES);
            Boolean isSuccess = smsUtil.send(phone, num + "");
            if (isSuccess) {
                return new BaseResponse(StatusResponse.SUCCESS, num + "");
            } else {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "获取验证码失败!");
            }
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }
}
