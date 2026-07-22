package com.ifacebox.web.modules.finance.controller;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.graphbuilder.curve.NURBSpline;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfo;
import com.ifacebox.web.modules.finance.model.FinanceWithdrawalApplication;
import com.ifacebox.web.modules.finance.model.FinanceWithdrawalApplicationQuery;
import com.ifacebox.web.modules.finance.service.FinanceRechargeInfoService;
import com.ifacebox.web.modules.finance.service.FinanceWithdrawalApplicationService;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class FinanceWithdrawalApplicationController extends BaseBodyController {

    @Resource
    private FinanceWithdrawalApplicationService financeWithdrawalApplicationService;

    @Resource
    private FinanceRechargeInfoService financeRechargeInfoService;


    @GetMapping("/admin/finance/withdrawal/list.json")
    @ResponseBody
    public ModelResponse<List<FinanceWithdrawalApplication>> list(@UserAgentRequest UserAgent userAgent, FinanceWithdrawalApplicationQuery financeWithdrawalApplicationQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeWithdrawalApplicationService.total(userAgent.getMasterUser(), financeWithdrawalApplicationQuery), financeWithdrawalApplicationService.query(userAgent.getMasterUser(), financeWithdrawalApplicationQuery));
    }

    @PostMapping("/admin/finance/withdrawal/withdrawal.json")
    @ResponseBody
    public BaseResponse refund(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceRechargeInfo financeRechargeInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //根据用户id查询
        FinanceRechargeInfo info = financeRechargeInfoService.queryInfoByUserId(Integer.toString(userAgent.getMasterUser().getId()));
        if (ObjectUtil.isEmpty(info)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "无可提现金额!");
        }
        if (ObjectUtil.isNotEmpty(info.getBonusAmount())
                && NumberUtil.toBigDecimal(info.getBonusAmount()).compareTo(NumberUtil.toBigDecimal("0")) <= 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "无可提现金额!");
        }
        if (ObjectUtil.isEmpty(financeRechargeInfo.getTotalAmount())
                && NumberUtil.toBigDecimal(financeRechargeInfo.getTotalBalance()).compareTo(NumberUtil.toBigDecimal("0"))< 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "提现金额不可为0!");
        }
        if (NumberUtil.toBigDecimal(info.getBonusAmount()).compareTo(NumberUtil.toBigDecimal(financeRechargeInfo.getTotalAmount())) <= -1) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "提现金额不可大于佣金收入!");
        }

        Boolean isSuccess = financeWithdrawalApplicationService.save(StrUtil.toString(userAgent.getMasterUser().getId()),userAgent.getMasterUser().getUsername(),financeRechargeInfo);
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @PostMapping("/admin/finance/withdrawal/cancel.json")
    @ResponseBody
    public BaseResponse cancelWithdrawal(@UserAgentRequest UserAgent userAgent, String id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }

        if (!userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_COMMON.getType())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "只有渠道代理类型用户才可进行撤销操作!");
        }

        FinanceWithdrawalApplication financeWithdrawalApplication = financeWithdrawalApplicationService.queryById(id);
        if (ObjectUtil.isEmpty(financeWithdrawalApplication)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "撤销记录不存在!");
        }
        if("0".equals(financeWithdrawalApplication.getStatus())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "该记录已撤销不可重复撤销!");
        }
        if(!"0".equals(financeWithdrawalApplication.getSellStatus())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "该记录已经被审核,不可进行撤销!");
        }
        Boolean isSuccess = financeWithdrawalApplicationService.cancelWithdrawalBonusAmount(StrUtil.toString(userAgent.getMasterUser().getId()), id,financeWithdrawalApplication.getBonusAmount());

        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @PostMapping("/admin/finance/withdrawal/saveSellVerify.json")
    @ResponseBody
    public BaseResponse saveSellVerify(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceWithdrawalApplication financeWithdrawalApplication) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        FinanceWithdrawalApplication financeWithdrawalApplication1 = financeWithdrawalApplicationService.queryById(financeWithdrawalApplication.getId());
        if (ObjectUtil.isEmpty(financeWithdrawalApplication1)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "记录不存在！");
        }
        Boolean isSuccess = financeWithdrawalApplicationService.saveSellVerify(financeWithdrawalApplication);
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @PostMapping("/admin/finance/withdrawal/savePayVerify.json")
    @ResponseBody
    public BaseResponse savePayVerify(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceWithdrawalApplication financeWithdrawalApplication) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        FinanceWithdrawalApplication financeWithdrawalApplication1 = financeWithdrawalApplicationService.queryById(financeWithdrawalApplication.getId());
        if (ObjectUtil.isEmpty(financeWithdrawalApplication1)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "记录不存在！");
        }
        if (StrUtil.isNotEmpty(financeWithdrawalApplication1.getSellStatus()) && !financeWithdrawalApplication1.getSellStatus().equals("1")) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "销售还未进行审核或已拒绝");
        }
        if(StrUtil.isNotEmpty(financeWithdrawalApplication1.getPayStatus())&&"1".equals(financeWithdrawalApplication1.getPayStatus())){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"已支付,不可再进行编辑");
        }
        financeWithdrawalApplication.setUserId(financeWithdrawalApplication1.getUserId());
        financeWithdrawalApplication.setBonusAmount(financeWithdrawalApplication1.getBonusAmount());
        Boolean isSuccess = financeWithdrawalApplicationService.savePayVerify(financeWithdrawalApplication);
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }
}
