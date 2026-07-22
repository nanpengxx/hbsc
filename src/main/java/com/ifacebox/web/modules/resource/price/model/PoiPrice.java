package com.ifacebox.web.modules.resource.price.model;

import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.utils.ExcelUtils;
import org.apache.poi.ss.usermodel.Cell;

import java.util.List;

public class PoiPrice extends PoiInfo {
    //广告类型id
    public String adsTypeId;
    //广告类型名称
    public String adsTypeName;
    //广告位id
    public String adslotId;
    //广告位名称
    public String adslotName;
    //价格
    public Double price;

    public String updateUser;

    public String jobId;

    public boolean downMedia;

    public Integer ruleIndex;

    public String startTime;
    public String endTime;

    public Integer getRuleIndex() {
        return ruleIndex;
    }

    public void setRuleIndex(Integer ruleIndex) {
        this.ruleIndex = ruleIndex;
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

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public boolean isDownMedia() {
        return downMedia;
    }

    public void setDownMedia(boolean downMedia) {
        this.downMedia = downMedia;
    }

    public static PoiPrice getCity(PoiPrice p){
        if (p != null && p.getCityPicker() != null) {
            String[] list = p.getCityPicker().split("/");
            int size = list.length;
            switch (size) {
                case 1:
                    p.setProvince(list[0]);
                    break;
                case 2:
                    p.setProvince(list[0]);
                    p.setCity(list[1]);
                    break;
                case 3:
                    p.setProvince(list[0]);
                    p.setCity(list[1]);
                    p.setCounty(list[2]);
                    break;
            }
        }
        return p;
    }

    public String getAdsTypeId() {
        return adsTypeId;
    }

    public void setAdsTypeId(String adsTypeId) {
        this.adsTypeId = adsTypeId;
    }

    public PoiPrice(String poiId,String adslotId,Double price,String updateUser){
        this.poiId = poiId;
        this.adslotId = adslotId;

        this.price = price;
        this.updateUser = updateUser;
    }

    public PoiPrice(PoiPrice poi,String adsTypeId,String adsTypeName, String adslotId, String adslotName, Double price) {
        this.adsTypeId = adsTypeId;
        this.adslotId = adslotId;
        this.adsTypeName = adsTypeName;
        this.adslotName = adslotName;
        this.price = price;
        this.poiName = poi.getPoiName();
        this.poiAddress = poi.getPoiAddress();
        this.province = poi.getProvince();
        this.city = poi.getCity();
        this.county = poi.getCounty();
        this.poiX = poi.getPoiX();
        this.poiY = poi.getPoiY();
        this.screenNum = poi.getScreenNum();
        this.deviceId = poi.getDeviceId();
        this.poiId = poi.getPoiId();
        this.mediaId = poi.getMediaId();
        this.mediaName = poi.getMediaName();
        this.industryId = poi.getIndustryId();
        this.industryName = poi.getIndustryName();
        this.sceneId = poi.getSceneId();
        this.sceneName = poi.getSceneName();
        this.createTime = poi.getCreateTime();
        this.updateTime = poi.getUpdateTime();
        this.poiLabel = poi.getPoiLabel();
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public PoiPrice() {
        super();
    }

    public String getAdslotId() {
        return adslotId;
    }

    public void setAdslotId(String adslotId) {
        this.adslotId = adslotId;
    }

    public String getAdsTypeName() {
        return adsTypeName;
    }

    public void setAdsTypeName(String adsTypeName) {
        this.adsTypeName = adsTypeName;
    }

    public String getAdslotName() {
        return adslotName;
    }

    public void setAdslotName(String adslotName) {
        this.adslotName = adslotName;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    //广告主批量上传选点模板
    public void setOrderPoi(PoiPrice poiInfo, int cellNum, Cell cell) {
        switch (cellNum){
            case 0:
                poiInfo.setPoiId(ExcelUtils.getStringCellValue(cell));
                break;
            case 13:
                poiInfo.setAdsTypeName(ExcelUtils.getStringCellValue(cell));
                break;
            case 14:
                poiInfo.setAdsTypeId(ExcelUtils.getStringCellValue(cell));
                break;
        }
    }

    @Override
    public String toString() {
        return "PoiPrice{" +
                "page=" + page +
                ", limit=" + limit +
                ", offset=" + offset +
                ", id='" + id + '\'' +
                ", poiName='" + poiName + '\'' +
                ", deviceId='" + deviceId + '\'' +
                ", poiAddress='" + poiAddress + '\'' +
                ", province='" + province + '\'' +
                ", city='" + city + '\'' +
                ", county='" + county + '\'' +
                ", poiX='" + poiX + '\'' +
                ", poiY='" + poiY + '\'' +
                ", screenNum=" + screenNum +
                ", remarks='" + remarks + '\'' +
                ", cityPicker='" + cityPicker + '\'' +
                ", filePath='" + filePath + '\'' +
                ", poiLabel='" + poiLabel + '\'' +
                ", userId='" + userId + '\'' +
                ", orderId='" + orderId + '\'' +
                ", orderName='" + orderName + '\'' +
                ", poiId='" + poiId + '\'' +
                ", mediaId='" + mediaId + '\'' +
                ", materialId='" + materialId + '\'' +
                ", mediaName='" + mediaName + '\'' +
                ", industryId='" + industryId + '\'' +
                ", industryName='" + industryName + '\'' +
                ", sceneId='" + sceneId + '\'' +
                ", sceneName='" + sceneName + '\'' +
                ", createTime='" + createTime + '\'' +
                ", updateTime='" + updateTime + '\'' +
                ", LAY_CHECKED=" + LAY_CHECKED +
                ", adsTypeId='" + adsTypeId + '\'' +
                ", adsTypeName='" + adsTypeName + '\'' +
                ", adslotId='" + adslotId + '\'' +
                ", adslotName='" + adslotName + '\'' +
                ", price=" + price +
                ", updateUser='" + updateUser + '\'' +
                ", jobId='" + jobId + '\'' +
                ", downMedia=" + downMedia +
                ", ruleIndex=" + ruleIndex +
                ", startTime='" + startTime + '\'' +
                ", endTime='" + endTime + '\'' +
                '}';
    }
}
