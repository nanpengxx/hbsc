package com.ifacebox.web.modules.finance.controller;

import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.finance.model.FinanceCountInfo;
import com.ifacebox.web.modules.finance.model.FinanceInfoManager;
import com.ifacebox.web.modules.finance.model.FinanceInfoQuery;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfoQuery;
import com.ifacebox.web.modules.finance.service.FinanceCountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.List;

/**
 * 财务统计功能
 */
@Controller
public class FinanceCountController extends BaseBodyController {


    @Resource
    private FinanceCountService financeCountService;

    @GetMapping("/admin/finance/finance/count/list.json")
    @ResponseBody
    public ModelResponse<List<FinanceCountInfo>> list(@UserAgentRequest UserAgent userAgent, FinanceRechargeInfoQuery financeRechargeInfoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if(financeRechargeInfoQuery.getType().equals("sc")){
            return new ModelResponse<>(StatusResponse.SUCCESS, financeCountService.countByFinanceType(financeRechargeInfoQuery),financeCountService.formatterFinance(financeCountService.queryByFinanceType(),financeCountService.queryAllByFinanceType(financeRechargeInfoQuery)));
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeCountService.count(financeRechargeInfoQuery),financeCountService.formatter(financeCountService.query(),financeCountService.queryAll(financeRechargeInfoQuery)));
    }

    @GetMapping("/admin/finance/finance/count/queryAll.json")
    @ResponseBody
    public ModelResponse<List<FinanceCountInfo>> queryAllList(@UserAgentRequest UserAgent userAgent, FinanceRechargeInfoQuery financeRechargeInfoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);

        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeCountService.countAllGroupByUserId(financeRechargeInfoQuery),financeCountService.queryAllGroupByUserId(financeRechargeInfoQuery));
    }

}
