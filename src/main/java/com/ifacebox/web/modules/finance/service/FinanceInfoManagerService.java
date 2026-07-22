package com.ifacebox.web.modules.finance.service;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.modules.finance.dao.FinanceInfoDao;
import com.ifacebox.web.modules.finance.model.FinanceInfoManager;
import com.ifacebox.web.modules.finance.model.FinanceInfoQuery;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfo;
import org.springframework.data.relational.core.sql.In;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.io.FileInputStream;
import java.util.List;

@Service
public class FinanceInfoManagerService {

    @Resource
    private FinanceInfoDao financeInfoDao;
    @Resource
    private FinanceRechargeInfoService financeRechargeInfoService;


    public List<FinanceInfoManager> query(MasterUser masterUser,FinanceInfoQuery financeInfoQuery) {
        return fillUserType(financeInfoDao.query(masterUser,financeInfoQuery));
    }

    public Long total(MasterUser masterUser,FinanceInfoQuery financeInfoQuery) {
        return financeInfoDao.total(masterUser,financeInfoQuery);
    }

    public List<FinanceInfoManager> applyQuery(MasterUser masterUser,FinanceInfoQuery financeInfoQuery) {
        return financeInfoDao.applyQuery(masterUser,financeInfoQuery);
    }

    public FinanceInfoManager getApplyById(Integer id) {
        return financeInfoDao.getApplyById(id);
    }
    public Long applyTotal(MasterUser masterUser,FinanceInfoQuery financeInfoQuery) {
        return financeInfoDao.applyTotal(masterUser,financeInfoQuery);
    }

    @Transactional
    public boolean applyExamine(MasterUser masterUser,FinanceInfoManager examineInfo,FinanceInfoManager applyInfo){
        examineInfo.setExamineUser(masterUser.getUsername());
        //修改，申请状态
        if (this.updateExamine(examineInfo)){
            //同意申请，应向用户充值
            if(examineInfo.getExamineStatus()==1){
                FinanceRechargeInfo financeRechargeInfo = new FinanceRechargeInfo();
                financeRechargeInfo.setType("1");
                financeRechargeInfo.setUserId(applyInfo.getUserId());
                financeRechargeInfo.setTotalAmount(applyInfo.getApplyMoney());
                return financeRechargeInfoService.add(masterUser,financeRechargeInfo)>0;
            }else{
                return true;
            }
        }else{
            return false;
        }
    };

    public List<FinanceInfoManager> fillUserType(List<FinanceInfoManager> list){
        if(ObjectUtil.isEmpty(list)){
            return list;
        }
        for(FinanceInfoManager fi:list){
            fi.setUserTypeExplain(getTypeExplain(NumberUtil.parseInt(fi.getUserType())));
        }
        return list;
    }

    public String getTypeExplain(Integer type) {
        for (MasterUserTypeEnum menuType : MasterUserTypeEnum.values()) {
            if (menuType.getType().equals(type)) {
                return menuType.getName();
            }
        }
        return "";
    }
    //财务审核
    public boolean updateExamine(FinanceInfoManager examineInfo){
        return financeInfoDao.updateExamine(examineInfo)>0;
    };
    //销售审核
    public boolean salespersonExamine(String examineInfoUser, FinanceInfoManager examineInfo){
        return financeInfoDao.salespersonExamine(examineInfoUser,examineInfo)>0;
    };

    public Integer editFinance(FinanceInfoManager financeInfoManager) {
        //ID为空则直接插入
        if(StringUtils.isEmpty(financeInfoManager.getId())){
            return financeInfoDao.addFinance(financeInfoManager);
        }
        //存在则直接更换信息
        if(financeInfoDao.countById(Integer.toString(financeInfoManager.getId()))>0){
            return financeInfoDao.editFinance(financeInfoManager);
        }
        //不存在则直接插入
        return financeInfoDao.addFinance(financeInfoManager);
    }
    public Integer editBill(FinanceInfoManager financeInfoManager) {
        if(StringUtils.isEmpty(financeInfoManager.getId())){
            return financeInfoDao.addBill(financeInfoManager);
        }
        //存在则直接更换信息
        if(financeInfoDao.countById(Integer.toString(financeInfoManager.getId()))>0){
            return financeInfoDao.editBill(financeInfoManager);
        }
        //不存在则直接插入
        return financeInfoDao.addBill(financeInfoManager);
    }
    public Integer editPostal(FinanceInfoManager financeInfoManager) {
        if(StringUtils.isEmpty(financeInfoManager.getId())){
            return financeInfoDao.addPostal(financeInfoManager);
        }
        //存在则直接更换信息
        if(financeInfoDao.countById(Integer.toString(financeInfoManager.getId()))>0){
            return financeInfoDao.editPostal(financeInfoManager);
        }
        //不存在则直接插入
        return financeInfoDao.addPostal(financeInfoManager);
    }

    public  Integer delete(String id){
        return financeInfoDao.delete(id);
    }

    public Integer countByUserId(String userId){
        return financeInfoDao.countByUserId(userId);
    }

    public FinanceInfoManager queryByType(){
        return financeInfoDao.queryByType();
    }

    public FinanceInfoManager queryByUserId(String userId){
        return financeInfoDao.queryByUserId(userId);
    }


}
