package com.ifacebox.web.modules.transaction.approval.model;

import com.ifacebox.web.common.model.Pagination;

import java.util.List;

public class ApprovalInfo extends Pagination {
    public static final Integer REVLKE_STATUS = -1;
    public static final Integer WAIT_STATUS = 0;
    public static final Integer ADOPT_STATUS = 1;
    public static final Integer REJECT_STATUS = 2;

    String approvalId;
    String approvalTitle;
    String approvalType;
    String approvalContent;
    String orderId;
    String orderName;
    String createUser;
    String createTime;
    String annexPath;
    List<String> ccPersonnel; //抄送人集合
    String ccPersonnelStr; //抄送人字符串
    List<String> exPersonnel; //审核人集合

    String exPersonnelStr;//审核人字符串
    String afootUser; //进行中的审核人

    String adoptUser; //通过的审核人
    String adoptMsg; //通过意见
    String adoptTime;//通过时间

    String rejectUser;//驳回的审核人
    String rejectMsg; //驳回意见
    String rejectTime;//驳回时间

    Integer approvalStatus;
    String examineMsg;

    String involvedUser;

    public String getInvolvedUser() {
        return involvedUser;
    }

    public void setInvolvedUser(String involvedUser) {
        this.involvedUser = involvedUser;
    }

    public String getExamineMsg() {
        return examineMsg;
    }

    public void setExamineMsg(String examineMsg) {
        this.examineMsg = examineMsg;
    }

    public String getAnnexPath() {
        return annexPath;
    }

    public void setAnnexPath(String annexPath) {
        this.annexPath = annexPath;
    }

    public Integer getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(Integer approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getCcPersonnelStr() {
        return ccPersonnelStr;
    }

    public void setCcPersonnelStr(String ccPersonnelStr) {
        this.ccPersonnelStr = ccPersonnelStr;
    }

    public String getExPersonnelStr() {
        return exPersonnelStr;
    }

    public void setExPersonnelStr(String exPersonnelStr) {
        this.exPersonnelStr = exPersonnelStr;
    }

    public String getAfootUser() {
        return afootUser;
    }

    public void setAfootUser(String afootUser) {
        this.afootUser = afootUser;
    }

    public String getAdoptUser() {
        return adoptUser;
    }

    public void setAdoptUser(String adoptUser) {
        this.adoptUser = adoptUser;
    }

    public String getAdoptMsg() {
        return adoptMsg;
    }

    public void setAdoptMsg(String adoptMsg) {
        this.adoptMsg = adoptMsg;
    }

    public String getAdoptTime() {
        return adoptTime;
    }

    public void setAdoptTime(String adoptTime) {
        this.adoptTime = adoptTime;
    }

    public String getRejectUser() {
        return rejectUser;
    }

    public void setRejectUser(String rejectUser) {
        this.rejectUser = rejectUser;
    }

    public String getRejectMsg() {
        return rejectMsg;
    }

    public void setRejectMsg(String rejectMsg) {
        this.rejectMsg = rejectMsg;
    }

    public String getRejectTime() {
        return rejectTime;
    }

    public void setRejectTime(String rejectTime) {
        this.rejectTime = rejectTime;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getApprovalId() {
        return approvalId;
    }

    public void setApprovalId(String approvalId) {
        this.approvalId = approvalId;
    }

    public String getApprovalTitle() {
        return approvalTitle;
    }

    public void setApprovalTitle(String approvalTitle) {
        this.approvalTitle = approvalTitle;
    }

    public String getApprovalType() {
        return approvalType;
    }

    public void setApprovalType(String approvalType) {
        this.approvalType = approvalType;
    }

    public List<String> getCcPersonnel() {
        return ccPersonnel;
    }

    public void setCcPersonnel(List<String> ccPersonnel) {
        this.ccPersonnel = ccPersonnel;
    }

    public List<String> getExPersonnel() {
        return exPersonnel;
    }

    public void setExPersonnel(List<String> exPersonnel) {
        this.exPersonnel = exPersonnel;
    }

    public String getApprovalContent() {
        return approvalContent;
    }

    public void setApprovalContent(String approvalContent) {
        this.approvalContent = approvalContent;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderName() {
        return orderName;
    }

    public void setOrderName(String orderName) {
        this.orderName = orderName;
    }
}
