package com.ifacebox.web.modules.transaction.order.service;

import com.ifacebox.web.modules.transaction.order.dao.OrderConsumeDao;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class OrderConsumeService {
    @Resource

    public OrderConsumeDao orderConsumeDao;

    public List<OrderInfo> findConsumeCard(OrderInfo orderInfo) {
        return orderConsumeDao.findConsumeCard(orderInfo);
    }

    public OrderInfo queryByTime(String orderId,String userName, String time) {
        return orderConsumeDao.queryByTime(orderId,userName,time);
    }

    public List<OrderInfo> queryList(OrderInfo orderInfo) {
        return orderConsumeDao.queryList(orderInfo);
    }

    public Long queryTotal(OrderInfo orderInfo) {
        return 10L;
    }

    public List<OrderInfo> findOrderInfo(String orderId,String username, String time) {
        return orderConsumeDao.findOrderInfo(orderId,username,time);
    }
}
