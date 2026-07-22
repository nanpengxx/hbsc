package com.ifacebox.web.modules.online.model;

import com.ifacebox.web.common.model.Pagination;

public class PartnerInfoQuery extends Pagination {

    //意向城市
    private String city;

    //名称
    private String name;

    //状态
    private String status;

    //开始时间
    private String startTime;

    //结束时间
    private String endTime;

    public PartnerInfoQuery() {

    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
}
