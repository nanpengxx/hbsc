package com.ifacebox.web.modules.finance.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.modules.finance.dao.FinanceApplyBillDao;
import com.ifacebox.web.modules.finance.dao.FinanceBillOrderDao;
import com.ifacebox.web.modules.finance.dao.FinanceRechargeDetailInfoDao;
import com.ifacebox.web.modules.finance.model.*;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class FinanceApplyBillService {

    @Resource
    private FinanceApplyBillDao financeApplyBillDao;

    @Resource
    private FinanceBillOrderDao financeBillOrderDao;

    @Resource
    private FinanceRechargeDetailInfoDao financeRechargeDetailInfoDao;

    @Resource
    private MasterUserService masterUserService;

    public List<FinanceApplyBill> queryAll(MasterUser masterUser,FinanceApplyBillQuery financeApplyBillQuery){
        String ids=masterUserService.queryAllUserId(masterUser);
        String bindIds=masterUserService.queryBindUserId(masterUser);
        return financeApplyBillDao.queryAll(masterUser,financeApplyBillQuery,ids+bindIds);
    }

    public Long countAll(MasterUser masterUser,FinanceApplyBillQuery financeApplyBillQuery){
        String ids=masterUserService.queryAllUserId(masterUser);
        String bindIds=masterUserService.queryBindUserId(masterUser);
        return financeApplyBillDao.countAll(masterUser,financeApplyBillQuery,ids+bindIds);
    }

    public Integer save(FinanceApplyBill financeApplyBill){
        return financeApplyBillDao.save(financeApplyBill);
    }

    @Transactional(rollbackFor=RuntimeException.class)
    public boolean save(FinanceApplyBill financeApplyBill,FinanceInfoManager financeInfoManager){

        financeApplyBill.setBillBankNo(StrUtil.nullToDefault(financeInfoManager.getBillBankNo(),""));
        financeApplyBill.setBillBankName(StrUtil.nullToDefault(financeInfoManager.getBillBankName(),""));
        financeApplyBill.setBillType(StrUtil.nullToDefault(financeInfoManager.getBillType(),""));
        financeApplyBill.setBillNo(StrUtil.nullToDefault(financeInfoManager.getBillNo(),""));
        financeApplyBill.setBillRate(StrUtil.nullToDefault(financeInfoManager.getBillRate(),""));
        financeApplyBill.setCompany(StrUtil.nullToDefault(financeInfoManager.getCompany(),""));
        financeApplyBill.setCompanyAddr(StrUtil.nullToDefault(financeInfoManager.getCompanyAddr(),""));
        financeApplyBill.setContact(StrUtil.nullToDefault(financeInfoManager.getContact(),""));
        financeApplyBill.setTelephone(StrUtil.nullToDefault(financeInfoManager.getTelephone(),""));
        financeApplyBill.setCompanyTelephone(StrUtil.nullToDefault(financeInfoManager.getCompanyTelephone(),""));
        financeApplyBill.setPostalCode(StrUtil.nullToDefault(financeInfoManager.getPostalCode(),""));
        financeApplyBill.setPostalAddr(StrUtil.nullToDefault(financeInfoManager.getPostalAddr(),""));
        //插入数据库
        save(financeApplyBill);
        for(String orderId:financeApplyBill.getOrderIds()){
             financeBillOrderDao.insertBillOrder(financeApplyBill.getId(),orderId);
             financeRechargeDetailInfoDao.updateBillTypeByOrderId(orderId);
        }
         return true;
    }

    public List<FinanceAppBillExcel> queryAllExcel(MasterUser masterUser, FinanceApplyBillQuery financeApplyBillQuery){
        return fillDetailInfo(financeApplyBillDao.queryAllExcel(masterUser,financeApplyBillQuery));
    }

    public List<FinanceAppBillExcel> fillDetailInfo(List<FinanceAppBillExcel> list){
        if(ObjectUtil.isNotEmpty(list)){
            for(FinanceAppBillExcel financeAppBillExcel:list){
                financeAppBillExcel.setDetailInfoExcelList(queryFinanceDetailExcel(financeAppBillExcel.getId()));
            }
        }
        return list;

    }
    public List<FinanceRechargeDetailInfoExcel> queryFinanceDetailExcel(String billId){
        return financeApplyBillDao.queryFinanceDetailExcel(billId);
    }

    public List<FinanceRechargeDetailInfoExcel> queryFinanceDetail(FinanceApplyBillQuery financeApplyBillQuery){
        return financeApplyBillDao.queryFinanceDetail(financeApplyBillQuery);
    }

    public Long countFinanceDetail(FinanceApplyBillQuery financeApplyBillQuery){
        return financeApplyBillDao.countFinanceDetail(financeApplyBillQuery);
    }
}
