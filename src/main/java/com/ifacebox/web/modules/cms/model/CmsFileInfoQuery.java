package com.ifacebox.web.modules.cms.model;

import com.ifacebox.web.common.model.Pagination;

public class CmsFileInfoQuery extends Pagination {

    private String name;

    private String moduleType;

    private String status;

    public CmsFileInfoQuery() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getModuleType() {
        return moduleType;
    }

    public void setModuleType(String moduleType) {
        this.moduleType = moduleType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
