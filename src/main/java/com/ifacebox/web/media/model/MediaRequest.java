package com.ifacebox.web.media.model;

public class MediaRequest {

    private String requestId;
    private String appId;
    private String adslotId;
    private DeviceInfo deviceInfo;

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAdslotId() {
        return adslotId;
    }

    public void setAdslotId(String adslotId) {
        this.adslotId = adslotId;
    }

    public DeviceInfo getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(DeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }
}
