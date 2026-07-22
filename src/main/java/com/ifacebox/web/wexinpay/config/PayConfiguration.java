package com.ifacebox.web.wexinpay.config;

import com.ifacebox.web.wexinpay.sdk.MyPayConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.ifacebox.web.wexinpay.sdk.WXPay;

/**
 * 初始化支付对象
 */
@Configuration
public class PayConfiguration {
    @Bean
    public WXPay createWxPay() throws Exception {
        MyPayConfig payConfig = new MyPayConfig();
        return new WXPay(payConfig);
    }
}
