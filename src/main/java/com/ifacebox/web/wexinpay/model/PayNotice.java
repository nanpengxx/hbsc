package com.ifacebox.web.wexinpay.model;

public class PayNotice {
    public static final String PAY_SUCCESS = "SUCCESS";
    public static final String PAY_FAIL = "FAIL";
    /**
     * 微信支付，通知----成功结果
     */
    public static String NOTIFY_SUCCESS = "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
    /**
     * 微信支付，通知--- 失败结果
     */
    public static String NOTIFY_FAIL = "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[处理失败]]></return_msg></xml>";
    public String return_code;
    public String return_msg;

    public PayNotice(String return_code, String return_msg) {
        this.return_code = return_code;
        this.return_msg = return_msg;
    }

    public String getReturn_code() {
        return return_code;
    }

    public void setReturn_code(String return_code) {
        this.return_code = return_code;
    }

    public String getReturn_msg() {
        return return_msg;
    }

    public void setReturn_msg(String return_msg) {
        this.return_msg = return_msg;
    }
}
