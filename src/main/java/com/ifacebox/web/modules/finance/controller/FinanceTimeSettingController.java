package com.ifacebox.web.modules.finance.controller;

import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.finance.model.FinanceTimeSettingInfo;
import com.ifacebox.web.modules.finance.model.FinanceTimeSettingOrderInfo;
import com.ifacebox.web.modules.finance.service.FinanceTimeSettingService;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author : zyq
 * @Date: 2024-11-25
 */
@Controller
public class FinanceTimeSettingController extends BaseBodyController {

    @Resource
    private FinanceTimeSettingService financeTimeSettingService;

    @PutMapping("/admin/finance/setTime.json")
    @ResponseBody
    public BaseResponse saveBill(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceTimeSettingInfo timeSettingInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        boolean isSuccess = financeTimeSettingService.updateById(timeSettingInfo);
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @GetMapping("/admin/finance/settingTimeOrderInfo.json")
    @ResponseBody
    public ModelResponse<List<FinanceTimeSettingOrderInfo>> list(@UserAgentRequest UserAgent userAgent, FinanceTimeSettingOrderInfo infoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeTimeSettingService.totalOrderInfo(infoQuery), financeTimeSettingService.queryOrderInfo(infoQuery));
    }
}
