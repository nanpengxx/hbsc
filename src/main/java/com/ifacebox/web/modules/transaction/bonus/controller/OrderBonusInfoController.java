package com.ifacebox.web.modules.transaction.bonus.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.admin.master.model.MasterVerifyTypeEnum;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.transaction.bonus.model.OrderBonusInfo;
import com.ifacebox.web.modules.transaction.bonus.model.OrderBonusInfoQuery;
import com.ifacebox.web.modules.transaction.bonus.service.OrderBonusInfoService;
import com.ifacebox.web.modules.transaction.bonus.service.OrderBonusSellInfoService;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class OrderBonusInfoController extends BaseBodyController {

    @Resource
    private MasterUserService masterUserService;

    @Resource
    private OrderBonusInfoService bonusInfoService;

    @Resource
    private OrderBonusSellInfoService orderBonusSellInfoService;

    @Resource
    private OrderInfoService orderInfoService;

    @GetMapping("/views/transaction/bonus/bonus_list.html")
    public ModelAndView finance(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/bonus/bonus_list.html");
        return modelAndView;
    }


    @GetMapping("/transaction/bonus/list.json")
    @ResponseBody
    public ModelResponse<List<OrderBonusInfo>> list(@UserAgentRequest UserAgent userAgent, OrderBonusInfoQuery orderBonusInfoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, bonusInfoService.total(orderBonusInfoQuery), bonusInfoService.query(orderBonusInfoQuery));
    }

    @PostMapping("/transaction/bonus/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody OrderBonusInfo orderBonusInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //销售管理员用户，无法进行操作
        if(!userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_CHIEF.getType())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "无操作权限");
        }
        MasterUser masterUser = masterUserService.queryByUsername(orderBonusInfo.getChannelAgentUser());
        if (ObjectUtil.isEmpty(masterUser)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "无渠道代理，不可进行分配!");
        }
        if (masterUser.getVerifyId() != MasterVerifyTypeEnum.VERIFY_OK.getType()) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "渠道代理提成系数未审核!");
        }
        if (ObjectUtil.isNotEmpty(orderBonusSellInfoService.queryByOrderIdAndChannelAgentUser(orderBonusInfo.getOrderId(),orderBonusInfo.getChannelAgentUser()))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "该订单已分配！不可重复分配");
        }

        OrderInfo orderInfo=orderInfoService.getOrderById(orderBonusInfo.getOrderId());
        if(ObjectUtil.isEmpty(orderInfo)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单不不存在!");
        }
        //订单状态正常才可进行分润
        if(ObjectUtil.isEmpty(orderInfo.getOrderStatus())||!orderInfo.getOrderStatus().equals(1)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单状态正常才可进行分润!");
        }
        if(StrUtil.isNotEmpty(orderInfo.getEndTime())){
            //订单投放是否结束
            Boolean isOrderOver=DateUtil.compare(DateUtil.parseDate(orderInfo.getEndTime()),DateUtil.parseDate(DateUtil.today()))<0;
            if(!isOrderOver){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "订单结束后才可进行分润!");
            }
        }
        if(NumberUtil.compare(orderBonusInfo.getPayMoney(),orderBonusInfo.getBonus())<0){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "分利金额不可大于订单金额");
        }
        boolean isSuccess = bonusInfoService.updateBonus(userAgent.getMasterUser(),orderBonusInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }
}
