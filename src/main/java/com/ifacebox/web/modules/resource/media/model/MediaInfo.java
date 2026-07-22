package com.ifacebox.web.modules.resource.media.model;

import com.ifacebox.web.modules.resource.poi.model.Resource;

public class MediaInfo extends Resource {
    public Integer id;
    public String mediaId;
    public String mediaName;
    public String describes;
    //点位数量
    public Integer poiNumber;
    //行业数量
    public Integer screenNumber;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getDescribes() {
        return describes;
    }

    public void setDescribes(String describes) {
        this.describes = describes;
    }

    public Integer getPoiNumber() {
        return poiNumber;
    }

    public void setPoiNumber(Integer poiNumber) {
        this.poiNumber = poiNumber;
    }

    public Integer getScreenNumber() {
        return screenNumber;
    }

    public void setScreenNumber(Integer screenNumber) {
        this.screenNumber = screenNumber;
    }
}