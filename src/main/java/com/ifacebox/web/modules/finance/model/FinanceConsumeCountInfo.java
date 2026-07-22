package com.ifacebox.web.modules.finance.model;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;

/**
 * 消费统计表
 */
@HeadRowHeight(20)
public class FinanceConsumeCountInfo {

    @ExcelIgnore
    private String userId;
    @ExcelProperty(value="用户名称",index = 0)
    @ColumnWidth(16)
    private String username;

    @ExcelIgnore
    private String type;


    //用户类型
    @ExcelIgnore
    private String userType;

    @ExcelProperty(value="用户类型",index = 1)
    @ColumnWidth(16)
    private String typeExplain;

    //消费金额
    @ExcelProperty(value="消费金额",index = 2)
    @ColumnWidth(16)
    private Double rechargeAmount;

    //统计开始时间
    @ExcelIgnore
    private String startTime;

    //统计接受时间
    @ExcelIgnore
    private String endTime;

    @ExcelIgnore
    private String rechargeUser;

    //订单编号
    @ExcelProperty(value="订单编号",index = 3)
    @ColumnWidth(28)
    private String orderId;

    //订单名称
    @ExcelProperty(value="订单名称",index = 4)
    @ColumnWidth(20)
    private String orderName;

    //交易时间
    @ExcelProperty(value="交易时间",index = 5)
    @ColumnWidth(20)
    private String createTime;

    @ExcelIgnore
    private Integer orderNumber;


    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getRechargeUser() {
        return rechargeUser;
    }

    public void setRechargeUser(String rechargeUser) {
        this.rechargeUser = rechargeUser;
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

    public Double getRechargeAmount() {
        return rechargeAmount;
    }

    public void setRechargeAmount(Double rechargeAmount) {
        this.rechargeAmount = rechargeAmount;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public Integer getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(Integer orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getTypeExplain() {
        return typeExplain;
    }

    public void setTypeExplain(String typeExplain) {
        this.typeExplain = typeExplain;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }
}
