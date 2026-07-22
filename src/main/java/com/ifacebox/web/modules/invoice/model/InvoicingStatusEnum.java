package com.ifacebox.web.modules.invoice.model;

/**
 * @Author : zyq
 * @Date: 2024-11-15
 */
public enum InvoicingStatusEnum {
    /**
     * 待开票
     */
    PENDING_INVOICING("0","待开票"),
    /**
     * 已开票
     */
    INVOICED("1","已开票");

    InvoicingStatusEnum() {
    }

    InvoicingStatusEnum(String invoicingStatus, String invoicingStatusExplain) {
        this.invoicingStatus = invoicingStatus;
        this.invoicingStatusExplain = invoicingStatusExplain;
    }

    private String invoicingStatus;

    private String invoicingStatusExplain;

    public String getInvoicingStatus() {
        return invoicingStatus;
    }

    public void setInvoicingStatus(String invoicingStatus) {
        this.invoicingStatus = invoicingStatus;
    }

    public String getInvoicingStatusExplain() {
        return invoicingStatusExplain;
    }

    public void setInvoicingStatusExplain(String invoicingStatusExplain) {
        this.invoicingStatusExplain = invoicingStatusExplain;
    }
}
