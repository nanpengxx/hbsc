package com.ifacebox.web.admin.master.model;

import com.ifacebox.web.common.model.Pagination;

public class MasterUserDepartmentQuery extends Pagination {

    private String createUser;

    public MasterUserDepartmentQuery() {
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }
}
