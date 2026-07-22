package com.ifacebox.web.modules.transaction.bonus.service;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.modules.transaction.bonus.dao.OrderBonusSellInfDao;
import com.ifacebox.web.modules.transaction.bonus.model.OrderBonusInfo;
import com.ifacebox.web.modules.transaction.bonus.model.OrderBonusInfoQuery;
import com.ifacebox.web.modules.transaction.bonus.model.OrderBonusInfoStatusEnum;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;

@Service
public class OrderBonusSellInfoService {

    @Resource
    private OrderBonusSellInfDao orderBonusSellInfDao;

    @Resource
    private MasterUserService masterUserService;


    public Integer add(OrderBonusInfo orderBonusInfo) {
        return orderBonusSellInfDao.add(orderBonusInfo);
    }

    public List<OrderBonusInfo> query(OrderBonusInfoQuery orderBonusInfoQuery,MasterUser masterUser) {
        return orderBonusSellInfDao.query(orderBonusInfoQuery,masterUser);
    }

    public Long total(OrderBonusInfoQuery orderBonusInfoQuery,MasterUser masterUser) {
        return orderBonusSellInfDao.count(orderBonusInfoQuery,masterUser);
    }

    public int updateBonus(OrderBonusInfo orderBonusInfo) {

        OrderBonusInfo nextBonusInfo= new OrderBonusInfo();
        nextBonusInfo.setOrderId(orderBonusInfo.getOrderId());
        nextBonusInfo.setBonus(orderBonusInfo.getDistributeBonus());
        nextBonusInfo.setRootUser(orderBonusInfo.getNextUser());
        nextBonusInfo.setNextUser(getNextUserName(orderBonusInfo));
        if(StringUtils.isEmpty(nextBonusInfo.getNextUser())){
            nextBonusInfo.setStatus(OrderBonusInfoStatusEnum.STATUS_OK.getStatus());
        }
        orderBonusSellInfDao.add(nextBonusInfo);
        //设置为审核状态
        orderBonusInfo.setStatus(OrderBonusInfoStatusEnum.STATUS_OK.getStatus());

        return orderBonusSellInfDao.updateBonus(orderBonusInfo);
    }

    public OrderBonusInfo queryByOrderId(String orderId){
        return orderBonusSellInfDao.queryByOrderId(orderId);
    }

    public OrderBonusInfo queryByOrderIdAndChannelAgentUser(String orderId,String channelAgentUser){
        return  orderBonusSellInfDao.queryByOrderIdAndChannelAgentUser(orderId,channelAgentUser);
    }

    private String getNextUserName(OrderBonusInfo orderBonusInfo){
        //获取广告主用户
        MasterUser masterUser=masterUserService.queryByUsername(orderBonusInfo.getCreateUser());
        //查找广告主的创建用户
        if(ObjectUtil.isNotEmpty(masterUser)){
            if(masterUser.getCreateUser().equals(orderBonusInfo.getNextUser())){
                return "";
            }
        }
        return "";
    }

}
