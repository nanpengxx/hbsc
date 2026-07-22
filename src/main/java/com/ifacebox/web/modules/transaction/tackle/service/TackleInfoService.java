package com.ifacebox.web.modules.transaction.tackle.service;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.modules.finance.model.FinanceRechargeDetailInfo;
import com.ifacebox.web.modules.finance.service.FinanceRechargeDetailInfoService;
import com.ifacebox.web.modules.finance.service.FinanceRechargeInfoService;
import com.ifacebox.web.modules.transaction.material.model.MaterialInfo;
import com.ifacebox.web.modules.transaction.material.service.MaterialWebService;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.tackle.dao.TackleInfoDao;
import com.ifacebox.web.modules.transaction.tackle.model.TackleInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class TackleInfoService {
    @Resource
    public TackleInfoDao tackleInfoDao;
    @Resource
    public MaterialWebService materialWebService;

    @Resource
    private FinanceRechargeInfoService financeRechargeInfoService;

    @Resource
    private FinanceRechargeDetailInfoService financeRechargeDetailInfoService;


    //售后类型
    public static final Integer CHANGE_MATERIAL = 1;
    public static final Integer REFUND_MONEY = 2;

    //售后记录状态
    public static final Integer TACKLE_STATUS_END = 0;
    public static final Integer TACKLE_STATUS_PROGRESS = 1;
    public static final Integer TACKLE_STATUS_CANCEL = 2;

    //审核进度状态
    public static final Integer EXAMINE_WAIT = 0;
    public static final Integer EXAMINE_PASS = 1;
    public static final Integer EXAMINE_REFUSE =2;


    public boolean tackleLog(TackleInfo tackleInfo,OrderInfo orderInfo) {
        if(tackleInfo.getTackleType().equals(CHANGE_MATERIAL)){
            tackleInfo.setOldMaterialId(orderInfo.getMaterialId());
            return !ObjectUtils.isEmpty(tackleInfoDao.changeMaterialLog(tackleInfo));
        }else if(tackleInfo.getTackleType().equals(REFUND_MONEY)){
            return !ObjectUtils.isEmpty(tackleInfoDao.refundMoneyLog(tackleInfo));
        }
        return false;
    }

    public boolean ongoingTackle(TackleInfo tackleInfo) {
        return !ObjectUtils.isEmpty(this.queryTackleByType(tackleInfo));
    }

    public List<TackleInfo> queryList(TackleInfo tackleInfo, MasterUser masterUser) {
        tackleInfo.setCreateUser(masterUser.getUsername());
        List<TackleInfo> result = tackleInfoDao.queryList(tackleInfo);
        return getTackleInfos(result);
    }

    public Long queryTotal(TackleInfo tackleInfo, MasterUser masterUser) {
        //销售类型,查看自己广告主的售后订单
        //市场类型,查询销售审核通过的订单
        //管理员类型,查询市场审核通过的订单
        tackleInfo.setCreateUser(masterUser.getUsername());
        return tackleInfoDao.queryTotal(tackleInfo);
    }

    public TackleInfo getById(Integer id) {
        return tackleInfoDao.getById(id);
    }

    public TackleInfo queryTackleByType(TackleInfo tackleInfo) {
        return tackleInfoDao.queryTackleByType(tackleInfo);
    }

    public boolean updateStatus(Integer id, int status) {
        return !ObjectUtils.isEmpty(tackleInfoDao.updateStatus(id,status));
    }
    //如果是超管,应该都能看到
    //市场角色,只能看到销售审核完成的,如果上级销售拒绝了,那市场就不需要审核了
    //如果是销售代理或者销售,就只能看到自己广告的售后申请.
    public Long queryExamineTotal(TackleInfo tackleInfo, MasterUser masterUser) {
        //销售,销售代理
        if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_MARKET.getType())){
            return tackleInfoDao.queryMarketTotal(tackleInfo,CHANGE_MATERIAL);
        }else if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_SELL_CHIEF.getType())){
            return tackleInfoDao.queryScTotal(tackleInfo);
            //平台超级管理员admin
        }else if(masterUser.getId().equals(1)){
            return tackleInfoDao.queryAllTotal(tackleInfo);
            //三川审核
        }else{
            return  tackleInfoDao.querySalesTotal(tackleInfo,masterUser.getUsername());
        }
    }

    public List<TackleInfo> queryExamineList(TackleInfo tackleInfo, MasterUser masterUser) {
        List<TackleInfo> result = new ArrayList<>();
        if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_MARKET.getType())){
            result =  tackleInfoDao.queryMarketList(tackleInfo,CHANGE_MATERIAL);
            //销售管理员
        }else if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_SELL_CHIEF.getType())){
            result =  tackleInfoDao.queryScList(tackleInfo);
            //平台超级管理员admin
        }else if(masterUser.getId().equals(1)){
            result =  tackleInfoDao.queryAllList(tackleInfo);
            //三川审核
        }else{
            result =  tackleInfoDao.querySalesList(tackleInfo,masterUser.getUsername());
        }
        return getTackleInfos(result);
    }

    private List<TackleInfo> getTackleInfos(List<TackleInfo> result) {
        for(TackleInfo tackle:result){
            if (tackle.getTackleType()==CHANGE_MATERIAL){
                MaterialInfo oldMaterial = materialWebService.queryById(tackle.getOldMaterialId());
                if(oldMaterial != null){
                    //tackle.setMaterialType(oldMaterial.getMaterialType());
                    tackle.setMaterialName(oldMaterial.getMaterialName());
                    tackle.setMaterialUrl(oldMaterial.getMaterialUrl());
                }
                MaterialInfo newMaterial = materialWebService.queryById(tackle.getNewMaterialId());
                if(newMaterial!=null){
                    //tackle.setNewMaterialType(newMaterial.getMaterialType());
                    tackle.setNewMaterialName(newMaterial.getMaterialName());
                    tackle.setNewMaterialUrl(newMaterial.getMaterialUrl());
                }
            }
        }
        return result;
    }
    @Transactional
    public boolean SalesExamine(TackleInfo tackleInfo) {
        //拒绝情况下,售后结束
        if(tackleInfo.getExamineStatus()==EXAMINE_REFUSE){
            tackleInfoDao.updateStatus(tackleInfo.getId(),TACKLE_STATUS_END);
        }else{
            tackleInfoDao.updateStatus(tackleInfo.getId(),TACKLE_STATUS_PROGRESS);
        }
        return !ObjectUtils.isEmpty(tackleInfoDao.SalesExamine(tackleInfo));
    }
    @Transactional
    public boolean MasterExamine(TackleInfo tackleInfo) {
        if(tackleInfo.getExamineStatus()==EXAMINE_REFUSE){
            tackleInfoDao.updateStatus(tackleInfo.getId(),TACKLE_STATUS_END);
        }else{
            tackleInfoDao.updateStatus(tackleInfo.getId(),TACKLE_STATUS_PROGRESS);
        }
        return !ObjectUtils.isEmpty(tackleInfoDao.MasterExamine(tackleInfo));
    }

    @Transactional
    public boolean AdminExamine(TackleInfo dbInfo, TackleInfo tackleInfo) {
        if(tackleInfo.getExamineStatus().equals(EXAMINE_WAIT)){
            tackleInfoDao.updateStatus(tackleInfo.getId(),TACKLE_STATUS_PROGRESS);
        }else{
            tackleInfoDao.updateStatus(tackleInfo.getId(),TACKLE_STATUS_END);
        }
        if(!ObjectUtils.isEmpty(tackleInfoDao.AdminExamine(tackleInfo))){
            if(tackleInfo.getExamineStatus().equals(EXAMINE_PASS)){
                //换刊
                if(dbInfo.getTackleType().equals(CHANGE_MATERIAL)){
                    return !ObjectUtils.isEmpty(tackleInfoDao.changeMaterial(dbInfo));
                    //退款
                }else if(dbInfo.getTackleType().equals(REFUND_MONEY)){
                    //更新订单状态为退款
                    tackleInfoDao.updateOrderStatus(dbInfo.getOrderId(), OrderInfo.ORDER_REFUND_STATUS);
                    FinanceRechargeDetailInfo rechargeDetailInfo=financeRechargeDetailInfoService.queryCompanyIdByOrderId(dbInfo.getOrderId());
                    //进行退款逻辑操作
                    financeRechargeInfoService.refundOrder(dbInfo);
                    //有退款逻辑需要把把退款的交易记录companyId进行设置
                    if(ObjectUtil.isNotEmpty(rechargeDetailInfo)){
                        return financeRechargeDetailInfoService.updateCompanyByOrderId(rechargeDetailInfo.getCompanyId(),dbInfo.getOrderId())>0;
                    }
                    return true;
                    // throw new RuntimeException();
                }else{
                    return false;
                }
            }else{
                return true;
            }
        }else{
            return false;
        }
    }
}
