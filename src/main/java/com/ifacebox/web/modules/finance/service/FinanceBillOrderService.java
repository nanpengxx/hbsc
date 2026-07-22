package com.ifacebox.web.modules.finance.service;

import com.ifacebox.web.modules.finance.dao.FinanceBillOrderDao;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class FinanceBillOrderService {

    @Resource
    private FinanceBillOrderDao financeBillOrderDao;

    public int queryByOrderId(String orderIds){
        return financeBillOrderDao.queryByOrderId(orderIds);
    }
}
