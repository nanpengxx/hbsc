package com.ifacebox.web.modules.transaction.order.model;

import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.resource.utils.ExcelUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.springframework.util.ObjectUtils;

public class OrderMonitor extends PoiPrice {
    public String poiId;
    public Integer showNumber;
    public Integer touchNumber;
    public Integer screenCount;
    public Integer poiCount;
    public String url;
    public String time;
    public String poiName;
    public String poiAdress;
    public String adsTypeId;
    public String startTime;
    public String endTime;
    public Integer orderDay;
    public Integer consumeDay;
    public String consumeMoney;

    public Integer getConsumeDay() {
        return consumeDay;
    }

    public void setConsumeDay(Integer consumeDay) {
        this.consumeDay = consumeDay;
    }

    public String getConsumeMoney() {
        return consumeMoney;
    }

    public void setConsumeMoney(String consumeMoney) {
        this.consumeMoney = consumeMoney;
    }

    public Integer getOrderDay() {
        return orderDay;
    }

    public void setOrderDay(Integer orderDay) {
        this.orderDay = orderDay;
    }

    public Integer getScreenCount() {
        return screenCount;
    }

    public void setScreenCount(Integer screenCount) {
        this.screenCount = screenCount;
    }

    public Integer getPoiCount() {
        return poiCount;
    }

    public void setPoiCount(Integer poiCount) {
        this.poiCount = poiCount;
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

    public String getPoiName() {
        return poiName;
    }

    public void setPoiName(String poiName) {
        this.poiName = poiName;
    }

    public String getPoiAdress() {
        return poiAdress;
    }

    public void setPoiAdress(String poiAdress) {
        this.poiAdress = poiAdress;
    }

    public String getAdsTypeId() {
        return adsTypeId;
    }

    public void setAdsTypeId(String adsTypeId) {
        this.adsTypeId = adsTypeId;
    }

    public String getPoiId() {
        return poiId;
    }

    public void setPoiId(String poiId) {
        this.poiId = poiId;
    }

    public Integer getShowNumber() {
        return showNumber;
    }

    public void setShowNumber(Integer showNumber) {
        this.showNumber = showNumber;
    }

    public Integer getTouchNumber() {
        return touchNumber;
    }

    public void setTouchNumber(Integer touchNumber) {
        this.touchNumber = touchNumber;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setByExel(OrderMonitor monitor, int cellNum, Cell cell) {
        String cellValue;
        switch (cellNum){
            case 0:
                monitor.setPoiId(ExcelUtils.getStringCellValue(cell));
                break;
            case 1:
                monitor.setDeviceId(ExcelUtils.getStringCellValue(cell));
                break;
            case 8:
                monitor.setAdsTypeId(ExcelUtils.getStringCellValue(cell));
                break;
            case 10:
                cellValue = ExcelUtils.getStringCellValue(cell);
                if (!ObjectUtils.isEmpty(cellValue)){
                    monitor.setShowNumber((int)Double.parseDouble(cellValue));
                }
                break;
            case 11:
                cellValue = ExcelUtils.getStringCellValue(cell);
                if (!ObjectUtils.isEmpty(cellValue)){
                    monitor.setTouchNumber((int)Double.parseDouble(cellValue));
                }
                break;
            case 12:
                monitor.setUrl(ExcelUtils.getStringCellValue(cell));
                break;
        }
    }

    @Override
    public String toString() {
        return "OrderMonitor{" +
                "orderId='" + orderId + '\'' +
                ", poiId='" + poiId + '\'' +
                ", showNumber=" + showNumber +
                ", touchNumber=" + touchNumber +
                ", url='" + url + '\'' +
                ", time='" + time + '\'' +
                '}';
    }
}
