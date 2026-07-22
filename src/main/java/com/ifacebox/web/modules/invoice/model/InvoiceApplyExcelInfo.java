package com.ifacebox.web.modules.invoice.model;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelCollection;
import com.alibaba.excel.annotation.ExcelIgnore;

import java.util.List;

/**
 * @Author : zyq
 * @Date: 2024-11-15
 */
public class InvoiceApplyExcelInfo {

    @ExcelIgnore
    private Integer id;

    //申请用户编号
    @ExcelIgnore
    protected String applyUserId;

    @Excel(name="用户名称",width = 20,needMerge = true,orderNum = "0")
    protected String applyUsername;

    // 抬头类型
    @ExcelIgnore
    protected String invoiceType;

    // 发票抬头
    @Excel(name="发票抬头",width = 20,needMerge = true,orderNum = "2")
    protected String invoiceTitle;

    // 发票税号
    @Excel(name="发票税号",width = 20,needMerge = true,orderNum = "3")
    protected String taxNumber;

    // 发票金额
    @Excel(name="发票金额",width = 20,needMerge = true,orderNum = "12")
    protected String invoiceAmount;

    // 联系地址
    @Excel(name="联系地址",width = 20,needMerge = true,orderNum = "4")
    protected String contactAddress;

    // 联系电话
    @Excel(name="联系电话",width = 20,needMerge = true,orderNum = "5")
    protected String contactPhone;

    // 开户银行
    @Excel(name="开户银行",width = 20,needMerge = true,orderNum = "6")
    protected String bankName;

    // 银行账户
    @Excel(name="银行账户",width = 20,needMerge = true,orderNum = "7")
    protected String bankAccount;

    // 备注信息
    @Excel(name="备注信息",width = 20,needMerge = true,orderNum = "8")
    protected String remarks;

    //创建时间
    @Excel(name="申请日期",width = 20,needMerge = true,orderNum = "15")
    protected String createTime;

    //审核状态
    @Excel(name="审核状态",replace = {"待审_0", "通过_1","拒绝_2"},width = 20,needMerge = true,orderNum = "10")
    protected String auditStatus;

    //审核信息
    @Excel(name="审核信息",width = 20,needMerge = true,orderNum = "11")
    protected String auditInfo;

    //开票状态
    @Excel(name="开票状态",replace = {"待开票_0", "已开票_1"},width = 20,needMerge = true,orderNum = "14")
    protected String invoicingStatus;

    //已开票金额
    @Excel(name="已开票金额",width = 20,needMerge = true,orderNum = "13")
    protected String invoicedAmount;

    //发票张数
    @Excel(name="发票张数",width = 20,needMerge = true,orderNum = "12")
    protected String invoiceNumber;

    //流水业务编号
    @ExcelIgnore
    protected String businessNo;

    @ExcelIgnore
    private String userType;

    @Excel(name="用户类型",width = 20,needMerge = true,orderNum = "1")
    private String userTypeExplain;

    @ExcelCollection(name="开票信息",orderNum = "16")
    private List<InvoiceRecordExcelInfo> downInfoList;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getApplyUserId() {
        return applyUserId;
    }

    public void setApplyUserId(String applyUserId) {
        this.applyUserId = applyUserId;
    }

    public String getApplyUsername() {
        return applyUsername;
    }

    public void setApplyUsername(String applyUsername) {
        this.applyUsername = applyUsername;
    }

    public String getInvoiceType() {
        return invoiceType;
    }

    public void setInvoiceType(String invoiceType) {
        this.invoiceType = invoiceType;
    }

    public String getInvoiceTitle() {
        return invoiceTitle;
    }

    public void setInvoiceTitle(String invoiceTitle) {
        this.invoiceTitle = invoiceTitle;
    }

    public String getTaxNumber() {
        return taxNumber;
    }

    public void setTaxNumber(String taxNumber) {
        this.taxNumber = taxNumber;
    }

    public String getInvoiceAmount() {
        return invoiceAmount;
    }

    public void setInvoiceAmount(String invoiceAmount) {
        this.invoiceAmount = invoiceAmount;
    }

    public String getContactAddress() {
        return contactAddress;
    }

    public void setContactAddress(String contactAddress) {
        this.contactAddress = contactAddress;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getAuditInfo() {
        return auditInfo;
    }

    public void setAuditInfo(String auditInfo) {
        this.auditInfo = auditInfo;
    }

    public String getInvoicingStatus() {
        return invoicingStatus;
    }

    public void setInvoicingStatus(String invoicingStatus) {
        this.invoicingStatus = invoicingStatus;
    }

    public String getInvoicedAmount() {
        return invoicedAmount;
    }

    public void setInvoicedAmount(String invoicedAmount) {
        this.invoicedAmount = invoicedAmount;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public String getBusinessNo() {
        return businessNo;
    }

    public void setBusinessNo(String businessNo) {
        this.businessNo = businessNo;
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

    public List<InvoiceRecordExcelInfo> getDownInfoList() {
        return downInfoList;
    }

    public void setDownInfoList(List<InvoiceRecordExcelInfo> downInfoList) {
        this.downInfoList = downInfoList;
    }
}
