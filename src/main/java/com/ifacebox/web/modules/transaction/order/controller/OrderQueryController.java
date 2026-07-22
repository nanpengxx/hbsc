package com.ifacebox.web.modules.transaction.order.controller;

import com.ifacebox.web.admin.controller.BaseController;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import com.ifacebox.web.modules.transaction.order.service.OrderQueryService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Controller
public class OrderQueryController extends BaseController {
    @Resource
    public OrderQueryService orderQueryService;
    @Resource
    public OrderInfoService orderInfoService;

    @GetMapping("/views/transaction/order_query.html")
    public ModelAndView scheduleExamine(@UserAgentRequest UserAgent userAgent){
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/order/order_query");
        return modelAndView;
    }

    @GetMapping("/transaction/order/list/query.json")
    @ResponseBody
    public ModelResponse<List<OrderInfo>> examineList(@UserAgentRequest UserAgent userAgent, OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if (orderQueryService.orderPower(userAgent.getMasterUser())){
            return new ModelResponse<>(StatusResponse.SUCCESS, orderInfoService.queryExamineTotal(orderInfo), orderInfoService.queryExamineList(orderInfo));
        }
        //查询自己及代理下的广告主所有订单;
        List<MasterUser> allUser = new ArrayList<>();
        allUser.add(userAgent.getMasterUser());
        //递归去全部下级用户
        orderQueryService.getAllUser(allUser,userAgent.getMasterUser().getUsername());

        return new ModelResponse<>(StatusResponse.SUCCESS, orderQueryService.totalAll1(orderInfo, allUser), orderQueryService.queryAll1(orderInfo, allUser));
    }
}
