package com.ifacebox.web.modules.transaction.bonus.model;

import com.ifacebox.web.common.model.Pagination;

public class OrderBonusInfoQuery extends Pagination {
    private String orderId;
    private String orderName;
    private String rootUser;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderName() {
        return orderName;
    }

    public void setOrderName(String orderName) {
        this.orderName = orderName;
    }

    public String getRootUser() {
        return rootUser;
    }

    public void setRootUser(String rootUser) {
        this.rootUser = rootUser;
    }
}
