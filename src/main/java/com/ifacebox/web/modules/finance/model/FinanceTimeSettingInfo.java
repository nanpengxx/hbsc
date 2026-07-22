package com.ifacebox.web.modules.finance.model;

import javax.validation.constraints.NotBlank;

/**
 * @Author : zyq
 * @Date: 2024-11-25
 */
public class FinanceTimeSettingInfo {

    private String id;
    @NotBlank(message = "时间不可为空！")
    private String createTime;

    public FinanceTimeSettingInfo() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}
