package com.ifacebox.web.media.model;
import java.util.List;

public class MediaResponse {
    public Integer code;
    public String message;
    public String requestId;
    public String adslotId;
    public List<MaterialList> materialList;


    public MediaResponse(Integer code, String message,MediaRequest request) {
        this.setCode(code);
        this.setMessage(message);
        this.requestId = request.getRequestId();
        this.adslotId = request.getAdslotId();
    }

    public MediaResponse(Integer code, String message) {
        this.setCode(code);
        this.setMessage(message);
    }

    public MediaResponse(MediaStatus statusResponse) {
        this(statusResponse.getStatusCode(), statusResponse.getStatusMessage());
    }

    public MediaResponse(MediaStatus statusResponse,MediaRequest request) {
        this(statusResponse.getStatusCode(), statusResponse.getStatusMessage(),request);
    }
    public MediaResponse(MediaStatus statusResponse,MediaRequest request,List<MaterialList> materialList) {
        this(statusResponse.getStatusCode(), statusResponse.getStatusMessage(),request);
        this.requestId = request.getRequestId();
        this.adslotId = request.getAdslotId();
        this.materialList = materialList;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getAdslotId() {
        return adslotId;
    }

    public void setAdslotId(String adslotId) {
        this.adslotId = adslotId;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<MaterialList> getMaterialList() {
        return materialList;
    }

    public void setMaterialList(List<MaterialList> materialList) {
        this.materialList = materialList;
    }
}
