package com.ifacebox.web.admin.master.model;

/**
 * 一级代理和渠道代理绑定
 */
public class MasterUserAgentBind {

    private Integer id;
    private Integer userId;
    private Integer bindUserId;

    public MasterUserAgentBind() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getBindUserId() {
        return bindUserId;
    }

    public void setBindUserId(Integer bindUserId) {
        this.bindUserId = bindUserId;
    }
}
