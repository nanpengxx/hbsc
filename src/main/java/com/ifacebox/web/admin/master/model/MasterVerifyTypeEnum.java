package com.ifacebox.web.admin.master.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum MasterVerifyTypeEnum {

    VERIFY_DEFAULT(0, "待审"),
    VERIFY_OK(1, "通过"),
    VERIFY_UN_OK(2, "拒绝");

    private Integer type;
    private String name;


    MasterVerifyTypeEnum(Integer type, String name) {
        this.type = type;
        this.name = name;
    }

    public static List<Map<String, Object>> toArray() {
        List<Map<String, Object>> items = new ArrayList<>();
        //admin账户和管理员账户，可以创建所有账户；其它的只可创自己类型的账户
        for (MasterVerifyTypeEnum status : MasterVerifyTypeEnum.values()) {
            Map<String, Object> item = new HashMap<>();
            item.put("verifyId", status.getType());
            item.put("verifyExplain", status.getName());
            items.add(item);
        }
        return items;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
