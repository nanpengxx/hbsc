package com.ifacebox.web.admin.master.model;

import javax.validation.constraints.NotBlank;

/**
 * 用户部门管理
 */
public class MasterUserDepartment {

    private Integer id;

    //部门
    @NotBlank(message = "部门名称不能为空！")
    private String department;

    //备注信息
    private String remarks;

    //创建用户
    private String createUser;

    //创建时间
    private String createTime;

    public MasterUserDepartment() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "MasterUserDepartment{" +
                "id=" + id +
                ", department='" + department + '\'' +
                ", remarks='" + remarks + '\'' +
                ", createUser='" + createUser + '\'' +
                ", createTime='" + createTime + '\'' +
                '}';
    }
}
