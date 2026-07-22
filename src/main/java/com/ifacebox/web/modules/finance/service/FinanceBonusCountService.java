package com.ifacebox.web.modules.finance.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.modules.finance.dao.FinanceBonusCountDao;
import com.ifacebox.web.modules.finance.model.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class FinanceBonusCountService {

    @Resource
    private FinanceBonusCountDao financeBonusCountDao;

    @Resource
    private MasterUserService masterUserService;

    public List<FinanceBonusCountInfo> queryAllBonus(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo){
        String ids=masterUserService.queryAllUserId(masterUser);
        String bindIds=masterUserService.queryBindUserId(masterUser);
        return fillFinanceInfo(financeBonusCountDao.queryAllBonus(masterUser,financeConsumeQueryInfo,ids+bindIds));
    }
    public Long countAllBonus(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo){
        String ids=masterUserService.queryAllUserId(masterUser);
        String bindIds=masterUserService.queryBindUserId(masterUser);
        return financeBonusCountDao.countAllBonus(masterUser,financeConsumeQueryInfo,ids+bindIds);
    }

    public List<FinanceBonusCountExcelInfo> queryAllBonusExcel(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo){
        String ids=masterUserService.queryAllUserId(masterUser);
        String bindIds=masterUserService.queryBindUserId(masterUser);
        return fillBonus(fillCountExcelInfoMasterUserType(financeBonusCountDao.queryAllBonusExcel(masterUser,financeConsumeQueryInfo,ids+bindIds)));
    }

    public List<FinanceBonusCountExcelInfo> fillBonus(List<FinanceBonusCountExcelInfo> list){
        if(ObjectUtil.isEmpty(list)){
            return list;
        }
        for(FinanceBonusCountExcelInfo ff:list){
            ff.setList(financeBonusCountDao.queryByOrderId(ff.getOrderId()));
        }
        return list;
    }

    /**
     * 填充财务信息
     * @return
     */
    public List<FinanceBonusCountInfo> fillFinanceInfo(List<FinanceBonusCountInfo> list){
        if(ObjectUtil.isEmpty(list)){
            return list;
        }
        for(FinanceBonusCountInfo financeBonusCountInfo:list){
            if(StrUtil.isNotEmpty(financeBonusCountInfo.getChannelAgentUser())){
                FinanceInfoManager financeInfoManagers
                        = financeBonusCountDao.queryByUserName(financeBonusCountInfo.getChannelAgentUser());
                if(ObjectUtil.isNotEmpty(financeInfoManagers)){
                    financeBonusCountInfo.setBankNo(StrUtil.emptyToDefault(financeInfoManagers.getBankNo(),""));
                    financeBonusCountInfo.setBankName(StrUtil.emptyToDefault(financeInfoManagers.getBankName(),""));
                    financeBonusCountInfo.setFinanceCompany(StrUtil.emptyToDefault(financeInfoManagers.getFinanceCompany(),""));
                }
            }
        }
        return  fillMasterUserType(list);
    }

    private List<FinanceBonusCountInfo> fillMasterUserType(List<FinanceBonusCountInfo> list) {
        if(ObjectUtil.isEmpty(list)){
            return list;
        }
        for (FinanceBonusCountInfo financeBonusCountInfo : list) {
            financeBonusCountInfo.setTypeExplain(masterUserService.getTypeExplain(Integer.parseInt(financeBonusCountInfo.getUserType())));
        }
        return list;
    }

    private List<FinanceBonusCountExcelInfo> fillCountExcelInfoMasterUserType(List<FinanceBonusCountExcelInfo> list) {
        if(ObjectUtil.isEmpty(list)){
            return list;
        }
        for (FinanceBonusCountExcelInfo financeBonusCountExcelInfo : list) {
            financeBonusCountExcelInfo.setUserType(masterUserService.getTypeExplain(Integer.parseInt(financeBonusCountExcelInfo.getUserType())));
        }
        return list;
    }
}
