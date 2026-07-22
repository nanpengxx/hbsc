package com.ifacebox.web.modules.finance.model;


import com.ifacebox.web.common.model.Pagination;

public class FinanceRechargeInfoQuery extends Pagination {

    protected String userName;

    protected String type;

    protected String startTime;

    protected String endTime;

    //用户类型
    protected String userType;

    protected String overdraftStatus;

    protected String overdraftVerifyStatus;

    public FinanceRechargeInfoQuery() {
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getOverdraftStatus() {
        return overdraftStatus;
    }

    public void setOverdraftStatus(String overdraftStatus) {
        this.overdraftStatus = overdraftStatus;
    }

    public String getOverdraftVerifyStatus() {
        return overdraftVerifyStatus;
    }

    public void setOverdraftVerifyStatus(String overdraftVerifyStatus) {
        this.overdraftVerifyStatus = overdraftVerifyStatus;
    }
}
