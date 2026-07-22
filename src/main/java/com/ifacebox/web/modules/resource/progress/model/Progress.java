package com.ifacebox.web.modules.resource.progress.model;

public class Progress {
    public static int STATUS_ING = 1;
    public static int STATUS_SUCCESS = 2;
    public static int STATUS_FAIL = 3;

    public Integer status;
    public String progress;
    public String jobId;
    public String msg;

    public Progress(String jobId,Integer status, String progress,String msg) {
        this.status = status;
        this.progress = progress;
        this.jobId = jobId;
        this.msg = msg;
    }

    public Progress() {
        super();
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getProgress() {
        return progress;
    }

    public void setProgress(String progress) {
        this.progress = progress;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }
}
