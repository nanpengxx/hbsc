package com.ifacebox.web.modules.invoice.model;

/**
 * @Author : zyq
 * @Date: 2024-11-15
 */
public enum  AuditStatusEnum {

    /**
     * 待审
     */
    PENDING("0","待审"),
    /**
     * 同意
     */
    APPROVED("1","同意"),
    /**
     * 拒绝
     */
    REJECTED("2","拒绝");

    AuditStatusEnum() {
    }

    AuditStatusEnum(String auditStatus, String auditStatusExplain) {
        this.auditStatus = auditStatus;
        this.auditStatusExplain = auditStatusExplain;
    }

    private String auditStatus;

    private String auditStatusExplain;

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getAuditStatusExplain() {
        return auditStatusExplain;
    }

    public void setAuditStatusExplain(String auditStatusExplain) {
        this.auditStatusExplain = auditStatusExplain;
    }
}
