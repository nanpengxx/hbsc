package com.ifacebox.web.wexinpay.sdk;

import java.io.InputStream;

/** 配置我们自己的信息  */

public class MyPayConfig extends WXPayConfig {

    /** 设置我们自己的appid
     * 商户号
     * 秘钥
     * */
    @Override
    public String getAppID() {
        return "wxedf023398aac1dc6";
    }
    @Override
    public String getSecretID() {
        return "7f42c9f4579f9c6fe2e8a808abd8fb75";
    }
    //服务商,1626662419
    //商户号,1497965162
    //特约商户号，1627044108
    @Override
    public String getMchID() {
        return "1626662419";
    }
    @Override
    public String getSubMchId(){return "1627044108";}
    @Override
    public String getKey() {
        return "0123456789abcedfghijklmnopqrstuv";
    }
    @Override
    public InputStream getCertStream() {
        return null;
    }
    @Override
    public int getHttpConnectTimeoutMs() {
        return 15*1000;
    }
    @Override
    public int getHttpReadTimeoutMs() {
        return  15*1000;
    }
    @Override
    public IWXPayDomain getWXPayDomain() {
            IWXPayDomain iwxPayDomain = new IWXPayDomain() {
            public void report(String domain, long elapsedTimeMillis, Exception ex) {

            }
            public DomainInfo getDomain(WXPayConfig config) {
                return new IWXPayDomain.DomainInfo(WXPayConstants.DOMAIN_API, true);
            }
        };
        return iwxPayDomain;
    }
}