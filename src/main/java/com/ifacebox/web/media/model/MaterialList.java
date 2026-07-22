package com.ifacebox.web.media.model;

import java.util.ArrayList;
import java.util.List;

public class MaterialList {
    public String orderId;
    public String startTime;
    public String endTime;
    public Integer materialId;
    public Integer materialType;
    public String materialUrl;
    public Integer materialSize;
    public String materialMd5;
    public List<String> noticeUrl;
    public Long expirationTime;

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

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Long getExpirationTime() {
        return expirationTime;
    }

    public void setExpirationTime(Long expirationTime) {
        this.expirationTime = expirationTime;
    }

    public Integer getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Integer materialId) {
        this.materialId = materialId;
    }

    public Integer getMaterialType() {
        return materialType;
    }

    public void setMaterialType(Integer materialType) {
        this.materialType = materialType;
    }

    public String getMaterialUrl() {
        return materialUrl;
    }

    public void setMaterialUrl(String materialUrl) {
        this.materialUrl = materialUrl;
    }

    public Integer getMaterialSize() {
        return materialSize;
    }

    public void setMaterialSize(Integer materialSize) {
        this.materialSize = materialSize;
    }

    public String getMaterialMd5() {
        return materialMd5;
    }

    public void setMaterialMd5(String materialMd5) {
        this.materialMd5 = materialMd5;
    }

    public List<String> getNoticeUrl() {
        return noticeUrl;
    }

    public void setNoticeUrl(List<String> noticeUrl) {
        this.noticeUrl = noticeUrl;
    }

    public void setNoticeUrl(String noticeUrl) {
        List<String> list = new ArrayList<>();
        list.add(noticeUrl);
        this.noticeUrl = list;
    }

}
