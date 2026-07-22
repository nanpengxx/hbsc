package com.ifacebox.web.modules.finance.model;

/**
 * 是否透支：
 * 1-允许透支；0-不允许透支
 * @Author : zyq
 * @Date: 2024-11-19
 */
public enum OverdraftStatusEnum {
    /**
     * 是否允许透支，1-允许透支
     */
    ALLOW_OVERDRAFT("1","是"),
    /**
     * 是否允许透支，0-不允许透支
     */
    NO_OVERDRAFT("0","否");


    private String overdraftStatus;

    private String overdraftStatusExplain;

    OverdraftStatusEnum() {
    }

    OverdraftStatusEnum(String overdraftStatus, String overdraftStatusExplain) {
        this.overdraftStatus = overdraftStatus;
        this.overdraftStatusExplain = overdraftStatusExplain;
    }

    public String getOverdraftStatus() {
        return overdraftStatus;
    }

    public void setOverdraftStatus(String overdraftStatus) {
        this.overdraftStatus = overdraftStatus;
    }

    public String getOverdraftStatusExplain() {
        return overdraftStatusExplain;
    }

    public void setOverdraftStatusExplain(String overdraftStatusExplain) {
        this.overdraftStatusExplain = overdraftStatusExplain;
    }
}
