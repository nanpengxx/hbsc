package com.ifacebox.web.modules.transaction.bonus.controller;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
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
public class OrderBonusSellInfoController extends BaseBodyController {

    @Resource
    private MasterUserService masterUserService;

    @Resource
    private OrderBonusSellInfoService orderBonusSellInfoService;

    @GetMapping("/views/transaction/bonus/bonus_sell_list.html")
    public ModelAndView finance(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/bonus/bonus_sell_list.html");
        return modelAndView;
    }


    @GetMapping("/transaction/bonus/sellList.json")
    @ResponseBody
    public ModelResponse<List<OrderBonusInfo>> list(@UserAgentRequest UserAgent userAgent, OrderBonusInfoQuery orderBonusInfoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, orderBonusSellInfoService.total(orderBonusInfoQuery,userAgent.getMasterUser()), orderBonusSellInfoService.query(orderBonusInfoQuery,userAgent.getMasterUser()));
    }

    @PostMapping("/transaction/bonus/sellSave.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody OrderBonusInfo orderBonusInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //非销售用户和销售管理员用户，无法进行操作
        if(userAgent.getMasterUser().getType().intValue()!= MasterUserTypeEnum.TYPE_SELL_AGENT.getType()
                &&userAgent.getMasterUser().getType().intValue()!=MasterUserTypeEnum.TYPE_SELL_COMMON.getType()){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "无操作权限");
        }
        //判断是否有下级用户，没有下级用户不给予提示
        if (StringUtils.isEmpty(orderBonusInfo.getNextUser())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "没有下级用户！");
        }
        MasterUser masterUser = masterUserService.queryByUsername(orderBonusInfo.getNextUser());
        if (ObjectUtil.isEmpty(masterUser)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "顶级销售不存在");
        }
        if (masterUser.getVerifyId() != MasterVerifyTypeEnum.VERIFY_OK.getType()) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "下级用户系数未审核!");
        }
        if(StringUtils.isEmpty(orderBonusInfo.getDistributeBonus())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "分配金额不可为空!");
        }
        if(NumberUtil.compare(orderBonusInfo.getBonus(),orderBonusInfo.getDistributeBonus())<=-1){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "分配金额不可大于分利金额");
        }
        orderBonusInfo.setBonusUser(userAgent.getMasterUser().getUsername());
        boolean isSuccess = orderBonusSellInfoService.updateBonus(orderBonusInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }


}
