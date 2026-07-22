package com.ifacebox.web.modules.transaction.bulletin.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

public class PoiInfoDown {
    @ExcelProperty(value="点位名称",index = 0)
    @ColumnWidth(32)
    public String poiName;
    @ExcelProperty(value="省份",index = 1)
    @ColumnWidth(16)
    public String province;
    @ExcelProperty(value="城市",index = 2)
    @ColumnWidth(16)
    public String city;
    @ExcelProperty(value="区县",index = 3)
    @ColumnWidth(16)
    public String county;
    public PoiInfoDown() {
    }

    public String getPoiName() {
        return poiName;
    }

    public void setPoiName(String poiName) {
        this.poiName = poiName;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCounty() {
        return county;
    }

    public void setCounty(String county) {
        this.county = county;
    }
}
