package com.ifacebox.web.admin.master.model;

import javax.validation.constraints.NotBlank;

public class MasterCompany {

    private String id;

    @NotBlank(message = "公司名称不能为空！")
    private String company;

    private String remarks;

    public MasterCompany() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    @Override
    public String toString() {
        return "MasterCompany{" +
                "id='" + id + '\'' +
                ", company='" + company + '\'' +
                ", remarks='" + remarks + '\'' +
                '}';
    }
}
