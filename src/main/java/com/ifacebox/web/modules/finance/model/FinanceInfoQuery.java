package com.ifacebox.web.modules.finance.model;

import com.ifacebox.web.common.model.Pagination;

public class FinanceInfoQuery  extends Pagination {
    //开户行账户
    private String bankNo;
    //开户行名称
    private String bankName;
    //联系人
    private String contact;
    //联系方式
    private String telephone;

    private Integer userId;
    private String userName;

    private String company;

    private String billBankNo;

    private String billNo;

    private Integer examineStatus;
    private Integer salespersonStatus;
    private String createUser;

    public FinanceInfoQuery() {

    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public Integer getSalespersonStatus() {
        return salespersonStatus;
    }

    public void setSalespersonStatus(Integer salespersonStatus) {
        this.salespersonStatus = salespersonStatus;
    }

    public String getBankNo() {
        return bankNo;
    }

    public void setBankNo(String bankNo) {
        this.bankNo = bankNo;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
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

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getBillBankNo() {
        return billBankNo;
    }

    public void setBillBankNo(String billBankNo) {
        this.billBankNo = billBankNo;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getExamineStatus() {
        return examineStatus;
    }

    public void setExamineStatus(Integer examineStatus) {
        this.examineStatus = examineStatus;
    }
}
