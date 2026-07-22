package com.ifacebox.web.modules.cms_v2.model;

import com.ifacebox.web.modules.cms.model.CmsContentInfo;
import com.ifacebox.web.modules.cms.model.CmsModuleInfo;

import java.util.List;

/**
 * 内容管理（V2版本）
 */
public class CmsModuleV2Info {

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

    /**i9
     * 图标地址，默认图片地址
     */
    private String url;

    /**
     * 激活图标样式
     */
    private String activeUrl;

    /**
     * 状态
     */
    private String status;
    private List<CmsModuleV2Info> children;

    private CmsContentInfo cmsContentInfo;

    //描述
    private String subTitle;

    //连接地址
    private String linkUrl;

    private List<CmsModelInfo> modelInfoList;

    private String type;

    public CmsModuleV2Info() {
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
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

    public List<CmsModuleV2Info> getChildren() {
        return children;
    }

    public void setChildren(List<CmsModuleV2Info> children) {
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

    public CmsContentInfo getCmsContentInfo() {
        return cmsContentInfo;
    }

    public void setCmsContentInfo(CmsContentInfo cmsContentInfo) {
        this.cmsContentInfo = cmsContentInfo;
    }

    public String getActiveUrl() {
        return activeUrl;
    }

    public void setActiveUrl(String activeUrl) {
        this.activeUrl = activeUrl;
    }

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public List<CmsModelInfo> getModelInfoList() {
        return modelInfoList;
    }

    public void setModelInfoList(List<CmsModelInfo> modelInfoList) {
        this.modelInfoList = modelInfoList;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
