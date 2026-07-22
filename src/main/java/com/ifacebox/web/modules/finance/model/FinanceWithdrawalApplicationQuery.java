package com.ifacebox.web.modules.finance.model;

import com.ifacebox.web.common.model.Pagination;

public class FinanceWithdrawalApplicationQuery extends Pagination {

    private String username;

    private String status;

    //支付状态
    private String payStatus;

    //
    private String sellStatus;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(String payStatus) {
        this.payStatus = payStatus;
    }

    public String getSellStatus() {
        return sellStatus;
    }

    public void setSellStatus(String sellStatus) {
        this.sellStatus = sellStatus;
    }
}
