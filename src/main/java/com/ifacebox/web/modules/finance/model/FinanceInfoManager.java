package com.ifacebox.web.modules.finance.model;

/**
 * 财务信息管理
 */
public class FinanceInfoManager {
    private Integer id;
    //财务:开户行账户
    private String bankNo;
    //财务:开户行名称
    private String bankName;
    //财务:公司名称
    private String financeCompany;
    //充值申请金额
    private String applyMoney;

    //发票开户行账户
    private String billBankNo;
    //发票开户行名称
    private String billBankName;
    //发票类型
    private String billType;
    //发票税号
    private String billNo;
    //发票税率
    private String billRate;
    //公司名称
    private String company;
    //公司地址
    private String companyAddr;
    //公司电话
    private String companyTelephone;

    //联系人
    private String contact;
    //联系方式
    private String telephone;
    //邮政编码
    private String postalCode;
    //邮政地址
    private String postalAddr;

    //用户名称
    private String userName;

    //用户id
    private String userId;

    //提成系数
    private String commissionRatio;

    //财务类型
    private String type;

    private String createTime;

    private Integer examineStatus;
    private String examineMsg;
    private String examineUser;

    private Integer salespersonStatus;
    private String salespersonMsg;
    private String salespersonUser;

    private String userType;
    private String userTypeExplain;

    private String remarks;

    public String getExamineUser() {
        return examineUser;
    }

    public void setExamineUser(String examineUser) {
        this.examineUser = examineUser;
    }

    public String getExamineMsg() {
        return examineMsg;
    }

    public void setExamineMsg(String examineMsg) {
        this.examineMsg = examineMsg;
    }

    public Integer getExamineStatus() {
        return examineStatus;
    }

    public void setExamineStatus(Integer examineStatus) {
        this.examineStatus = examineStatus;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getApplyMoney() {
        return applyMoney;
    }

    public void setApplyMoney(String applyMoney) {
        this.applyMoney = applyMoney;
    }

    public FinanceInfoManager() {
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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


    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCommissionRatio() {
        return commissionRatio;
    }

    public void setCommissionRatio(String commissionRatio) {
        this.commissionRatio = commissionRatio;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFinanceCompany() {
        return financeCompany;
    }

    public void setFinanceCompany(String financeCompany) {
        this.financeCompany = financeCompany;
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

    public String getCompanyTelephone() {
        return companyTelephone;
    }

    public void setCompanyTelephone(String companyTelephone) {
        this.companyTelephone = companyTelephone;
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

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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

    public String getSalespersonUser() {
        return salespersonUser;
    }

    public void setSalespersonUser(String salespersonUser) {
        this.salespersonUser = salespersonUser;
    }
}
