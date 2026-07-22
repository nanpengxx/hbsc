package com.ifacebox.web.modules.resource.poi.model;

import java.util.Map;

public class PoiCountInfo {
    private Integer id;
    //点位总数
    private Integer poiNum;
    //屏幕总数
    private Integer screenNum;
    //行业id
    private String industryId;
    //行业名称
    private String industryName;

    private String sceneId;
    //媒体ID
    private String mediaId;
    //媒体名称
    private String mediaName;
    //省
    private String province;
    //简称省；用于地图
    private String shortProvince;

    public PoiCountInfo() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPoiNum() {
        return poiNum;
    }

    public void setPoiNum(Integer poiNum) {
        this.poiNum = poiNum;
    }

    public Integer getScreenNum() {
        return screenNum;
    }

    public void setScreenNum(Integer screenNum) {
        this.screenNum = screenNum;
    }

    public String getIndustryId() {
        return industryId;
    }

    public void setIndustryId(String industryId) {
        this.industryId = industryId;
    }

    public String getIndustryName() {
        return industryName;
    }

    public void setIndustryName(String industryName) {
        this.industryName = industryName;
    }

    public String getMediaId() {
        return mediaId;
    }

    public void setMediaId(String mediaId) {
        this.mediaId = mediaId;
    }

    public String getMediaName() {
        return mediaName;
    }

    public void setMediaName(String mediaName) {
        this.mediaName = mediaName;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }
    public String getShortProvince() {
        return shortProvince;
    }

    public void setShortProvince(String shortProvince) {
        this.shortProvince = shortProvince;
    }

    public String getSceneId() {
        return sceneId;
    }

    public void setSceneId(String sceneId) {
        this.sceneId = sceneId;
    }
}
