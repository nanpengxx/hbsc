package com.ifacebox.web.admin.master.model;

import com.ifacebox.web.common.model.Pagination;

/**
 * @author znn
 */
public class MasterUserQuery extends Pagination {

    private String name;

    private String username;

    private String company;

    private String type;

    private String createUser;

    private String departmentId;


    public MasterUserQuery() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }

    @Override
    public String toString() {
        return "MasterUserQuery{" +
                "name='" + name + '\'' +
                ", username='" + username + '\'' +
                ", company='" + company + '\'' +
                ", type='" + type + '\'' +
                ", createUser='" + createUser + '\'' +
                '}';
    }
}
