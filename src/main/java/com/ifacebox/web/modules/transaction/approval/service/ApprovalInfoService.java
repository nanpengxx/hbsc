package com.ifacebox.web.modules.transaction.approval.service;

import cn.hutool.core.date.DateUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.transaction.approval.dao.ApprovalInfoDao;
import com.ifacebox.web.modules.transaction.approval.model.ApprovalInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class ApprovalInfoService {
    @Resource
    public ApprovalInfoDao approvalInfoDao;

    public boolean save(ApprovalInfo approvalInfo, MasterUser masterUser) {
        //格式化抄送人用户名称:@+name+#
        List<String> ccList = new ArrayList<>();
        for(String cc:approvalInfo.getCcPersonnel()){
            ccList.add("@"+cc+"#");
        }
        approvalInfo.setCcPersonnelStr(String.join(",", ccList));
        //格式化审核人用户名称:@+name+#
        List<String> exList = new ArrayList<>();
        for(String cc:approvalInfo.getExPersonnel()){
            exList.add("@"+cc+"#");
        }
        //设置提交审核人
        approvalInfo.setCreateUser(masterUser.getUsername());
        //设置下一个进行审核的人,即第一个用户,同时带审核人-1;
        approvalInfo.setAfootUser(exList.get(0));
        exList.remove(0);
        approvalInfo.setExPersonnelStr(String.join(",", exList));
        return !ObjectUtils.isEmpty(approvalInfoDao.save(approvalInfo));
    }

    public Long total(ApprovalInfo approvalInfo) {
        return approvalInfoDao.total(approvalInfo);
    }

    public List<ApprovalInfo> query(ApprovalInfo approvalInfo) {
        return approvalInfoDao.query(approvalInfo);
    }

    public ApprovalInfo queryById(String approvalId) {
        return approvalInfoDao.queryById(approvalId);
    }

    public boolean revoke(String approvalId) {
        return this.updateStatus(approvalId,ApprovalInfo.REVLKE_STATUS);
    }

    public boolean updateStatus(String approvalId,Integer approvalStatus) {
        return !ObjectUtils.isEmpty(approvalInfoDao.updateStatus(approvalId,approvalStatus));
    }

    @Transactional
    public boolean Examine(ApprovalInfo approvalInfo, ApprovalInfo dbInfo) {
        //如果是通过
        if(approvalInfo.getApprovalStatus().equals(ApprovalInfo.ADOPT_STATUS)){
            String baseAdoptUser = dbInfo.getAdoptUser();
            //还没有审核人
            if(ObjectUtils.isEmpty(baseAdoptUser)){
                approvalInfo.setAdoptUser(dbInfo.getAfootUser());
                approvalInfo.setAdoptMsg(approvalInfo.getExamineMsg());
                approvalInfo.setAdoptTime(DateUtil.format(DateUtil.date(),"yyyy-MM-dd HH:mm:ss"));
            }else{
                approvalInfo.setAdoptUser(dbInfo.getAdoptUser()+","+dbInfo.getAfootUser());
                approvalInfo.setAdoptMsg(dbInfo.getAdoptMsg()+","+approvalInfo.getExamineMsg());
                approvalInfo.setAdoptTime(dbInfo.getAdoptTime()+","+DateUtil.format(DateUtil.date(),"yyyy-MM-dd HH:mm:ss"));
            }
            String baseExUser = dbInfo.getExPersonnelStr();
            //如果没有后续审核人了
            if(ObjectUtils.isEmpty(baseExUser)){
                approvalInfo.setAfootUser("");
                this.updateStatus(approvalInfo.getApprovalId(),ApprovalInfo.ADOPT_STATUS);
            }else{
                List<String> exUserList = new ArrayList<>(Arrays.asList(dbInfo.getExPersonnelStr().split(",")));
                approvalInfo.setAfootUser(exUserList.get(0));
                exUserList.remove(0);
                approvalInfo.setExPersonnelStr(String.join(",", exUserList));
            }
            return !ObjectUtils.isEmpty(approvalInfoDao.updateAdopt(approvalInfo));
        //如果是拒绝
        }else if(approvalInfo.getApprovalStatus().equals(ApprovalInfo.REJECT_STATUS)){
            this.updateStatus(approvalInfo.getApprovalId(),ApprovalInfo.REJECT_STATUS);
            approvalInfo.setRejectUser(dbInfo.getAfootUser());
            approvalInfo.setRejectMsg(approvalInfo.getExamineMsg());
            approvalInfo.setRejectTime(DateUtil.format(DateUtil.date(),"yyyy-MM-dd HH:mm:ss"));
            approvalInfo.setAfootUser("");
            return !ObjectUtils.isEmpty(approvalInfoDao.updateReject(approvalInfo));
        }
        return true;
    }
}
