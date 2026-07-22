package com.ifacebox.web.modules.invoice.model;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelCollection;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.enums.poi.HorizontalAlignmentEnum;
import com.ifacebox.web.modules.invoice.convert.AuditStatusConvert;
import com.ifacebox.web.modules.invoice.convert.InvoicingStatusConvert;

import java.io.Serializable;
import java.util.List;

/**
 * @Author : zyq
 * @Date: 2024-11-08
 * 申请开票信息
 */
@HeadRowHeight(20)
public class InvoiceApplyInfo implements Serializable {

    @ExcelIgnore
    private Integer id;

    //申请用户编号
    @ExcelIgnore
    protected String applyUserId;

    //申请账号名称
    @ExcelProperty(value="用户名称",index = 0)
    @Excel(name="用户名称",width = 20,needMerge = true)
    @ColumnWidth(16)

    protected String applyUsername;

    // 抬头类型
    @ExcelIgnore
    protected String invoiceType;

    // 发票抬头
    @ExcelProperty(value="发票抬头",index = 2)
    @ColumnWidth(16)
    protected String invoiceTitle;

    // 发票税号
    @ExcelProperty(value="发票税号",index = 3)
    @ColumnWidth(16)
    protected String taxNumber;

    // 发票金额
    @ExcelProperty(value="发票金额",index = 9)
    @ColumnWidth(16)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.RIGHT)
    protected String invoiceAmount;

    // 联系地址
    @ExcelProperty(value="联系地址",index = 4)
    @ColumnWidth(16)
    protected String contactAddress;

    // 联系电话
    @ExcelProperty(value="联系电话",index = 5)
    @ColumnWidth(16)
    protected String contactPhone;

    // 开户银行
    @ExcelProperty(value="开户银行",index = 6)
    @ColumnWidth(16)
    protected String bankName;

    // 银行账户
    @ExcelProperty(value="银行账户",index = 7)
    @ColumnWidth(16)
    protected String bankAccount;

    // 备注信息
    @ExcelProperty(value="备注信息",index = 8)
    @ColumnWidth(16)
    protected String remarks;

    //创建时间
    @ExcelProperty(value="申请时间",index = 15)
    @ColumnWidth(16)
    protected String createTime;

    //审核状态
    @ExcelProperty(value="审核状态",index = 13,converter = AuditStatusConvert.class)
    @ColumnWidth(16)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    protected String auditStatus;

    //审核信息
    @ExcelProperty(value="审核信息",index = 14)
    @ColumnWidth(16)
    protected String auditInfo;

    //开票状态
    @ExcelProperty(value="开票状态",index = 12,converter = InvoicingStatusConvert.class)
    @ColumnWidth(16)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    protected String invoicingStatus;

    //已开票金额
    @ExcelProperty(value="已开票金额",index = 10)
    @ColumnWidth(16)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.RIGHT)
    protected String invoicedAmount;

    //发票张数
    @ExcelProperty(value="发票张数",index = 11)
    @ColumnWidth(16)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.RIGHT)
    protected String invoiceNumber;

    //流水业务编号
    @ExcelIgnore
    protected String businessNo;

    @ExcelIgnore
    private String userType;

    @ExcelProperty(value="用户类型",index = 1)
    @ColumnWidth(16)
    private String userTypeExplain;

    @ExcelIgnore
    private List<InvoiceRecordExcelInfo> downInfoList;


    public InvoiceApplyInfo() {
    }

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

    public String getInvoiceAmount() {
        return invoiceAmount;
    }

    public void setInvoiceAmount(String invoiceAmount) {
        this.invoiceAmount = invoiceAmount;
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

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public List<InvoiceRecordExcelInfo> getDownInfoList() {
        return downInfoList;
    }

    public void setDownInfoList(List<InvoiceRecordExcelInfo> downInfoList) {
        this.downInfoList = downInfoList;
    }


}
