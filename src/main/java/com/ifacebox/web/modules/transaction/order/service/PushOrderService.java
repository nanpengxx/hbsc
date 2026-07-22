package com.ifacebox.web.modules.transaction.order.service;

import cn.hutool.core.util.IdUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.finance.dao.FinanceRechargeDetailInfoDao;
import com.ifacebox.web.modules.transaction.order.dao.OrderInfoDao;
import com.ifacebox.web.modules.transaction.order.dao.PushOrderDao;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.UUID;

@Service
public class PushOrderService {
    @Resource
    public PushOrderDao pushOrderDao;
    @Resource
    public FinanceRechargeDetailInfoDao financeRechargeDetailInfoDao;

    public boolean save(OrderInfo orderInfo) {
        String time = orderInfo.getStartTime();
        orderInfo.setStartTime(time.split(OrderInfo.TIME_SPLIT)[0]);
        orderInfo.setEndTime(time.split(OrderInfo.TIME_SPLIT)[1]);
        orderInfo.setOrderId(IdUtil.simpleUUID());
        return !ObjectUtils.isEmpty(pushOrderDao.save(orderInfo));
    }

    public boolean isPay(String orderId) {
        return true;
    }

    public boolean edit(OrderInfo orderInfo) {
        String time = orderInfo.getStartTime();
        orderInfo.setStartTime(time.split(OrderInfo.TIME_SPLIT)[0]);
        orderInfo.setEndTime(time.split(OrderInfo.TIME_SPLIT)[1]);
        return !ObjectUtils.isEmpty(pushOrderDao.edit(orderInfo));
    }

    public List<OrderInfo> queryAll(OrderInfo orderInfo) {
        return pushOrderDao.queryAll(orderInfo);
    }

    public Long queryAllTotal(OrderInfo orderInfo) {
        return pushOrderDao.queryAllTotal(orderInfo);
    }

    public List<OrderInfo> query(OrderInfo orderInfo, List<MasterUser> allUser){
        return pushOrderDao.query(orderInfo,allUser);
    }
    public Long  total(OrderInfo orderInfo, List<MasterUser> allUser){
        return pushOrderDao.total(orderInfo,allUser);
    }

    public OrderInfo getOrderById(String orderId) {
        return pushOrderDao.getOrderById(orderId);
    }

    public OrderInfo queryByOrderId(String orderId){
        return pushOrderDao.queryByOrderId(orderId);
    }

    public boolean delete(String orderId) {
        return !ObjectUtils.isEmpty(pushOrderDao.delete(orderId));
    }

    public boolean updatePayStatus(String orderId) {
        return !ObjectUtils.isEmpty(pushOrderDao.updatePayStatus(orderId));
    }

    public boolean updateOrderRefund(String orderId) {
        return !ObjectUtils.isEmpty(pushOrderDao.updateOrderRefund(orderId));
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean setOrderCompany(List<OrderInfo> orderInfos, String companyId){
        financeRechargeDetailInfoDao.updateOrderCompanyByOrderId(orderInfos,companyId.equals("")?null:companyId);
        return !ObjectUtils.isEmpty(pushOrderDao.setOrderCompany(orderInfos,companyId.equals("")?null:companyId));
    }

    public boolean queryByCompanyId(String companyId){
        return pushOrderDao.queryByCompanyId(companyId)>0;
    }
}
