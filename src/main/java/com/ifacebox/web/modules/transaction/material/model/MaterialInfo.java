package com.ifacebox.web.modules.transaction.material.model;

import com.ifacebox.web.modules.resource.poi.model.Resource;

public class MaterialInfo extends Resource {
    public static final String IMAGE_TYPE = "1";
    public static final String VIDEO_TYPE = "2";
    public static final String[] IMAGE_EXT = {".jpg",".JPG",".png",".PNG",".jpeg"};
    public static final String[] VIDEO_EXT = {".mp4",".MP4",".mov",".MOV",".flv"};

    public Integer id;
    public String materialName;
    public String materialMd5;
    public String materialUrl;
    public Integer width;
    public Integer height;
    public String materialType;
    public String materialSize;
    public String describes;
    public Integer createUser;
    public String createUserName;
    public Integer examineStatus;
    public String examineMsg;
    public String examineUser;

    public Integer getCreateUser() {
        return createUser;
    }

    public String getCreateUserName() {
        return createUserName;
    }

    public void setCreateUserName(String createUserName) {
        this.createUserName = createUserName;
    }

    public Integer getExamineStatus() {
        return examineStatus;
    }

    public void setExamineStatus(Integer examineStatus) {
        this.examineStatus = examineStatus;
    }

    public String getExamineMsg() {
        return examineMsg;
    }

    public void setExamineMsg(String examineMsg) {
        this.examineMsg = examineMsg;
    }

    public String getExamineUser() {
        return examineUser;
    }

    public void setExamineUser(String examineUser) {
        this.examineUser = examineUser;
    }

    public void setCreateUser(Integer createUser) {
        this.createUser = createUser;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public String getMaterialMd5() {
        return materialMd5;
    }

    public void setMaterialMd5(String materialMd5) {
        this.materialMd5 = materialMd5;
    }

    public String getMaterialUrl() {
        return materialUrl;
    }

    public void setMaterialUrl(String materialUrl) {
        this.materialUrl = materialUrl;
    }

    public Integer getWidth() {
        return width;
    }

    public void setWidth(Integer width) {
        this.width = width;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public String getMaterialType() {
        return materialType;
    }

    public void setMaterialType(String materialType) {
        this.materialType = materialType;
    }

    public String getMaterialSize() {
        return materialSize;
    }

    public void setMaterialSize(String materialSize) {
        this.materialSize = materialSize;
    }

    public String getDescribes() {
        return describes;
    }

    public void setDescribes(String describes) {
        this.describes = describes;
    }
}
