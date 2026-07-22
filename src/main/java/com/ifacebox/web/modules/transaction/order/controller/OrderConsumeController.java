package com.ifacebox.web.modules.transaction.order.controller;

import com.ifacebox.web.admin.controller.BaseController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderConsumeService;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Controller
public class OrderConsumeController extends BaseController {
    @Resource
    public OrderConsumeService orderConsumeService;

    @GetMapping("/views/transaction/order_consume.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent){
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/order/order_consume");
        return modelAndView;
    }

    @PostMapping("/transaction/order/card/order_consume.json")
    @ResponseBody
    public BaseResponse examineList(@UserAgentRequest UserAgent userAgent, OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        try{
            orderInfo.setCreateUser(userAgent.getMasterUser().getUsername());
            return new BaseResponse(StatusResponse.SUCCESS,orderConsumeService.findConsumeCard(orderInfo));
        }catch (Exception e){
            return new BaseResponse(StatusResponse.EXCEPTION,e.getMessage());
        }
    }

    @GetMapping("/transaction/order/consume/list.json")
    @ResponseBody
    public ModelResponse<List<OrderInfo>> consumeList(@UserAgentRequest UserAgent userAgent,OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if(orderInfo.getStartTime()==null||orderInfo.getEndTime()==null){
            return new ModelResponse(StatusResponse.SUCCESS,0L,null);
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date begin = sdf.parse(orderInfo.getStartTime());
            Date end = sdf.parse(orderInfo.getEndTime());
            List<Date> dateList = findDates(begin, end);
            List<OrderInfo> result = new ArrayList<OrderInfo>();
            for(int i = orderInfo.getOffset();i<orderInfo.getOffset()+orderInfo.getLimit()&&i<dateList.size();i++){
                Date date = dateList.get(i);
                String time = getStringDate(date,"yyyy-MM-dd");
                OrderInfo baseModel = orderConsumeService.queryByTime(orderInfo.getOrderId(),userAgent.getMasterUser().getUsername(),time);
                if(baseModel==null||baseModel.getConsumeTime()==null){
                    result.add(new OrderInfo("0",0,0,time));
                }else{
                    //查询当日订单信息;
                    result.add(baseModel);
                }
            }
            return new ModelResponse(StatusResponse.SUCCESS,(long)dateList.size(),result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ModelResponse(StatusResponse.EXCEPTION);
        }
    }

    @GetMapping("/transaction/day/order/consume.json")
    @ResponseBody
    public ModelResponse<List<OrderInfo>> orderConsume(@UserAgentRequest UserAgent userAgent,OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if(orderInfo.getConsumeTime()==null){
            return new ModelResponse(StatusResponse.SUCCESS,-1L,null);
        }

        try {
            List<OrderInfo> result = orderConsumeService.findOrderInfo(orderInfo.getOrderId(),userAgent.getMasterUser().getUsername(),orderInfo.getConsumeTime());
            return new ModelResponse(StatusResponse.SUCCESS,(long)result.size(),result);
        } catch (Exception e) {
            e.printStackTrace();
            return new ModelResponse(StatusResponse.EXCEPTION);
        }
    }

    @PostMapping("/transaction/order/chart/order_consume.json")
    @ResponseBody
    public BaseResponse data(@UserAgentRequest UserAgent userAgent, OrderInfo orderInfo) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date begin = sdf.parse(orderInfo.getStartTime());
            Date end = sdf.parse(orderInfo.getEndTime());
            List<Date> dateList = findDates(begin, end);
            List<OrderInfo> result = new ArrayList<OrderInfo>();
            for(Date date:dateList){
                String time = getStringDate(date,"yyyy-MM-dd");
                OrderInfo baseModel = orderConsumeService.queryByTime(orderInfo.getOrderId(),userAgent.getMasterUser().getUsername(),time);
                if(baseModel==null||baseModel.getConsumeTime()==null){
                    result.add(new OrderInfo("0",0,0,time));
                }else{
                    result.add(baseModel);
                }
            }
            return new BaseResponse(StatusResponse.SUCCESS,result);
        } catch (Exception e) {
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,e.getMessage());
        }
    }

    public static List<Date> findDates(Date dBegin, Date dEnd){
        List<Date> lDate = new ArrayList<Date>();
        lDate.add(dBegin);
        Calendar calBegin = Calendar.getInstance();
        // 使用给定的 Date 设置此 Calendar 的时间
        calBegin.setTime(dBegin);
        Calendar calEnd = Calendar.getInstance();
        // 使用给定的 Date 设置此 Calendar 的时间
        calEnd.setTime(dEnd);
        // 测试此日期是否在指定日期之后
        while (dEnd.after(calBegin.getTime())){
            // 根据日历的规则，为给定的日历字段添加或减去指定的时间量
            calBegin.add(Calendar.DAY_OF_MONTH, 1);
            lDate.add(calBegin.getTime());
        }
        return lDate;
    }

    public static String getStringDate(Date date,String format) {
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        String dateString = formatter.format(date);
        return dateString;
    }
}
