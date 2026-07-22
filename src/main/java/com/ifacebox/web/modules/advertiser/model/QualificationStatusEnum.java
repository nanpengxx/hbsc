package com.ifacebox.web.modules.advertiser.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum QualificationStatusEnum {


    DEFAULT(0, "未审核"),
    VERIFIED_OK(1, "审核通过"),
    VERIFIED_FAIL(2, "审核不通过");

    private Integer status;
    private String statusExplain;

    QualificationStatusEnum(Integer status, String statusExplain) {
        this.status = status;
        this.statusExplain = statusExplain;
    }

    public static List<Map<String, Object>> toArray() {
        List<Map<String, Object>> items = new ArrayList<>();
        for (QualificationStatusEnum status : QualificationStatusEnum.values()) {
            Map<String, Object> item = new HashMap<>();
            item.put("status", status.getStatus());
            item.put("statusExplain", status.getStatusExplain());
            items.add(item);
        }
        return items;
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
