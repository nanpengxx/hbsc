package com.ifacebox.web.modules.transaction.discount.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.transaction.discount.service.DiscountService;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Controller
public class DiscountController extends BaseViewController {
    @Resource
    public DiscountService discountService;
    @Resource
    public OrderInfoService orderInfoService;
    @GetMapping("/views/transaction/discount_set.html")
    public ModelAndView discount(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/discount/discount_set.html");
        return modelAndView;
    }

    @GetMapping("/views/transaction/discount_examine.html")
    public ModelAndView examine(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/discount/discount_examine");
        return modelAndView;
    }

    @GetMapping("/transaction/discount/list.json")
    @ResponseBody
    public ModelResponse<List<OrderInfo>> list(@UserAgentRequest UserAgent userAgent,OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        orderInfo.setOperateUser(userAgent.getMasterUser().getUsername());
        return new ModelResponse<>(StatusResponse.SUCCESS, discountService.total(orderInfo), discountService.query(orderInfo));
    }

    @GetMapping("/transaction/discount/examine_list.json")
    @ResponseBody
    public ModelResponse<List<OrderInfo>> examineList(@UserAgentRequest UserAgent userAgent,OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        orderInfo.setOperateUser(userAgent.getMasterUser().getUsername());
        return new ModelResponse<>(StatusResponse.SUCCESS, discountService.queryExamineTotal(orderInfo), discountService.queryExamineList(orderInfo));
    }

    @PutMapping("/transaction/discount/examine.json")
    @ResponseBody
    public BaseResponse examine(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated OrderInfo updateInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (updateInfo.getDiscountStatus()==null){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "请选择审核状态");
        }
        OrderInfo orderInfo =  orderInfoService.getOrderById(updateInfo.getOrderId());
        if (ObjectUtils.isEmpty(orderInfo)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "订单不存在！");
        }
        if (orderInfoService.isPay(updateInfo.getOrderId())){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "订单已支付！");
        }
        if (discountService.examine(updateInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "设订单折扣审核成功【{}】", updateInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @PutMapping("/transaction/discount/update.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated OrderInfo updateInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        OrderInfo orderInfo =  orderInfoService.getOrderById(updateInfo.getOrderId());
        if (ObjectUtils.isEmpty(orderInfo)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "订单不存在！");
        }
        if (orderInfoService.isPay(updateInfo.getOrderId())){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "订单已支付！");
        }
        if(new BigDecimal(updateInfo.getPayMoney()).compareTo(new BigDecimal("0"))<0){
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "支付金额需不小于0！");
        }
        if (discountService.update(updateInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "设置订单折扣成功【{}】", updateInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }
}
