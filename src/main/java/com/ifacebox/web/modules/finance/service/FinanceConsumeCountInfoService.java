package com.ifacebox.web.modules.finance.service;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserGroup;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.modules.finance.dao.FinanceConsumeCountInfoDao;
import com.ifacebox.web.modules.finance.model.FinanceConsumeCountInfo;
import com.ifacebox.web.modules.finance.model.FinanceConsumeQueryInfo;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfoQuery;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class FinanceConsumeCountInfoService {

    @Resource
    private FinanceConsumeCountInfoDao financeConsumeCountInfoDao;

    @Resource
    private MasterUserService masterUserService;

    public List<FinanceConsumeCountInfo> queryAllConsume(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo){
        String ids=masterUserService.queryAllUserId(masterUser);
        String bindIds=masterUserService.queryBindUserId(masterUser);
        return fillMasterUserType(financeConsumeCountInfoDao.queryAllConsume(masterUser,financeConsumeQueryInfo,ids+bindIds));
    }

    public Long countAllConsume(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo){
        String ids=masterUserService.queryAllUserId(masterUser);
        String bindIds=masterUserService.queryBindUserId(masterUser);
        return financeConsumeCountInfoDao.countAllConsume(masterUser,financeConsumeQueryInfo,ids+bindIds);
    }

    public List<FinanceConsumeCountInfo> queryAllConsumeCount(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo){
        String ids=masterUserService.queryAllUserId(masterUser);
        String bindIds=masterUserService.queryBindUserId(masterUser);
       if(StrUtil.isNotEmpty(financeConsumeQueryInfo.getUserName())){
           financeConsumeQueryInfo.setOffset(null);
           financeConsumeQueryInfo.setLimit(null);
       }
        return fillMasterUserType(financeConsumeCountInfoDao.queryAllConsumeCount(masterUser,financeConsumeQueryInfo,ids+bindIds));
    }

    public Long countAllConsumeCount(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo){
        String ids=masterUserService.queryAllUserId(masterUser);
        String bindIds=masterUserService.queryBindUserId(masterUser);
        return financeConsumeCountInfoDao.countAllConsumeCount(masterUser,financeConsumeQueryInfo,ids+bindIds);
    }

    private List<FinanceConsumeCountInfo> fillMasterUserType(List<FinanceConsumeCountInfo> list) {
        if(ObjectUtil.isEmpty(list)){
         return list;
        }
        for (FinanceConsumeCountInfo financeConsumeCountInfo : list) {
            financeConsumeCountInfo.setTypeExplain(masterUserService.getTypeExplain(Integer.parseInt(financeConsumeCountInfo.getUserType())));
        }
        return list;
    }
}
