package com.ifacebox.web.modules.finance.model;


import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelCollection;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;

import java.util.List;

public class FinanceBonusCountExcelInfo {

    @Excel(name="用户名称",width = 20,needMerge = true)
    private String username;
    @Excel(name="用户类型",width = 20,needMerge = true)
    private String userType;

    @ExcelIgnore
    private String userId;

    @Excel(name="消费金额",width = 20,needMerge = true)
    private Double rechargeAmount;

    @Excel(name="订单编号",width = 28,needMerge = true)
    private String orderId;

    @Excel(name="订单名称",width = 20,needMerge = true)
    private String orderName;

    @Excel(name="交易时间",width = 20,needMerge = true)
    private String createTime;

    @ExcelCollection(name="佣金分配")
    private List<FinanceBonusExcelInfo> list;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Double getRechargeAmount() {
        return rechargeAmount;
    }

    public void setRechargeAmount(Double rechargeAmount) {
        this.rechargeAmount = rechargeAmount;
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

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public List<FinanceBonusExcelInfo> getList() {
        return list;
    }

    public void setList(List<FinanceBonusExcelInfo> list) {
        this.list = list;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }
}
