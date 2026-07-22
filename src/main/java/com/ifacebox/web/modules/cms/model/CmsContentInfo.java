package com.ifacebox.web.modules.cms.model;

/**
 * 首页展示内容
 */
public class CmsContentInfo {

    private Integer id;

    private Integer moduleId;

    private String content;

    public CmsContentInfo() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getModuleId() {
        return moduleId;
    }

    public void setModuleId(Integer moduleId) {
        this.moduleId = moduleId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
