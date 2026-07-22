package com.ifacebox.web.modules.resource.industry.model;

import java.util.List;

public class IndustryInfoTree extends IndustryInfo{
    private List<IndustryInfoTree> children;

    public List<IndustryInfoTree> getChildren() {
        return children;
    }

    public void setChildren(List<IndustryInfoTree> children) {
        this.children = children;
    }
}
