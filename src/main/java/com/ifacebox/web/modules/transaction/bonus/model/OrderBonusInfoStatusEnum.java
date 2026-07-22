package com.ifacebox.web.modules.transaction.bonus.model;

public enum OrderBonusInfoStatusEnum {

    STATUS_OK(1,"已审核"),
    STATUS_DEFAULT(2,"未审核");

    private Integer status;
    private String  statusExplain;

    OrderBonusInfoStatusEnum(Integer status, String statusExplain) {
        this.status = status;
        this.statusExplain = statusExplain;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatusExplain() {
        return statusExplain;
    }

    public void setStatusExplain(String statusExplain) {
        this.statusExplain = statusExplain;
    }
}
