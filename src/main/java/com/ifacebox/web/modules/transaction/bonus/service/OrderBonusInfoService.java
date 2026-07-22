package com.ifacebox.web.modules.transaction.bonus.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.modules.finance.dao.FinanceRechargeInfoDao;
import com.ifacebox.web.modules.transaction.bonus.dao.OrderBonusInfoDao;
import com.ifacebox.web.modules.transaction.bonus.dao.OrderBonusSellInfDao;
import com.ifacebox.web.modules.transaction.bonus.model.OrderBonusInfo;
import com.ifacebox.web.modules.transaction.bonus.model.OrderBonusInfoQuery;
import com.ifacebox.web.modules.transaction.bonus.model.OrderBonusInfoStatusEnum;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.List;

@Service
public class OrderBonusInfoService {
    @Resource
    private OrderBonusInfoDao orderBonusInfoDao;

    @Resource
    private OrderBonusSellInfDao orderBonusSellInfDao;

    @Resource
    private MasterUserService masterUserService;

    @Resource
    private FinanceRechargeInfoDao financeRechargeInfoDao;

    public Integer add(OrderBonusInfo orderBonusInfo) {
        return orderBonusInfoDao.add(orderBonusInfo);
    }

    public List<OrderBonusInfo> query(OrderBonusInfoQuery orderBonusInfoQuery) {
        return orderBonusInfoDao.query(orderBonusInfoQuery);
    }

    public List<OrderBonusInfo> queryByRootUser(String rootUser) {
        return orderBonusInfoDao.queryByRootUser(rootUser);
    }


    public Long total(OrderBonusInfoQuery orderBonusInfoQuery) {
        return orderBonusInfoDao.count(orderBonusInfoQuery);
    }


    @Transactional
    public int updateBonus(MasterUser masterUser, OrderBonusInfo orderBonusInfo) {
        OrderBonusInfo bonusInfo = new OrderBonusInfo();
        bonusInfo.setOrderId(orderBonusInfo.getOrderId());
        bonusInfo.setBonus(orderBonusInfo.getBonus());
        bonusInfo.setRootUser(orderBonusInfo.getRootUser());
        bonusInfo.setBonusUser(masterUser.getUsername());
//        if(StringUtils.isEmpty(bonusInfo.getNextUser())){
//            bonusInfo.setStatus(OrderBonusInfoStatusEnum.STATUS_OK.getStatus());
//        }
        if(StrUtil.isNotEmpty(orderBonusInfo.getChannelAgentUser())){
            bonusInfo.setChannelAgentUser(orderBonusInfo.getChannelAgentUser());
            bonusInfo.setStatus(OrderBonusInfoStatusEnum.STATUS_OK.getStatus());
            bonusInfo.setNextUser("");

            MasterUser channelMasterUser=masterUserService.queryByUsername(orderBonusInfo.getChannelAgentUser());
            if(ObjectUtil.isNotEmpty(channelMasterUser)){
                //查询充值表中是否有记录，有记录直接更新佣金收入
                if(financeRechargeInfoDao.queryByUserId(StrUtil.toString(channelMasterUser.getId()))>0){

                    financeRechargeInfoDao.updateBonusAmountByUserId(StrUtil.toString(channelMasterUser.getId()),StrUtil.toString(orderBonusInfo.getBonus()));
                //无记录的话直接插入
                }else{
                    financeRechargeInfoDao.addBonusAmount(StrUtil.toString(channelMasterUser.getId()),StrUtil.toString(orderBonusInfo.getBonus()));
                }
            }
        }
        //设置为审核状态
        orderBonusInfo.setStatus(OrderBonusInfoStatusEnum.STATUS_OK.getStatus());
        orderBonusInfo.setBonusUser(masterUser.getUsername());
        orderBonusInfo.setCommissionRate(orderBonusInfo.getCommissionRate());
        //如果是，易投用户更新易投用户收益余额,只分一级
        MasterUser incomeUser = masterUserService.queryByUsername(orderBonusInfo.getRootUser());
        if(incomeUser.getType().equals(MasterUserTypeEnum.TYPE_YITOU.getType())){
            this.updateYitouIncome(incomeUser.getId(),orderBonusInfo.getBonus());
        }else{
            //设置下一级用户
            orderBonusSellInfDao.add(bonusInfo);
        }
        //分润金额添加到finance_recharge_info表

        //更新分润表
        return orderBonusInfoDao.updateBonus(orderBonusInfo);
    }
    //更新佣金收入
    public Integer updateYitouIncome(Integer userId,Double bonus) {
        return orderBonusInfoDao.updateYitouIncome(userId,bonus);
    }

    private String getNextUserName(OrderBonusInfo orderBonusInfo) {
        //获取广告主用户
        MasterUser masterUser = masterUserService.queryByUsername(orderBonusInfo.getCreateUser());
        //查找广告主的创建用户
        if (ObjectUtil.isNotEmpty(masterUser)) {
            //广告主的创建用户和顶级销售账号一致，返回用户名称
            if (orderBonusInfo.getRootUser().equals(masterUser.getCreateUser())) {
                if(masterUser.getType().intValue()!= MasterUserTypeEnum.TYPE_AD.getType()){
                    return masterUser.getUsername();
                }else{
                    return "";
                }
            }
            MasterUser masterUser1 = masterUserService.queryByUsername(masterUser.getCreateUser());
            if (ObjectUtil.isNotEmpty(masterUser1)) {
                if (orderBonusInfo.getRootUser().equals(masterUser1.getCreateUser())) {
                    return masterUser1.getUsername();
                }
            }
        }
        return "";
    }
}
