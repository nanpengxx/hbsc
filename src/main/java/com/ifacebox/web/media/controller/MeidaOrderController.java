package com.ifacebox.web.media.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.media.service.MediaAuthService;
import com.ifacebox.web.media.service.MediaOrderService;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class MeidaOrderController  extends BaseViewController {

    @Resource
    public MediaOrderService mediaOrderService;
    @Resource
    public OrderInfoService orderInfoService;

    @GetMapping("/views/media/media_order.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/media/media_order");
        return modelAndView;
    }


    @GetMapping("/media/order/list.json")
    @ResponseBody
    public ModelResponse<List<OrderInfo>> examineList(@UserAgentRequest UserAgent userAgent, OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        orderInfo.setOperateUser(userAgent.getMasterUser().getUsername());
        return new ModelResponse<>(StatusResponse.SUCCESS, mediaOrderService.queryTotal(orderInfo,userAgent.getMasterUser()), mediaOrderService.queryList(orderInfo,userAgent.getMasterUser()));
    }

    @PutMapping("/media/order/examine.json")
    @ResponseBody
    public BaseResponse examine(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated OrderInfo updateInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (updateInfo.getExamineStatus()==null){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "请选择审核状态");
        }
        OrderInfo orderInfo =  orderInfoService.getOrderById(updateInfo.getOrderId());
        if (ObjectUtils.isEmpty(orderInfo)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "订单不存在！");
        }
        if (mediaOrderService.examine(updateInfo,userAgent.getMasterUser())) {
            traceLoggerService.addTraceLogger(userAgent, "媒体订单审核成功【{}】", updateInfo.toString(),userAgent.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }
    //返回媒体对订单的审核结果
    @GetMapping("/media/order/examine/result.json")
    @ResponseBody
    public ModelResponse<List<OrderInfo>> examineResult(@UserAgentRequest UserAgent userAgent,OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, mediaOrderService.queryExResultTotal(orderInfo), mediaOrderService.queryExResultList(orderInfo));
    }

    @PostMapping("/media/order/examine/judge.json")
    @ResponseBody
    public BaseResponse judge(@UserAgentRequest UserAgent userAgent, @RequestBody OrderInfo updateInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        /**
         * 媒体订单表,对订单审核全部通过,返回true;
         */
        if (mediaOrderService.judge(updateInfo)) {
            return new BaseResponse(StatusResponse.SUCCESS,true);
        } else {
            return new BaseResponse(StatusResponse.SUCCESS,false);
        }
    }
}