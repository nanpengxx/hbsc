package com.ifacebox.web.modules.invoice.model;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.excel.annotation.ExcelProperty;

import java.io.Serializable;

/**
 * @Author : zyq
 * @Date: 2024-11-14
 */
public class InvoiceRecordExcelInfo implements Serializable {

    //申请开票id
    private Integer applyId;

    //开票金额
    @Excel(name="发票金额",width = 20)
    private String actualAmount;


    private Integer recordId;

    //发票路径
    @Excel(name = "发票",width = 60)
    private String billPath;

    @Excel(name="开票日期",width = 20)
    private String createTime;


    public InvoiceRecordExcelInfo() {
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

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}
