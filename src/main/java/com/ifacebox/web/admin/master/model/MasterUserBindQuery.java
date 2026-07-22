package com.ifacebox.web.admin.master.model;

import com.ifacebox.web.common.model.Pagination;

public class MasterUserBindQuery extends Pagination {

    private String userId;
    private String bindUserId;
    private String name;
    private String username;

    public MasterUserBindQuery() {
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getBindUserId() {
        return bindUserId;
    }

    public void setBindUserId(String bindUserId) {
        this.bindUserId = bindUserId;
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
}
