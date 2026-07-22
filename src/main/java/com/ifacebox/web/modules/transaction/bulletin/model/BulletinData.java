package com.ifacebox.web.modules.transaction.bulletin.model;
import com.ifacebox.web.common.model.Pagination;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.transaction.material.model.MaterialInfo;
import com.ifacebox.web.modules.transaction.order.model.OrderMonitor;

import java.util.List;
public class BulletinData{
    public String orderId;
    public MaterialInfo materialInfo;
    public OrderMonitor orderProgress;
    public String province;
    public List<AreaData> areaData;
    public List<PoiInfo> poiList;
    public List<PoiInfo> photoList;
    public Integer poiLimit;
    public Integer poiOffset;
    public Integer poiCount;
    public Integer poiAreaCount;
    public Integer page;

    public List<PoiInfo> getPhotoList() {
        return photoList;
    }

    public void setPhotoList(List<PoiInfo> photoList) {
        this.photoList = photoList;
    }

    public OrderMonitor getOrderProgress() {
        return orderProgress;
    }

    public void setOrderProgress(OrderMonitor orderProgress) {
        this.orderProgress = orderProgress;
    }

    public MaterialInfo getMaterialInfo() {
        return materialInfo;
    }

    public void setMaterialInfo(MaterialInfo materialInfo) {
        this.materialInfo = materialInfo;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Integer getPoiLimit() {
        return poiLimit;
    }

    public void setPoiLimit(Integer poiLimit) {
        this.poiLimit = poiLimit;
    }

    public Integer getPoiCount() {
        return poiCount;
    }

    public void setPoiCount(Integer poiCount) {
        this.poiCount = poiCount;
    }

    public List<PoiInfo> getPoiList() {
        return poiList;
    }

    public void setPoiList(List<PoiInfo> poiList) {
        this.poiList = poiList;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public List<AreaData> getAreaData() {
        return areaData;
    }

    public void setAreaData(List<AreaData> areaData) {
        this.areaData = areaData;
    }


    public void setPoiOffset(Integer poiOffset) {
        this.poiOffset = poiOffset;
    }

    public Integer getPoiAreaCount() {
        return poiAreaCount;
    }

    public void setPoiAreaCount(Integer poiAreaCount) {
        this.poiAreaCount = poiAreaCount;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getPoiOffset() {
        if (page != null && page > 0) {
            poiOffset = page - 1;
            if (poiLimit != null) {
                poiOffset = poiOffset * poiLimit;
            }
        } else {
            poiOffset = 0;
        }
        return poiOffset;
    }


}
