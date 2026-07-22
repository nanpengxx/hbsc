package com.ifacebox.web.modules.advertiser.model;

import com.ifacebox.web.common.model.Pagination;

public class QualificationQuery extends Pagination {

    private String status;

    private String username;

    public QualificationQuery() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
