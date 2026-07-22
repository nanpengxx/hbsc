package com.ifacebox.web.yitou.order.service;

import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import com.ifacebox.web.yitou.order.dao.OrderDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;

@Service
public class OrderService {
    @Resource
    public OrderDao orderDao;
    @Resource
    public OrderInfoService orderInfoService;

    /**
     *  订单创建同时+定向选点
     *  userAgent
     *  orderInfo
     *  flag:true:定向投放 false 选点投放
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean launch(UserAgent userAgent,PoiPrice orderInfo,boolean flag) {
        String orderId = BaseUtils.getUUID();
        //order的订单日期转换
        orderInfo.setStartTime(weuiParseDate(orderInfo.getStartTime()));
        orderInfo.setEndTime(weuiParseDate(orderInfo.getEndTime()));
        orderInfo.setOrderId(orderId);
        //先创建订单
        if(this.addOrder(orderInfo,userAgent.getMasterUser().getUsername())){
            this.selectPoi(orderInfo,flag);
        }
        return true;
    }

    public void selectPoi(PoiPrice orderInfo,boolean flag){
        //订单选点
        orderInfo.setCityPicker(orderInfo.getProvince()+"/"+orderInfo.getCity()+"/"+orderInfo.getCounty());
        if (flag){
            orderInfoService.bulkpoiSave(orderInfo.getOrderId(),orderInfo);
        }else{
            String [] pois = orderInfo.getPoiId().split(",");
            for(String poi:pois){
                orderDao.selectPoiSave(orderInfo,poi);
            }
        }
        orderInfoService.updateTheoryMoney(orderInfo.getOrderId());
    }
    public String weuiParseDate(String time){
        String result;
        String [] times = time.split("-");
        result = times[0].replace("年","-");
        result += times[1].replace("月","-").length()==2?"0"+times[1].replace("月","-"):times[1].replace("月","-");
        result += times[2].replace("日","").length()==1?"0"+times[2].replace("日",""):times[2].replace("日","");
        return result;
    }

    public boolean addOrder(PoiPrice orderInfo,String createUser){
        return !ObjectUtils.isEmpty(orderDao.addOrder(orderInfo,createUser));
    }

}
