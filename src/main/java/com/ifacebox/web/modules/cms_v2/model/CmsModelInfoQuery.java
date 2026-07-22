package com.ifacebox.web.modules.cms_v2.model;

import com.ifacebox.web.common.model.Pagination;

public class CmsModelInfoQuery extends Pagination {
   private String  modelName;

   private String type;


    public CmsModelInfoQuery() {
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
