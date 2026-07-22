package com.ifacebox.web.modules.finance.model;

public enum FinanceRefundEnum {

    TOTAL_BAlNCE_TYPE("0", "余额冻结"),
    CREDIT_TYPE("1", "授信冻结");

    private String  frozenType;
    private String  frozenExplain;

    FinanceRefundEnum(String frozenType, String frozenExplain) {
        this.frozenType = frozenType;
        this.frozenExplain = frozenExplain;
    }

    public String getFrozenType() {
        return frozenType;
    }

    public void setFrozenType(String frozenType) {
        this.frozenType = frozenType;
    }

    public String getFrozenExplain() {
        return frozenExplain;
    }

    public void setFrozenExplain(String frozenExplain) {
        this.frozenExplain = frozenExplain;
    }
}
