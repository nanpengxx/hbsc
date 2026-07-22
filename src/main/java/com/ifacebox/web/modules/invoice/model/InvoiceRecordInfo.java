package com.ifacebox.web.modules.invoice.model;

/**
 * @Author : zyq
 * @Date: 2024-11-11
 */
public class InvoiceRecordInfo extends InvoiceApplyInfo{

    //申请开票id
    private Integer applyId;

    //开票金额
    private String actualAmount;

    //发票路径
    private String billPath;

    private Integer recordId;

    private String recordCreateTime;


    public InvoiceRecordInfo() {
    }

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public Integer getApplyId() {
        return applyId;
    }

    public void setApplyId(Integer applyId) {
        this.applyId = applyId;
    }

    public String getActualAmount() {
        return actualAmount;
    }

    public void setActualAmount(String actualAmount) {
        this.actualAmount = actualAmount;
    }

    public String getBillPath() {
        return billPath;
    }

    public void setBillPath(String billPath) {
        this.billPath = billPath;
    }

    public String getRecordCreateTime() {
        return recordCreateTime;
    }

    public void setRecordCreateTime(String recordCreateTime) {
        this.recordCreateTime = recordCreateTime;
    }

    @Override
    public String toString() {
        return "InvoiceRecordInfo{" +
                "applyId=" + applyId +
                ", actualAmount='" + actualAmount + '\'' +
                ", billPath='" + billPath + '\'' +
                ", recordId=" + recordId +
                ", recordCreateTime='" + recordCreateTime + '\'' +
                '}';
    }
}
