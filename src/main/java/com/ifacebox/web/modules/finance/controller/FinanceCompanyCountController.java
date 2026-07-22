package com.ifacebox.web.modules.finance.controller;

import com.ifacebox.web.admin.controller.BaseController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.finance.model.FinanceCountInfo;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfoQuery;
import com.ifacebox.web.modules.finance.service.FinanceCompanyService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class FinanceCompanyCountController extends BaseController {

    @Resource
    public FinanceCompanyService financeCompanyService;

    @GetMapping("/admin/finance/company/count/list.json")
    @ResponseBody
    public ModelResponse<List<FinanceCountInfo>> list(@UserAgentRequest UserAgent userAgent, FinanceRechargeInfoQuery financeRechargeInfoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeCompanyService.countGroupByOrderCompany(financeRechargeInfoQuery),financeCompanyService.queryGroupByOrderCompany(financeRechargeInfoQuery));
    }
}