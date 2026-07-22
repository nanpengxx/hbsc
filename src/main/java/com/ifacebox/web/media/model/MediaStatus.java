package com.ifacebox.web.media.model;

public enum MediaStatus {
    /**
     * 公共响应状态
     */
    SUCCESS(0, "成功"),

    REQUESTID_ISNULL(1001, "requestId不能为空!"),
    APPID_ISNULL(1002, "appId不能为空!"),
    ADSLOT_ISNULL(1003, "adslotId不能为空!"),
    DEVICE_ISNULL(1004, "deviceInfo不能为空!"),
    DEVICEID_ISNULL(1005, "deviceId不能为空!"),



    APPID_NON_EXISTENT(2001, "媒体方不存在!"),
    ADSLOT_NON_EXISTENT(2002, "广告位不存在!"),
    BIND_NON_EXISTENT(2003, "媒体与广告位关系不存在!"),
    DEVICE_NON_EXISTENT(2004, "设备不存在!"),

    INVALID_NOTICE(8001,"无效展现!"),

    EXCEPTION(9990, "异常"),
    UNKNOWN(9999, "未知");

    //广告接口响应状态




    private Integer statusCode;
    private String statusMessage;

    MediaStatus(Integer statusCode, String statusMessage) {
        this.setStatusCode(statusCode);
        this.setStatusMessage(statusMessage);
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

}

