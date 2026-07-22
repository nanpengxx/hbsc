package com.ifacebox.web.modules.transaction.order.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.finance.model.FinanceRechargeDetailInfo;
import com.ifacebox.web.modules.finance.service.FinanceRechargeDetailInfoService;
import com.ifacebox.web.modules.finance.service.FinanceRechargeInfoService;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import com.ifacebox.web.modules.transaction.order.service.OrderQueryService;
import com.ifacebox.web.modules.transaction.order.service.PushOrderService;
import com.ifacebox.web.modules.transaction.tackle.model.TackleInfo;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Controller
public class PushOrderController extends BaseViewController {
    @Resource
    public PushOrderService pushOrderService;
    @Resource
    public OrderQueryService orderQueryService;
    @Resource
    public FinanceRechargeInfoService payService;
    @Resource
    public MasterUserService masterUserService;
    @Resource
    private FinanceRechargeDetailInfoService financeRechargeDetailInfoService;

    @GetMapping("/views/transaction/push_order.html")
    public ModelAndView pushOrder(@UserAgentRequest UserAgent userAgent){
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/order/push_order");
        return modelAndView;
    }

    @GetMapping("/views/transaction/push_company.html")
    public ModelAndView pushCompany(@UserAgentRequest UserAgent userAgent){
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/order/push_company");
        return modelAndView;
    }

    @PostMapping("/transaction/push/order/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (pushOrderService.save(orderInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "创建信息流订单成功！【{}】", orderInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PutMapping("/transaction/push/order/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        OrderInfo dbOrder =  pushOrderService.getOrderById(orderInfo.getOrderId());
        if (ObjectUtils.isEmpty(dbOrder)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "订单不存在！");
        }
        if(dbOrder.getPayStatus().equals(2)){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "订单已支付！不可修改");
        }
        if (pushOrderService.edit(orderInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "修改信息流订单成功！【{}】", orderInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @GetMapping("/transaction/push/order/query.json")
    @ResponseBody
    public ModelResponse<List<OrderInfo>> examineList(@UserAgentRequest UserAgent userAgent, OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //查询全部
        if (orderQueryService.orderPower(userAgent.getMasterUser())){
            return new ModelResponse<>(StatusResponse.SUCCESS, pushOrderService.queryAllTotal(orderInfo), pushOrderService.queryAll(orderInfo));
        }
        //查询自己及代理下的广告主所有订单;
        List<MasterUser> allUser = new ArrayList<>();
        allUser.add(userAgent.getMasterUser());
        //递归去全部下级用户
        orderQueryService.getAllUser(allUser,userAgent.getMasterUser().getUsername());
        return new ModelResponse<>(StatusResponse.SUCCESS, pushOrderService.total(orderInfo, allUser), pushOrderService.query(orderInfo, allUser));
    }

    @DeleteMapping("/transaction/push/order/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam String orderId) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        OrderInfo dbOrder =  pushOrderService.getOrderById(orderId);
        if (ObjectUtils.isEmpty(dbOrder)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "删除的订单不存在！");
        }
        if(dbOrder.getPayStatus().equals(2)){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "订单已支付！不可删除");
        }
        if (pushOrderService.delete(orderId)) {
            traceLoggerService.addTraceLogger(userAgent, "删除信息流订单成功！【{}】", dbOrder.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }
    //充值&退款

    @PutMapping("/transaction/push/order/pay.json")
    @ResponseBody
    public BaseResponse pay(@UserAgentRequest UserAgent userAgent, String orderId) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        OrderInfo dbOrder =  pushOrderService.getOrderById(orderId);
        if (ObjectUtils.isEmpty(dbOrder)) {
            return new BaseResponse(StatusResponse.PAY_FAIL, "支付的订单不存在！");
        }
        if (dbOrder.getPayStatus()==2){
            return new BaseResponse(StatusResponse.PAY_FAIL, "订单已支付！");
        }
        MasterUser payUser = masterUserService.queryByUsername(dbOrder.getCreateUser());
        if (ObjectUtils.isEmpty(payUser)) {
            return new BaseResponse(StatusResponse.PAY_FAIL, "支付用户不存在！");
        }
        BaseResponse response = payService.payOrder(payUser.getId()+"",dbOrder.getCreateUser(),dbOrder.getPayMoney()+"",orderId);
        if (response.getCode()==0){
            //更新订单支付状态
            if (pushOrderService.updatePayStatus(orderId)){
                traceLoggerService.addTraceLogger(userAgent, "信息流订单支付状态更新成功【{}】", dbOrder.toString());
            }
            traceLoggerService.addTraceLogger(userAgent, "订单支付成功【{}】", dbOrder.toString());
        }
        return response;
    }

    @PutMapping("/transaction/push/order/refund.json")
    @ResponseBody
    public BaseResponse refund(@UserAgentRequest UserAgent userAgent, String orderId) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        OrderInfo dbOrder =  pushOrderService.getOrderById(orderId);
        if (ObjectUtils.isEmpty(dbOrder)) {
            return new BaseResponse(StatusResponse.EXCEPTION, "退款的订单不存在！");
        }
        if (dbOrder.getPayStatus()!=2){
            return new BaseResponse(StatusResponse.EXCEPTION, "订单未支付,不需要退款！");
        }
        MasterUser payUser = masterUserService.queryByUsername(dbOrder.getCreateUser());
        if (ObjectUtils.isEmpty(payUser)) {
            return new BaseResponse(StatusResponse.EXCEPTION, "退款用户不存在！");
        }
        //已退款后的订单不可再进行操作
        if(dbOrder.getOrderStatus().equals(2)){
            return new BaseResponse(StatusResponse.EXCEPTION, "已进行过退款,不可再进行退款！");
        }
        FinanceRechargeDetailInfo financeRechargeDetailInfo=financeRechargeDetailInfoService.queryCompanyIdByOrderId(orderId);
        if (payService.refundOrder(new TackleInfo(dbOrder))){
            //更新订单支付状态
            if (pushOrderService.updateOrderRefund(orderId)){
                traceLoggerService.addTraceLogger(userAgent, "信息流订单支付状态更新成功【{}】", dbOrder.toString());
            }
            traceLoggerService.addTraceLogger(userAgent, "订单支付成功【{}】", dbOrder.toString());
            //对退款后的交易明细设置companyId
            if(ObjectUtil.isNotEmpty(financeRechargeDetailInfo)){
                financeRechargeDetailInfoService.updateCompanyByOrderId(financeRechargeDetailInfo.getCompanyId(),orderId);
            }
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            return new BaseResponse(StatusResponse.EXCEPTION);
        }
    }

    @PutMapping("/transaction/push/company/set.json")
    @ResponseBody
    public BaseResponse setCompany(@UserAgentRequest UserAgent userAgent,  @RequestBody List<OrderInfo> orderInfos, String companyId) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (ObjectUtil.isEmpty(orderInfos)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "请选择操作订单！");
        }
        if (pushOrderService.setOrderCompany(orderInfos, companyId)) {
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }
}
