package com.ifacebox.web.modules.cms.model;

import java.util.List;

/**
 * 新闻内容编辑模块
 */
public class CmsModuleInfo {

    private Integer id;
    /**
     * 名称
     */
    private String name;
    /**
     * 父id
     */
    private Integer parentId;
    /**
     * 模块id 1-广告资源；
     */
    private Integer moduleId;

    /**
     * 排序id
     */
    private Integer orderId;

    /**
     * 状态
     */
    private String status;
    private List<CmsModuleInfo> children;

    public CmsModuleInfo() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public Integer getModuleId() {
        return moduleId;
    }

    public void setModuleId(Integer moduleId) {
        this.moduleId = moduleId;
    }

    public List<CmsModuleInfo> getChildren() {
        return children;
    }

    public void setChildren(List<CmsModuleInfo> children) {
        this.children = children;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
