package com.ifacebox.web.modules.resource.adtype.model;

import java.util.List;

public class AdsTypeInfoTree extends AdsTypeInfo {
    private List<AdsTypeInfoTree> children;

    public List<AdsTypeInfoTree> getChildren() {
        return children;
    }

    public void setChildren(List<AdsTypeInfoTree> children) {
        this.children = children;
    }
}
