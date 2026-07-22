package com.ifacebox.web.modules.resource.industry.model.count;

import java.util.List;

public class PoiIndustryInfoTree extends PoiIndustryInfo {
    private List<PoiIndustryInfoTree> children;

    public List<PoiIndustryInfoTree> getChildren() {
        return children;
    }

    public void setChildren(List<PoiIndustryInfoTree> children) {
        this.children = children;
    }
}
