package com.ifacebox.web.yitou.finance.controller;

import cn.hutool.core.util.NumberUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.*;
import com.ifacebox.web.modules.finance.service.FinanceRechargeInfoService;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.transaction.bonus.service.OrderBonusInfoService;
import com.ifacebox.web.modules.finance.model.FinanceInfoManager;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfo;
import com.ifacebox.web.yitou.finance.service.FinanceService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

//财务模块
@Controller
public class FinanceController extends BaseBodyController {

    @Resource
    public FinanceService financeService;
    @Resource
    public MasterUserService masterUserService;
    @Resource
    public OrderBonusInfoService orderBonusInfoService;
    @Resource
    public FinanceRechargeInfoService financeRechargeInfoService;

    @PostMapping("/yitou/finance/apply_money.json")
    @ResponseBody
    public BaseResponse yitouApplyMoney(@UserAgentRequest UserAgent userAgent,FinanceInfoManager applyInfo) {
        applyInfo.setUserId(userAgent.getMasterUser().getId()+"");
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if(new BigDecimal(applyInfo.getApplyMoney()).compareTo(new BigDecimal("0"))<=0){
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "申请金额需大于0！");
        }
        if(financeService.saveYiTouApply(applyInfo)){
            return new ModelResponse<>(StatusResponse.SUCCESS);
        }else{
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "充值申请创建失败！请重试！");
        }
    }

    @PostMapping("/finance/apply_money.json")
    @ResponseBody
    public BaseResponse applyMoney(@UserAgentRequest UserAgent userAgent,FinanceInfoManager applyInfo) {
        applyInfo.setUserId(userAgent.getMasterUser().getId()+"");
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if(new BigDecimal(applyInfo.getApplyMoney()).compareTo(new BigDecimal("0"))<=0){
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "申请金额需大于0！");
        }
        if(financeService.saveApply(applyInfo)){
            return new ModelResponse<>(StatusResponse.SUCCESS);
        }else{
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "充值申请创建失败！请重试！");
        }
    }

    @PostMapping("/yitou/finance/apply_update.json")
    @ResponseBody
    public BaseResponse yitouApplyMoneyUpdate(@UserAgentRequest UserAgent userAgent,FinanceInfoManager applyInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        FinanceInfoManager dbInfo = financeService.queryApplyById(applyInfo.getId());
        if (ObjectUtils.isEmpty(dbInfo)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "编辑的申请记录不存在！");
        }
        if(dbInfo.getExamineStatus()==1){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "申请已审核通过，不可编辑！");
        }
        if(financeService.updateApply(applyInfo)){
            return new ModelResponse<>(StatusResponse.SUCCESS);
        }else{
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "充值申请编辑失败！请重试！");
        }
    }

    @PostMapping("/finance/apply_update.json")
    @ResponseBody
    public BaseResponse applyMoneyUpdate(@UserAgentRequest UserAgent userAgent,FinanceInfoManager applyInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        FinanceInfoManager dbInfo = financeService.queryApplyById(applyInfo.getId());
        if (ObjectUtils.isEmpty(dbInfo)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "编辑的申请记录不存在！");
        }
        if(dbInfo.getExamineStatus()==1){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "财务已审核通过，不可编辑！");
        }
        if(dbInfo.getSalespersonStatus()==1){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "销售已审核通过，不可编辑！");
        }
        if(financeService.updateApply(applyInfo)){
            return new ModelResponse<>(StatusResponse.SUCCESS);
        }else{
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "充值申请编辑失败！请重试！");
        }
    }

    @DeleteMapping("/finance/apply/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        FinanceInfoManager applyInfo = financeService.queryApplyById(id);
        if (ObjectUtils.isEmpty(applyInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "删除的申请记录不存在！");
        }
        if(applyInfo.getExamineStatus()==1){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "申请已审核通过，不可删除！");
        }
        if (financeService.deleteApply(id)) {
            traceLoggerService.addTraceLogger(userAgent, "充值申请成功！【{}】", applyInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    //收益car统计
    @PostMapping("/yitou/finance/income/card.json")
    @ResponseBody
    public ModelResponse<FinanceRechargeInfo> incomeCard(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //查询用户邀请的人数，查询邀请消费的好友数，查询总的收益。
        FinanceRechargeInfo info = financeRechargeInfoService.queryInfoByUserId(Integer.toString(userAgent.getMasterUser().getId()));
        if (!ObjectUtils.isEmpty(info)) {
            info.setRegisterNum(masterUserService.queryListByUsername(userAgent.getMasterUser().getUsername()).size());
            info.setIncomeNum(orderBonusInfoService.queryByRootUser(userAgent.getMasterUser().getUsername()).size());
        }
        return new ModelResponse<>(StatusResponse.SUCCESS,info);
    }

    @PostMapping("/yitou/finance/income/list.json")
    @ResponseBody
    public ModelResponse<List<FinanceRechargeInfo>> incomeList(@UserAgentRequest UserAgent userAgent, Pagination pagination) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS,financeService.incomeList(userAgent.getMasterUser(),pagination));
    }

    @PostMapping("/yitou/finance/income/balance.json")
    @ResponseBody
    public BaseResponse balance(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceRechargeInfo financeRechargeInfo) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if(ObjectUtils.isEmpty(financeRechargeInfo.getTotalAmount())
                ||NumberUtil.toBigDecimal(financeRechargeInfo.getTotalAmount()).compareTo(NumberUtil.toBigDecimal("0"))<=0){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "请输入正确金额！");
        }
        FinanceRechargeInfo info = financeRechargeInfoService.queryInfoByUserId(userAgent.getMasterUser().getId()+"");
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }
        if (ObjectUtils.isEmpty(info.getTotalIncome())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }
        //退款金额大于余额
        if (NumberUtil.toBigDecimal(info.getTotalIncome()).compareTo(NumberUtil.toBigDecimal(financeRechargeInfo.getTotalAmount())) < 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }
        boolean isSuccess = financeService.toBalance(userAgent.getMasterUser().getId(),financeRechargeInfo.getTotalAmount());
        if (true) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }
}
