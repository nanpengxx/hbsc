package com.ifacebox.web.modules.finance.model;

import com.ifacebox.web.common.model.Pagination;

public class FinanceApplyBillQuery extends FinanceRechargeInfoQuery {

    private String billId;

    public FinanceApplyBillQuery() {
    }

    public String getBillId() {
        return billId;
    }

    public void setBillId(String billId) {
        this.billId = billId;
    }
}
