package com.ifacebox.web.modules.resource.industry.model.count;

import com.ifacebox.web.modules.resource.industry.model.IndustryInfo;

/**
 * poi行业统计
 */
public class PoiIndustryInfo extends IndustryInfo {

    public String cityName;
    public String cityLevel;

    //点位数量
    protected  Integer poiNum;
    //屏幕数量
    protected  Integer screenNum;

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

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(String cityLevel) {
        this.cityLevel = cityLevel;
    }

}
