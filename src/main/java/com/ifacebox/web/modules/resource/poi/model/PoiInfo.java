package com.ifacebox.web.modules.resource.poi.model;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.ifacebox.web.modules.resource.utils.ExcelUtils;
import org.apache.poi.ss.usermodel.Cell;

public class PoiInfo extends Resource {
    public String id;
    public String poiName;
    public String deviceId;
    public String poiAddress;
    public String province;
    public String city;
    public String county;
    public String poiX;
    public String poiY;
    public Integer screenNum;
    public String remarks;
    public String cityPicker;
    public String filePath;
    public String poiLabel;
    public String poiStatus;

    public String getPoiStatus() {
        return poiStatus;
    }

    public void setPoiStatus(String poiStatus) {
        this.poiStatus = poiStatus;
    }

    public String getPoiLabel() {
        return poiLabel;
    }

    public void setPoiLabel(String poiLabel) {
        this.poiLabel = poiLabel;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public static PoiInfo getCity(PoiInfo p){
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

    public void setByExel(PoiInfo poiInfo, int cellNum, Cell cell) {
        switch (cellNum){
            case 0:
                poiInfo.setDeviceId(ExcelUtils.getStringCellValue(cell));
                break;
            case 1:
                poiInfo.setPoiName(ExcelUtils.getStringCellValue(cell));
                    break;
            case 2:
                poiInfo.setPoiAddress(ExcelUtils.getStringCellValue(cell));
                    break;
            case 3:
                poiInfo.setProvince(ExcelUtils.getStringCellValue(cell));
                    break;
            case 4:
                poiInfo.setCity(ExcelUtils.getStringCellValue(cell));
                    break;
            case 5:
                poiInfo.setCounty(ExcelUtils.getStringCellValue(cell));
                    break;
            case 6:
                poiInfo.setPoiX(ExcelUtils.getStringCellValue(cell));
                    break;
            case 7:
                poiInfo.setPoiY(ExcelUtils.getStringCellValue(cell));
                    break;
            case 8:
                double  tcell  = cell.getNumericCellValue();
                poiInfo.setScreenNum((int)cell.getNumericCellValue());
                    break;
            case 9:
                poiInfo.setPoiLabel(ExcelUtils.getStringCellValue(cell));
            case 10:
                poiInfo.setPoiStatus(ExcelUtils.getStringCellValue(cell));
                    break;
        }
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public void setPoiName(String poiName) {
        this.poiName = poiName;
    }

    public void setPoiAddress(String poiAddress) {
        this.poiAddress = poiAddress;
    }

    public void setPoiX(String poiX) {
        this.poiX = poiX;
    }

    public void setPoiY(String poiY) {
        this.poiY = poiY;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public void setCityPicker(String cityPicker) {
        this.cityPicker = cityPicker;
    }

    public String getPoiName() {
        return poiName;
    }

    public String getPoiAddress() {
        return poiAddress;
    }

    public String getPoiX() {
        return poiX;
    }

    public String getPoiY() {
        return poiY;
    }

    public Integer getScreenNum() {
        return screenNum;
    }

    public void setScreenNum(Integer screenNum) {
        this.screenNum = screenNum;
    }

    public String getRemarks() {
        return remarks;
    }

    public String getCityPicker() {
        return cityPicker;
    }

    public String getProvince() {
        return province;
    }

    public String getCity() {
        return city;
    }

    public String getCounty() {
        return county;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setCounty(String county) {
        this.county = county;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "PoiInfo{" +
                "id=" + id +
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
                '}';
    }
}
