package com.ifacebox.web.modules.finance.service;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.modules.finance.dao.FinanceRechargeDetailInfoDao;
import com.ifacebox.web.modules.finance.model.*;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;

@Service
public class FinanceRechargeDetailInfoService {
    @Resource
    private FinanceRechargeDetailInfoDao financeRechargeDetailInfoDao;

    public List<FinanceRechargeDetailInfo> query(MasterUser masterUser,FinanceRechargeInfoQuery financeRechargeInfoQuery){
        return formatterUserType(financeRechargeDetailInfoDao.query(masterUser,financeRechargeInfoQuery));
    }
    public Long total(MasterUser masterUser,FinanceRechargeInfoQuery financeRechargeInfoQuery){
        return financeRechargeDetailInfoDao.total(masterUser,financeRechargeInfoQuery);
    }
    public List<FinanceRechargeDetailInfo> queryRechargeBill(MasterUser masterUser,FinanceRechargeInfoQuery financeRechargeInfoQuery){
        return formatterUserType(financeRechargeDetailInfoDao.queryRechargeBill(masterUser,financeRechargeInfoQuery));
    }
    public Long totalRechargeBill(MasterUser masterUser,FinanceRechargeInfoQuery financeRechargeInfoQuery){
        return financeRechargeDetailInfoDao.totalRechargeBill(masterUser,financeRechargeInfoQuery);
    }


    public  List<FinanceRechargeDetailInfo> formatterUserType(List<FinanceRechargeDetailInfo> list){
        if(ObjectUtil.isEmpty(list)){
            return list;
        }
        for(FinanceRechargeDetailInfo financeRechargeInfo:list){
            if(StrUtil.isNotEmpty(financeRechargeInfo.getUserType())){
                financeRechargeInfo.setUserTypeExplain(getTypeExplain(financeRechargeInfo.getUserType()));
            }
            if(NumberUtil.isNumber(financeRechargeInfo.getRechargeAmount())){
                financeRechargeInfo.setRechargeAmountD(financeRechargeInfo.getRechargeAmount());
            }
        }
        return list;
    }

    private String getTypeExplain(String type) {
        for (MasterUserTypeEnum menuType : MasterUserTypeEnum.values()) {
            if (StrUtil.toString(menuType.getType()).equals(type)) {
                return menuType.getName();
            }
        }
        return "";
    }
    public List<FinanceRechargeDetailInfo> queryByOrderIds(String orderIds){
        return financeRechargeDetailInfoDao.queryByOrderIds(orderIds);
    }

    public boolean updateOrderCompanyByOrderId(List<OrderInfo> orderInfos, String orderCompany){
        return financeRechargeDetailInfoDao.updateOrderCompanyByOrderId(orderInfos,orderCompany)>0;
    }

    public FinanceRechargeDetailInfo queryCompanyIdByOrderId(String orderId){
        return financeRechargeDetailInfoDao.queryCompanyIdByOrderId(orderId);
    }

    public Integer updateCompanyByOrderId(String companyId,String orderId){
        return financeRechargeDetailInfoDao.updateCompanyByOrderId(companyId,orderId);
    }

}
