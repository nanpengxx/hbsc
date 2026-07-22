package com.ifacebox.web.modules.finance.model;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;

import java.util.List;


public class FinanceRechargeDetailInfoExcel {

    @ExcelIgnore
    private Integer id;
    //用户id
    @ExcelIgnore
    private String userId;
    //充值类型 1-充值；2-退款
    @ExcelIgnore
    private String type;

    @ExcelIgnore
    private String userName;

    @Excel(name="交易金额",width = 20)
    private String rechargeAmount;


    //订单编号
    @Excel(name="订单编号",width = 20)
    private String orderId;

    @Excel(name="交易内容",width = 20,needMerge = true)
    private String content;

    @Excel(name="交易时间",width = 20)
    private String createTime;


    @ExcelIgnore
    private String rechargeUser;

    //用户类型
    @ExcelIgnore
    private String userType;


    @ExcelIgnore
    private String userTypeExplain;

    //用户公司名称
    @ExcelIgnore
    private String company;



    //支付类型：账户余额；授信额度
    @ExcelIgnore
    private String payType;

    @ExcelIgnore
    private String billType;

    @ExcelIgnore
    private String billId;



    private List<FinanceRechargeDetailInfoExcel> detailInfoExcelList;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getRechargeAmount() {
        return rechargeAmount;
    }

    public void setRechargeAmount(String rechargeAmount) {
        this.rechargeAmount = rechargeAmount;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getRechargeUser() {
        return rechargeUser;
    }

    public void setRechargeUser(String rechargeUser) {
        this.rechargeUser = rechargeUser;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getUserTypeExplain() {
        return userTypeExplain;
    }

    public void setUserTypeExplain(String userTypeExplain) {
        this.userTypeExplain = userTypeExplain;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public String getBillType() {
        return billType;
    }

    public void setBillType(String billType) {
        this.billType = billType;
    }

    public String getBillId() {
        return billId;
    }

    public void setBillId(String billId) {
        this.billId = billId;
    }

    public List<FinanceRechargeDetailInfoExcel> getDetailInfoExcelList() {
        return detailInfoExcelList;
    }

    public void setDetailInfoExcelList(List<FinanceRechargeDetailInfoExcel> detailInfoExcelList) {
        this.detailInfoExcelList = detailInfoExcelList;
    }
}
