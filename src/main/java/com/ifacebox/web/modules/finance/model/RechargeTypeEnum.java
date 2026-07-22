package com.ifacebox.web.modules.finance.model;

/**
 * 交易类型
 */
public enum  RechargeTypeEnum {

    //充值
    TYPE_CHARGE("1", "充值"),
    //退款
    TYPE_REFUND("2", "退款"),
    //消费
    TYPE_CONSUME("3","消费");

    private String  type;
    private String name;

    RechargeTypeEnum(String type, String name) {
        this.type = type;
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
