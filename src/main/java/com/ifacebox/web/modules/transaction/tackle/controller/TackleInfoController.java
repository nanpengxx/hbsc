package com.ifacebox.web.modules.transaction.tackle.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import com.ifacebox.web.modules.transaction.tackle.model.TackleInfo;
import com.ifacebox.web.modules.transaction.tackle.service.TackleInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Controller
public class TackleInfoController extends BaseViewController {
    @Resource
    public TackleInfoService tackleInfoService;
    @Resource
    public OrderInfoService orderInfoService;

    @GetMapping("/views/transaction/tackle_info.html")
    public ModelAndView discount(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/tackle/tackle_list.html");
        return modelAndView;
    }

    @GetMapping("/views/transaction/tackle_examine.html")
    public ModelAndView examine(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        if(userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_MARKET.getType())){
            modelAndView.addObject("userType",2);
        }else if(userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_CHIEF.getType())){
            modelAndView.addObject("userType",3);
        }else{
            modelAndView.addObject("userType",1);
        }
        modelAndView.setViewName("views/transaction/tackle/tackle_examine.html");
        return modelAndView;
    }

    @PostMapping("/transaction/tackle/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated TackleInfo tackleInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        OrderInfo orderInfo = orderInfoService.getOrderById(tackleInfo.getOrderId());
        if (ObjectUtils.isEmpty(orderInfo)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单不存在！");
        }
        //如果订单未支付,则不需要进行售后
        if(!orderInfoService.isPay(tackleInfo.getOrderId())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单暂未支付！无需售后服务！");
        }
        if (tackleInfo.getTackleType().equals(TackleInfoService.CHANGE_MATERIAL)){
            if(ObjectUtils.isEmpty(tackleInfo.getNewMaterialId())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "请选择换刊物料！");
            }
            if(orderInfo.getMaterialId().equals(tackleInfo.getNewMaterialId())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "换刊物料与当前订单物料一致！");
            }
        }
        if(tackleInfo.getTackleType().equals(TackleInfoService.REFUND_MONEY)){
            if(ObjectUtils.isEmpty(tackleInfo.getRefundMoney())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "请输入退款金额！");
            }
            //compareTo
            int flag = new BigDecimal(tackleInfo.getRefundMoney()).compareTo(new BigDecimal(orderInfo.getPayMoney()));
            if(flag>1){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "退款金额不能大于支付金额！");
            }
        }
        //是否有正在进行的售后
        if (tackleInfoService.ongoingTackle(tackleInfo)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "该订单已有正在进行中的同类售后申请！");
        }
        if (tackleInfoService.tackleLog(tackleInfo,orderInfo)) {
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @GetMapping("/transaction/tackle/list.json")
    @ResponseBody
    public ModelResponse<List<TackleInfo>> tackleList(@UserAgentRequest UserAgent userAgent, TackleInfo tackleInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, tackleInfoService.queryTotal(tackleInfo,userAgent.getMasterUser()), tackleInfoService.queryList(tackleInfo,userAgent.getMasterUser()));
    }

    @DeleteMapping("/transaction/tackle/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        TackleInfo tackleInfo = tackleInfoService.getById(id);
        if (ObjectUtils.isEmpty(tackleInfo)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "售后申请不存在！");
        }
        if(tackleInfo.getTackleStatus()==0){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "售后申请已完结,不需要撤销！");
        }
        if(tackleInfo.getTackleStatus()==2){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "当前售后申请已是撤销状态,不需要重复撤销！");
        }
        if (tackleInfoService.updateStatus(id,TackleInfoService.TACKLE_STATUS_CANCEL)) {
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @GetMapping("/transaction/tackle/examine_list.json")
    @ResponseBody
    public ModelResponse<List<TackleInfo>> examineList(@UserAgentRequest UserAgent userAgent, TackleInfo tackleInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, tackleInfoService.queryExamineTotal(tackleInfo,userAgent.getMasterUser()), tackleInfoService.queryExamineList(tackleInfo,userAgent.getMasterUser()));
    }

    @PutMapping("/transaction/tackle/examine_save.json")
    @ResponseBody
    public BaseResponse examine(@UserAgentRequest UserAgent userAgent, @RequestBody TackleInfo tackleInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        TackleInfo dbInfo = tackleInfoService.getById(tackleInfo.getId());
        if (ObjectUtils.isEmpty(dbInfo)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "售后记录不存在！");
        }
        if(dbInfo.getTackleStatus().equals(TackleInfoService.TACKLE_STATUS_CANCEL)){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "售后已撤销，不需要审核！");
        }
        MasterUser masterUser = userAgent.getMasterUser();
        //市场审核
        if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_MARKET.getType())){
            if(dbInfo.getMarketExamine()!=null&&dbInfo.getMarketExamine().equals(TackleInfoService.EXAMINE_PASS)){
                return new BaseResponse(StatusResponse.UPDATE_FAIL, "售后已审核通过,不可做修改！");
            }else{
                if (tackleInfoService.MasterExamine(tackleInfo)) {
                    traceLoggerService.addTraceLogger(userAgent, "售后审核成功【{}】", tackleInfo.toString());
                    return new BaseResponse(StatusResponse.SUCCESS);
                } else {
                    return new BaseResponse(StatusResponse.UPDATE_FAIL);
                }
            }
        //三川审核
        }else if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_SELL_CHIEF.getType())){
            if(dbInfo.getAdminExamine()!=null&&dbInfo.getAdminExamine().equals(TackleInfoService.EXAMINE_PASS)){
                return new BaseResponse(StatusResponse.UPDATE_FAIL, "售后已审核通过,不可做修改！");
            }else{
                if (tackleInfoService.AdminExamine(dbInfo,tackleInfo)) {
                    traceLoggerService.addTraceLogger(userAgent, "售后审核成功【{}】", tackleInfo.toString());
                    return new BaseResponse(StatusResponse.SUCCESS);
                } else {
                    return new BaseResponse(StatusResponse.UPDATE_FAIL);
                }
            }
        }else if(masterUser.getUsername().equals("admin")){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "无审核权限！");
        }else{
            if(dbInfo.getSalesExamine()!=null&&dbInfo.getSalesExamine().equals(TackleInfoService.EXAMINE_PASS)){
                return new BaseResponse(StatusResponse.UPDATE_FAIL, "售后已审核通过,不可做修改！");
            }else{
                if (tackleInfoService.SalesExamine(tackleInfo)) {
                    traceLoggerService.addTraceLogger(userAgent, "售后审核成功【{}】", tackleInfo.toString());
                    return new BaseResponse(StatusResponse.SUCCESS);
                } else {
                    return new BaseResponse(StatusResponse.UPDATE_FAIL);
                }
            }
        }
    }
}
