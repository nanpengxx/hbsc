package com.ifacebox.web.modules.finance.model;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelCollection;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;

import java.util.List;

public class FinanceAppBillExcel {

    @ExcelIgnore
    private String id;

    @Excel(name="用户名称",width = 20,needMerge = true)
    private String username;
    //开票金额
    @Excel(name="开票金额",width = 20,needMerge = true)
    private String  billAmount;
    @ExcelIgnore
    private String billBankNo;
    @ExcelIgnore
    private String billBankName;
    @ExcelIgnore
    private String billType;
    @Excel(name="税号",width = 30,needMerge = true)
    private String billNo;
    @ExcelIgnore
    private String billRate;
    @Excel(name="名称",width = 40,needMerge = true)
    private String company;
    @Excel(name="公司地址",width = 20,needMerge = true)
    private String companyAddr;
    @ExcelIgnore
    private String contact;
    @ExcelIgnore
    private String telephone;
    @ExcelIgnore
    private String companyTelephone;
    @ExcelIgnore
    private String postalCode;
    @ExcelIgnore
    private String postalAddr;
    @ExcelIgnore
    private String userId;
    //创建时间
    @Excel(name="时间",width = 20,needMerge = true)
    private String createTime;

    @ExcelCollection(name="交易内容")
    public List<FinanceRechargeDetailInfoExcel> detailInfoExcelList;


    public FinanceAppBillExcel() {
    }

    public String getBillAmount() {
        return billAmount;
    }

    public void setBillAmount(String billAmount) {
        this.billAmount = billAmount;
    }

    public String getBillBankNo() {
        return billBankNo;
    }

    public void setBillBankNo(String billBankNo) {
        this.billBankNo = billBankNo;
    }

    public String getBillBankName() {
        return billBankName;
    }

    public void setBillBankName(String billBankName) {
        this.billBankName = billBankName;
    }

    public String getBillType() {
        return billType;
    }

    public void setBillType(String billType) {
        this.billType = billType;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getBillRate() {
        return billRate;
    }

    public void setBillRate(String billRate) {
        this.billRate = billRate;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getCompanyAddr() {
        return companyAddr;
    }

    public void setCompanyAddr(String companyAddr) {
        this.companyAddr = companyAddr;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getCompanyTelephone() {
        return companyTelephone;
    }

    public void setCompanyTelephone(String companyTelephone) {
        this.companyTelephone = companyTelephone;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getPostalAddr() {
        return postalAddr;
    }

    public void setPostalAddr(String postalAddr) {
        this.postalAddr = postalAddr;
    }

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

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<FinanceRechargeDetailInfoExcel> getDetailInfoExcelList() {
        return detailInfoExcelList;
    }

    public void setDetailInfoExcelList(List<FinanceRechargeDetailInfoExcel> detailInfoExcelList) {
        this.detailInfoExcelList = detailInfoExcelList;
    }
}
