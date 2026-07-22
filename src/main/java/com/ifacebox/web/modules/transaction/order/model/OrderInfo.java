package com.ifacebox.web.modules.transaction.order.model;

import com.ifacebox.web.common.model.Pagination;

public class OrderInfo extends Pagination {
    public static final String TIME_SPLIT = " - ";
    public static final Integer ORDER_NORMAL_STATUS = 1;
    public static final Integer ORDER_REFUND_STATUS = 2;

    public Integer id;
    //订单ID
    public String orderId;
    //订单名称
    public String orderName;
    //订单描述
    public String describes;
    //开始时间
    public String startTime;
    //结束时间
    public String endTime;
    //广告形式id
    public String adsType;
    //广告形式名称
    public String adsTypeName;
    //广告类型
    public String materialType;
    //广告路径
    public String materialUrl;
    //广告ID
    public Integer materialId;
    //广告大小
    public Integer materialSize;
    //广告md5
    public String materialMd5;
    //广告名称
    public String materialName;
    //操作用户
    public String OperateUser;
    //创建用户
    public String createUser;
    //创建时间
    public String createTime;
    //更新时间
    public String updateTime;
    //理论金额
    public String theoryMoney;
    //折扣
    public String payMoney;
    //时间金额
    public String actualMoney;

    public Integer scheduleStatus;
    public String scheduleMsg;

    public Integer salespersonStatus;
    public String salespersonMsg;

    public Integer examineStatus;
    public String examineMsg;

    public Integer discountStatus;
    public String discountMsg;

    public String mediaName;

    public Integer scExamineStatus;
    public String scExamineMsg;

    public Integer consumeDay;
    public String consumeTime;
    public String consumeMoney;
    public Integer orderNum;
    public Integer showNum;
    public String remarks;

    public Integer orderStatus;

    public String ChannelAgentUser;

    public String companyId;

    public String company;

    //所属公司指定状态
    public String companyStatus;

    public OrderInfo() {
        super();
    }

    public OrderInfo(String consumeMoney,Integer orderNum,Integer showNum,String consumeTime) {
        this.consumeMoney = consumeMoney;
        this.consumeTime = consumeTime;
        this.orderNum = orderNum;
        this.showNum = showNum;
    }

    public Integer getSalespersonStatus() {
        return salespersonStatus;
    }

    public void setSalespersonStatus(Integer salespersonStatus) {
        this.salespersonStatus = salespersonStatus;
    }

    public String getSalespersonMsg() {
        return salespersonMsg;
    }

    public void setSalespersonMsg(String salespersonMsg) {
        this.salespersonMsg = salespersonMsg;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Integer getShowNum() {
        return showNum;
    }

    public void setShowNum(Integer showNum) {
        this.showNum = showNum;
    }

    public Integer getOrderNum() {
        return orderNum;
    }

    public void setOrderNum(Integer orderNum) {
        this.orderNum = orderNum;
    }

    public String getConsumeTime() {
        return consumeTime;
    }

    public void setConsumeTime(String consumeTime) {
        this.consumeTime = consumeTime;
    }

    public Integer getConsumeDay() {
        return consumeDay;
    }

    public void setConsumeDay(Integer consumeDay) {
        this.consumeDay = consumeDay;
    }

    public Integer getScheduleStatus() {
        return scheduleStatus;
    }

    public void setScheduleStatus(Integer scheduleStatus) {
        this.scheduleStatus = scheduleStatus;
    }

    public String getScheduleMsg() {
        return scheduleMsg;
    }

    public void setScheduleMsg(String scheduleMsg) {
        this.scheduleMsg = scheduleMsg;
    }

    public String getMediaName() {
        return mediaName;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setMediaName(String mediaName) {
        this.mediaName = mediaName;
    }

    public Integer getScExamineStatus() {
        return scExamineStatus;
    }

    public void setScExamineStatus(Integer scExamineStatus) {
        this.scExamineStatus = scExamineStatus;
    }

    public String getScExamineMsg() {
        return scExamineMsg;
    }

    public void setScExamineMsg(String scExamineMsg) {
        this.scExamineMsg = scExamineMsg;
    }

    public Integer payStatus;

    public Integer getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(Integer payStatus) {
        this.payStatus = payStatus;
    }

    public String getDiscountMsg() {
        return discountMsg;
    }

    public void setDiscountMsg(String discountMsg) {
        this.discountMsg = discountMsg;
    }

    public Integer getExamineStatus() {
        return examineStatus;
    }

    public void setExamineStatus(Integer examineStatus) {
        this.examineStatus = examineStatus;
    }

    public Integer getDiscountStatus() {
        return discountStatus;
    }

    public void setDiscountStatus(Integer discountStatus) {
        this.discountStatus = discountStatus;
    }

    public String getExamineMsg() {
        return examineMsg;
    }

    public void setExamineMsg(String examineMsg) {
        this.examineMsg = examineMsg;
    }

    public String getAdsType() {
        return adsType;
    }

    public void setAdsType(String adsType) {
        this.adsType = adsType;
    }

    public String getAdsTypeName() {
        return adsTypeName;
    }

    public void setAdsTypeName(String adsTypeName) {
        this.adsTypeName = adsTypeName;
    }

    public String getMaterialUrl() {
        return materialUrl;
    }

    public void setMaterialUrl(String materialUrl) {
        this.materialUrl = materialUrl;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderName() {
        return orderName;
    }

    public void setOrderName(String orderName) {
        this.orderName = orderName;
    }

    public String getDescribes() {
        return describes;
    }

    public void setDescribes(String describes) {
        this.describes = describes;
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

    public Integer getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Integer materialId) {
        this.materialId = materialId;
    }

    public String getOperateUser() {
        return OperateUser;
    }

    public void setOperateUser(String operateUser) {
        OperateUser = operateUser;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }


    public static String getPayMoney(OrderInfo orderInfo){
        //订单设置的折扣审核通过
        if (orderInfo.getDiscountStatus()==null||orderInfo.getDiscountStatus()==1){
            return orderInfo.getPayMoney();
        }else{
            return orderInfo.getTheoryMoney();
        }
    }

    public Integer getMaterialSize() {
        return materialSize;
    }

    public void setMaterialSize(Integer materialSize) {
        this.materialSize = materialSize;
    }

    public String getMaterialType() {
        return materialType;
    }

    public void setMaterialType(String materialType) {
        this.materialType = materialType;
    }

    public String getMaterialMd5() {
        return materialMd5;
    }

    public void setMaterialMd5(String materialMd5) {
        this.materialMd5 = materialMd5;
    }

    public String getTheoryMoney() {
        return theoryMoney;
    }

    public void setTheoryMoney(String theoryMoney) {
        this.theoryMoney = theoryMoney;
    }

    public String getPayMoney() {
        return payMoney;
    }

    public void setPayMoney(String payMoney) {
        this.payMoney = payMoney;
    }

    public String getActualMoney() {
        return actualMoney;
    }

    public void setActualMoney(String actualMoney) {
        this.actualMoney = actualMoney;
    }

    public String getConsumeMoney() {
        return consumeMoney;
    }

    public void setConsumeMoney(String consumeMoney) {
        this.consumeMoney = consumeMoney;
    }

    public String getChannelAgentUser() {
        return ChannelAgentUser;
    }

    public void setChannelAgentUser(String channelAgentUser) {
        ChannelAgentUser = channelAgentUser;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getCompanyStatus() {
        return companyStatus;
    }

    public void setCompanyStatus(String companyStatus) {
        this.companyStatus = companyStatus;
    }

    @Override
    public String toString() {
        return "OrderInfo{" +
                "id=" + id +
                ", orderId='" + orderId + '\'' +
                ", orderName='" + orderName + '\'' +
                ", describes='" + describes + '\'' +
                ", startTime='" + startTime + '\'' +
                ", endTime='" + endTime + '\'' +
                ", adsType='" + adsType + '\'' +
                ", adsTypeName='" + adsTypeName + '\'' +
                ", materialType=" + materialType +
                ", materialUrl='" + materialUrl + '\'' +
                ", materialId=" + materialId +
                ", materialSize=" + materialSize +
                ", materialMd5=" + materialMd5 +
                ", OperateUser='" + OperateUser + '\'' +
                ", createUser='" + createUser + '\'' +
                ", createTime='" + createTime + '\'' +
                ", updateTime='" + updateTime + '\'' +
                ", theoryMoney=" + theoryMoney +
                ", payMoney=" + payMoney +
                ", actualMoney=" + actualMoney +
                ", discountStatus=" + discountStatus +
                ", discountMsg='" + discountMsg + '\'' +
                ", examineStatus=" + examineStatus +
                ", examineMsg='" + examineMsg + '\'' +
                ", mediaName='" + mediaName + '\'' +
                ", scExamineStatus=" + scExamineStatus +
                ", scExamineMsg='" + scExamineMsg + '\'' +
                ", payStatus=" + payStatus +
                '}';
    }
}
