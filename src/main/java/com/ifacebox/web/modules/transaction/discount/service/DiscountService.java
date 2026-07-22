package com.ifacebox.web.modules.transaction.discount.service;

import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.media.service.MediaOrderService;
import com.ifacebox.web.modules.transaction.discount.dao.DiscountDao;
import com.ifacebox.web.modules.transaction.order.dao.OrderInfoDao;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class DiscountService {

    @Resource
    public DiscountDao discountDao;
    @Resource
    public OrderInfoDao orderInfoDao;
    @Resource
    public MediaOrderService mediaOrderService;

    public Long total(OrderInfo orderInfo) {
        return discountDao.total(orderInfo);
    }

    public List<OrderInfo> query(OrderInfo orderInfo) {
        return discountDao.query(orderInfo);
    }

    public boolean update(OrderInfo updateInfo) {
        return !ObjectUtils.isEmpty(discountDao.update(updateInfo));
    }

    public List<OrderInfo>  queryExamineList(OrderInfo orderInfo) {
        return discountDao.queryExamineList(orderInfo);
    }

    public Long queryExamineTotal(OrderInfo orderInfo) {
        return discountDao.queryExamineTotal(orderInfo);
    }

    @Transactional
    public boolean examine(OrderInfo updateInfo) {
        //设置折扣,并且审核成功了.
        //如果订单审核成功
        //需要对媒体下的订单,同比例修改支付金额.
        if(updateInfo.getDiscountStatus().equals(1)){
            OrderInfo orderInfo = orderInfoDao.getOrderById(updateInfo.getOrderId());
            //BigDecimal flag = new BigDecimal(orderInfo.getPayMoney()).divide(new BigDecimal(orderInfo.getTheoryMoney()));
            BigDecimal a = new BigDecimal(orderInfo.getPayMoney());
            BigDecimal b = new BigDecimal(orderInfo.getTheoryMoney());
            BigDecimal flag = a.divide(b, 2, RoundingMode.HALF_UP);
            List<OrderInfo> mediaList = mediaOrderService.queryMediaOrderById(updateInfo.getOrderId());
            for(OrderInfo mediaOrder:mediaList){
                String payMoney = flag.multiply(new BigDecimal(mediaOrder.getTheoryMoney())).toString();
                mediaOrder.setPayMoney(payMoney);
                discountDao.updateMediaPay(mediaOrder);
            }
        }
        return !ObjectUtils.isEmpty(discountDao.examine(updateInfo));
    }
}
