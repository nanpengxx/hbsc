package com.ifacebox.web.modules.transaction.tackle.model;

import com.ifacebox.web.modules.transaction.order.model.OrderInfo;

public class TackleInfo extends OrderInfo {
    public Integer tackleType;
    public Integer oldMaterialId;
    public Integer newMaterialId;
    public String refundMoney;
    public Integer tackleStatus;
    public Integer newMaterialType;
    public String newMaterialUrl;
    public String newMaterialName;
    public String tackleRemarks;
    public String tackleTime;

    public Integer salesExamine;
    public Integer marketExamine;
    public Integer adminExamine;

    public String salesMsg;
    public String marketMsg;
    public String adminMsg;

    public String salesTime;
    public String marketTime;
    public String adminTime;

    public TackleInfo() {
        super();
    }

    public TackleInfo(OrderInfo orderInfo) {
        this.orderId = orderInfo.getOrderId();
        this.refundMoney = orderInfo.getPayMoney();
        this.createUser = orderInfo.getCreateUser();
    }

    public Integer getSalesExamine() {
        return salesExamine;
    }

    public void setSalesExamine(Integer salesExamine) {
        this.salesExamine = salesExamine;
    }

    public Integer getMarketExamine() {
        return marketExamine;
    }

    public void setMarketExamine(Integer marketExamine) {
        this.marketExamine = marketExamine;
    }

    public Integer getAdminExamine() {
        return adminExamine;
    }

    public void setAdminExamine(Integer adminExamine) {
        this.adminExamine = adminExamine;
    }

    public String getSalesMsg() {
        return salesMsg;
    }

    public void setSalesMsg(String salesMsg) {
        this.salesMsg = salesMsg;
    }

    public String getMarketMsg() {
        return marketMsg;
    }

    public void setMarketMsg(String marketMsg) {
        this.marketMsg = marketMsg;
    }

    public String getAdminMsg() {
        return adminMsg;
    }

    public void setAdminMsg(String adminMsg) {
        this.adminMsg = adminMsg;
    }

    public String getSalesTime() {
        return salesTime;
    }

    public void setSalesTime(String salesTime) {
        this.salesTime = salesTime;
    }

    public String getMarketTime() {
        return marketTime;
    }

    public void setMarketTime(String marketTime) {
        this.marketTime = marketTime;
    }

    public String getAdminTime() {
        return adminTime;
    }

    public void setAdminTime(String adminTime) {
        this.adminTime = adminTime;
    }

    public String getTackleRemarks() {
        return tackleRemarks;
    }

    public void setTackleRemarks(String tackleRemarks) {
        this.tackleRemarks = tackleRemarks;
    }

    public String getTackleTime() {
        return tackleTime;
    }

    public void setTackleTime(String tackleTime) {
        this.tackleTime = tackleTime;
    }

    public Integer getNewMaterialType() {
        return newMaterialType;
    }

    public void setNewMaterialType(Integer newMaterialType) {
        this.newMaterialType = newMaterialType;
    }

    public String getNewMaterialUrl() {
        return newMaterialUrl;
    }

    public void setNewMaterialUrl(String newMaterialUrl) {
        this.newMaterialUrl = newMaterialUrl;
    }

    public String getNewMaterialName() {
        return newMaterialName;
    }

    public void setNewMaterialName(String newMaterialName) {
        this.newMaterialName = newMaterialName;
    }

    public Integer getTackleStatus() {
        return tackleStatus;
    }

    public void setTackleStatus(Integer tackleStatus) {
        this.tackleStatus = tackleStatus;
    }

    public Integer getTackleType() {
        return tackleType;
    }

    public void setTackleType(Integer tackleType) {
        this.tackleType = tackleType;
    }

    public Integer getOldMaterialId() {
        return oldMaterialId;
    }

    public void setOldMaterialId(Integer oldMaterialId) {
        this.oldMaterialId = oldMaterialId;
    }

    public Integer getNewMaterialId() {
        return newMaterialId;
    }

    public void setNewMaterialId(Integer newMaterialId) {
        this.newMaterialId = newMaterialId;
    }

    public String getRefundMoney() {
        return refundMoney;
    }

    public void setRefundMoney(String refundMoney) {
        this.refundMoney = refundMoney;
    }
}
