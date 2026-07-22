package com.ifacebox.web.admin.logger.model;

import com.ifacebox.web.common.model.TimeBetween;

/**
 * @author znn
 */
public class TraceLoggerQuery extends TimeBetween {

    private String ip;
    private String os;
    private String message;

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
