package com.ifacebox.web.yitou.finance.service;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.common.model.Pagination;
import com.ifacebox.web.modules.finance.model.FinanceInfoManager;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfo;
import org.springframework.stereotype.Service;
import com.ifacebox.web.yitou.finance.dao.FinanceDao;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

import javax.annotation.Resource;

@Service
public class FinanceService {
    @Resource
    public FinanceDao financeDao;

    public boolean saveApply(FinanceInfoManager applyInfo){
        return financeDao.saveApply(applyInfo)>0;
    }

    public boolean saveYiTouApply(FinanceInfoManager applyInfo) {
        return financeDao.saveYiTouApply(applyInfo)>0;
    }

    public List<FinanceRechargeInfo> incomeList(MasterUser user, Pagination pagination){
        return financeDao.incomeList(user,pagination);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean toBalance(Integer id,String money){
        //插入记录表
        if(financeDao.insertLog(id,money)>0){
            financeDao.updateBalance(id,money);
        }
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean updateApply(FinanceInfoManager applyInfo){
        try{
            return financeDao.updateApply(applyInfo)>0;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    public FinanceInfoManager queryApplyById(Integer id) {
        return financeDao.queryApplyById(id);
    }

    public boolean deleteApply(Integer id) {
        return financeDao.deleteApply(id)>0;
    }

}
