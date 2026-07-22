package com.ifacebox.web.modules.cms.model;

public class CmsBannerInfo {

    private Integer id;
    /**
     * banner图片标题
     */
    private String name;
    /**
     * 图片路径
     */
    private String fileUrl;

    /**
     * 排序；顺序大的在前
     */
    private Integer orderId;

    /**
     * 模块内容
     * 1-banner;
     * 2-全时全景覆盖
     * 3-营销目标
     * 4-推广效果
     */
    private String moduleType;
    /**
     * 状态 1-启用；0停用
     */
    private String status;

    /**
     * 描述
     */
    private String description;

    /**
     * 图标图片
     */
    private String iconUrl;

    public CmsBannerInfo() {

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

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }
}
