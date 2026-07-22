package com.ifacebox.web.modules.finance.service;

import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.modules.finance.dao.FinanceRechargeInfoDao;
import com.ifacebox.web.modules.finance.dao.FinanceWithdrawalApplicationMapper;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfo;
import com.ifacebox.web.modules.finance.model.FinanceWithdrawalApplication;
import com.ifacebox.web.modules.finance.model.FinanceWithdrawalApplicationQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class FinanceWithdrawalApplicationService {

    @Resource
    private FinanceWithdrawalApplicationMapper financeWithdrawalApplicationMapper;

    @Resource
    private FinanceRechargeInfoDao financeRechargeInfoDao;

    @Resource
    private MasterUserService masterUserService;


    public boolean insert(FinanceWithdrawalApplication financeWithdrawalApplication){
        return financeWithdrawalApplicationMapper.insert(financeWithdrawalApplication)>0;
    }

    public List<FinanceWithdrawalApplication> query(MasterUser masterUser,
                                    FinanceWithdrawalApplicationQuery financeWithdrawalApplicationQuery){
        return financeWithdrawalApplicationMapper.query(masterUser,financeWithdrawalApplicationQuery);
    }

    public Long total(MasterUser masterUser, FinanceWithdrawalApplicationQuery financeWithdrawalApplicationQuery){
        return financeWithdrawalApplicationMapper.total(masterUser,financeWithdrawalApplicationQuery);
    }


    /**
     *
     * @param userId
     * @param financeRechargeInfo
     * @return
     */
    public boolean save(String userId,String username,FinanceRechargeInfo financeRechargeInfo){
        //提现的金额放到到冻结金额
        financeRechargeInfoDao.updateFrozenAmountByUserId(userId,StrUtil.toString(financeRechargeInfo.getTotalAmount()));
        //提现记录入库
        return insert(createParams(userId,username,financeRechargeInfo));
    }

    public boolean cancelWithdrawalBonusAmount(String userId,String id,String totalAmount){

        financeRechargeInfoDao.cancelFrozenAmountByUserId(userId,totalAmount);
        //把提现记录改为撤销状态
        return financeWithdrawalApplicationMapper.cancelWithdrawalBonusAmount(id)>0;
    }

    public FinanceWithdrawalApplication createParams(String userId,String username,FinanceRechargeInfo financeRechargeInfo){
        FinanceWithdrawalApplication financeWithdrawalApplication=new FinanceWithdrawalApplication();
        financeWithdrawalApplication.setUserId(userId);
        financeWithdrawalApplication.setBonusAmount(StrUtil.toString(financeRechargeInfo.getTotalAmount()));
        financeWithdrawalApplication.setBankName(financeRechargeInfo.getBankName());
        financeWithdrawalApplication.setBankNo(financeRechargeInfo.getBankNo());
        financeWithdrawalApplication.setFinanceCompany(financeRechargeInfo.getFinanceCompany());
        financeWithdrawalApplication.setStatus("1");
        financeWithdrawalApplication.setSellUsername(getSellUserName(username));
        return financeWithdrawalApplication;
    }
    public Boolean saveSellVerify(FinanceWithdrawalApplication financeWithdrawalApplication){
        return financeWithdrawalApplicationMapper.saveSellVerify(financeWithdrawalApplication)>0;
    }
    @Transactional
    public Boolean savePayVerify(FinanceWithdrawalApplication financeWithdrawalApplication){
        //如果状态为已支付状态，则直接扣除冻结金额
        if("1".equals(financeWithdrawalApplication.getPayStatus())){
            financeRechargeInfoDao.confirmPay(financeWithdrawalApplication.getUserId(),financeWithdrawalApplication.getBonusAmount());
        }
        //更改支付状态
        return financeWithdrawalApplicationMapper.savePayVerify(financeWithdrawalApplication)>0;
    }
    public FinanceWithdrawalApplication queryById(String id){
        return financeWithdrawalApplicationMapper.queryById(id);
    }
    //查询渠道代理
    public String getSellUserName(String username){
        String sellUserName="";
        boolean flag  =true;
        do {
            MasterUser rootUser = masterUserService.queryCreateUserByName(username);
            //渠道代理结束
            if(rootUser!=null&&(rootUser.getType() == MasterUserTypeEnum.TYPE_SALES_DIRECTOR.getType()
                    ||rootUser.getType() == MasterUserTypeEnum.TYPE_SALES_VP.getType()
                    ||rootUser.getType() == MasterUserTypeEnum.TYPE_SALES.getType())){
                if(rootUser.getType().equals( MasterUserTypeEnum.TYPE_SALES_VP.getType())){
                    flag = false;
                }
                if(rootUser.getType().equals( MasterUserTypeEnum.TYPE_SALES.getType())){
                    flag = false;
                }
                if(rootUser.getType().equals( MasterUserTypeEnum.TYPE_SALES_DIRECTOR.getType())){
                    flag = false;
                }
                username=rootUser.getUsername();
                sellUserName=rootUser.getUsername();
            }else{
                flag = false;
            }
        }while(flag);
        return sellUserName;
    }

}
