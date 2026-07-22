package com.ifacebox.web.modules.transaction.order.service;

import com.ifacebox.web.modules.finance.dao.FinanceRechargeDetailInfoDao;
import com.ifacebox.web.modules.transaction.order.dao.OrderInfoDao;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.List;

@Service
public class OrderCompanyService {

    @Resource
    private OrderInfoDao orderInfoDao;

    @Resource
    private FinanceRechargeDetailInfoDao financeRechargeDetailInfoDao;


    @Transactional(rollbackFor = Exception.class)
    public Boolean updateOrderCompanyId(List<OrderInfo> orderInfos, String companyId){
        financeRechargeDetailInfoDao.updateOrderCompanyByOrderId(orderInfos,companyId);
        return orderInfoDao.updateOrderCompanyId(orderInfos,companyId)>0;
    }
}
