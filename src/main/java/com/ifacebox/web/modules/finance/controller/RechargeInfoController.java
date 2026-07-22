package com.ifacebox.web.modules.finance.controller;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.common.utils.JsonUtils;
import com.ifacebox.web.modules.finance.model.*;
import com.ifacebox.web.modules.finance.service.FinanceInfoManagerService;
import com.ifacebox.web.modules.finance.service.FinanceRechargeInfoService;
import org.springframework.data.relational.core.sql.In;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * 充值服务
 */
@Controller
public class RechargeInfoController extends BaseBodyController {

    //单笔最大5000万
    private final String MAX_AMOUNT="50000000";

    //默认状态
    private final String DEFAULT_OVER_OVERDRAFT="0";

    //申请
    private final String OVERDRAFT_TYPE_APPLY="1";

    //审核
    private final String OVERDRAFT_TYPE_VERIFY="2";

    @Resource
    private FinanceRechargeInfoService financeRechargeInfoService;

    @Resource
    private FinanceInfoManagerService financeInfoManagerService;


    @GetMapping("/admin/finance/recharge/list.json")
    @ResponseBody
    public ModelResponse<List<FinanceRechargeInfo>> list(@UserAgentRequest UserAgent userAgent, FinanceRechargeInfoQuery financeRechargeInfoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }

        return new ModelResponse<>(StatusResponse.SUCCESS, financeRechargeInfoService.total(userAgent.getMasterUser(), financeRechargeInfoQuery), financeRechargeInfoService.query(userAgent.getMasterUser(), financeRechargeInfoQuery));
    }

    @GetMapping("/admin/finance/recharge/queryByUserId.json")
    @ResponseBody
    public ModelResponse<FinanceRechargeInfo> queryByUserId(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeRechargeInfoService.queryInfoByUserId(Integer.toString(userAgent.getMasterUser().getId())));
    }


    /**
     * 充值功能调整
     *
     * @param userAgent
     * @param financeRechargeInfo
     * @return
     */
    @PostMapping("/admin/finance/recharge/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceRechargeInfo financeRechargeInfo) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterUser mu = masterUserService.queryById(Integer.parseInt(financeRechargeInfo.getUserId()));

        if (ObjectUtil.isEmpty(mu)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "充值用户不存在!");
        }
        //用户不是财务，提示无权限
        //销售代理和财务角色才可以进行充值
        if (!(userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())
                || userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_AGENT.getType()))
                || userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_COMMON.getType())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "无充值权限!");
        }
        //被充值账户是管理员；则提示不可给管理员充值!
        if (mu.getUsername().equals(MasterUserService.ADMIN_NAME)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "不可给管理员进行充值!");
        }
        //不可给自己充值
        if (StrUtil.toString(userAgent.getMasterUser().getId()).equals(financeRechargeInfo.getUserId())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "不可给自己充值!");
        }

        FinanceInfoManager financeInfoManager=financeInfoManagerService.queryByUserId(financeRechargeInfo.getUserId());
        if(ObjectUtil.isEmpty(financeInfoManager)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "被充值账户需要先填写财务信息!");
        }else{
            if(StrUtil.isEmpty(financeInfoManager.getBankName())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "被充值账户需要先填写财务信息!");
            }
        }

        //被充值账户不是广告主；给予只可给广告主进行充值
        //被充值账户可以给
        if (!(mu.getType().equals(MasterUserTypeEnum.TYPE_AD.getType())
                || mu.getType().equals(MasterUserTypeEnum.TYPE_SELL_AGENT.getType()))
                || mu.getType().equals(MasterUserTypeEnum.TYPE_SELL_COMMON.getType())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "只可给广告主/销售代理/销售进行充值!");
        }
        if (NumberUtil.toBigDecimal(financeRechargeInfo.getTotalAmount()).compareTo(NumberUtil.toBigDecimal("50000000"))>0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "单笔充值最大不可超过5000万");
        }
        if (NumberUtil.toBigDecimal(financeRechargeInfo.getTotalAmount()).compareTo(NumberUtil.toBigDecimal("0"))<=0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "充值不可为0");
        }
        //如果是代理用户，则查询代理的账户金额是否大于充值金额
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_AGENT.getType())) {
            FinanceRechargeInfo info = financeRechargeInfoService.queryInfoByUserId(StrUtil.toString(userAgent.getMasterUser().getId()));
            if (ObjectUtil.isEmpty(info)) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "代理账户无可用金额！");
            }
            //代理用户允许透支
            if(StrUtil.equals(info.getOverdraftStatus(), OverdraftStatusEnum.ALLOW_OVERDRAFT.getOverdraftStatus())
               &&StrUtil.equals(info.getOverdraftVerifyStatus(),"1")){
                //计算授信额度金额
                String creditAmount=NumberUtil.add(info.getCreditAmount(),info.getUsedCreditAmount()).toPlainString();
                //计算余额和充值额度的差额
                String balanceAmount=NumberUtil.sub(info.getTotalBalance(),financeRechargeInfo.getTotalAmount()).toPlainString();
                //计算差额和已授权的额度即总使用授信额度
                balanceAmount=NumberUtil.add(creditAmount,balanceAmount).toPlainString();
                //如果使用授信额度小于透支额度，允许进行透支
                if(NumberUtil.add(balanceAmount,info.getOverdraftAmount()).compareTo(NumberUtil.toBigDecimal("0"))<0){
                    return new BaseResponse(StatusResponse.SAVE_FAIL, "透支额度不足！");
                }
            }else{
                //可用充值金额为：账户额度-授信额度+使用额度
                String remainAmount1 = NumberUtil.add(info.getTotalBalance() + "", info.getCreditAmount()).toString();
                String remainAmount = NumberUtil.add(remainAmount1, info.getUsedCreditAmount()).toString();

                //账户余额小于充值金额
                if (NumberUtil.toBigDecimal(remainAmount).compareTo(NumberUtil.toBigDecimal(financeRechargeInfo.getTotalAmount())) <= -1) {
                    return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足！");
                }
            }
        }

        //充值;被充值账户金额增加；
        if (StringUtils.isEmpty(financeRechargeInfo.getType()) || financeRechargeInfo.getType().equals("0")) {
            //代理角色
            if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_AGENT.getType())
                    || userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_COMMON.getType())) {
                boolean isSuccess = financeRechargeInfoService.agentAdd(userAgent.getMasterUser(), financeRechargeInfo) > 0;
                if (isSuccess) {
                    return new BaseResponse(StatusResponse.SUCCESS);
                }
            }
            //财务角色
            if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())) {
                boolean isSuccess = financeRechargeInfoService.add(userAgent.getMasterUser(), financeRechargeInfo) > 0;
                if (isSuccess) {
                    traceLoggerService.addTraceLogger(userAgent, "用户充值成功！充值用户【{}】,充值金额【{}】元", mu.getUsername(), financeRechargeInfo.getTotalAmount() + "");
                    return new BaseResponse(StatusResponse.SUCCESS);
                }
            }
        }
        //退款
        if (financeRechargeInfo.getType().equals("1")) {

            FinanceRechargeInfo info = financeRechargeInfoService.queryInfoByUserId(financeRechargeInfo.getUserId());
            if (ObjectUtils.isEmpty(info)) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
            }
            //退款金额大于余额
            if (NumberUtil.toBigDecimal(info.getTotalBalance()).compareTo(NumberUtil.toBigDecimal(financeRechargeInfo.getTotalAmount())) < 0) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
            }
            boolean isSuccess = financeRechargeInfoService.deduce(financeRechargeInfo) > 0;
            if (isSuccess) {
                return new BaseResponse(StatusResponse.SUCCESS);
            }
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @PostMapping("/admin/finance/recharge/refund.json")
    @ResponseBody
    public BaseResponse refund(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceRechargeInfo financeRechargeInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        financeRechargeInfo.setUserId(Integer.toString(userAgent.getMasterUser().getId()));
        FinanceRechargeInfo info = financeRechargeInfoService.queryInfoByUserId(Integer.toString(userAgent.getMasterUser().getId()));
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }
        //账户可以资金为空,且授信额度为空，则提示账户余额不足
        if (NumberUtil.toBigDecimal(info.getTotalBalance()).compareTo(NumberUtil.toBigDecimal("0")) <= 0
                && NumberUtil.toBigDecimal(info.getCreditAmount()).compareTo(NumberUtil.toBigDecimal("0")) <= 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }
        //解冻金额不为空
        if (NumberUtil.toBigDecimal(info.getFrozenAmount()).compareTo(NumberUtil.toBigDecimal("0")) > 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "您有一笔申请退款待处理!");
        }
        //整体申请逻辑，先从余额中进行扣款，然后再从授信额度进行扣款；
        //每次申请退款只能从余额或者授信额度进行扣款；
        //账户余额不为空，则直接从余额中进行扣款
        if (NumberUtil.isGreater(NumberUtil.toBigDecimal(info.getTotalBalance()),NumberUtil.toBigDecimal("0"))) {
            //如果是一级代理,退款时需要判断余额和授信额度之后的钱是否大于退款金额
            if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_AGENT.getType())) {
                String remainAmount1=NumberUtil.add(info.getTotalBalance() ,info.getCreditAmount()).toString();
                String remainAmount=NumberUtil.add(remainAmount1,info.getUsedCreditAmount()).toString();
                if (NumberUtil.toBigDecimal(NumberUtil.toBigDecimal(remainAmount)).compareTo(NumberUtil.toBigDecimal(financeRechargeInfo.getTotalAmount())) < 0) {
                    return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
                }
            }
            //退款金额大于余额
            if (NumberUtil.toBigDecimal(info.getTotalBalance()).compareTo(NumberUtil.toBigDecimal(financeRechargeInfo.getTotalAmount())) < 0) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
            }
            //设置冻结类型为余额冻结
            financeRechargeInfo.setFrozenType(FinanceRefundEnum.TOTAL_BAlNCE_TYPE.getFrozenType());
            boolean isSuccess = financeRechargeInfoService.refund(financeRechargeInfo) > 0;
            if (isSuccess) {
                traceLoggerService.addTraceLogger(userAgent, "用户申请退款【{}】,申请金额【{}】元", userAgent.getMasterUser().getUsername(), financeRechargeInfo.getTotalAmount() + "");
                return new BaseResponse(StatusResponse.SUCCESS);
            }
        }
        //账户余额为空，且有授信额度，则直接从授信额度进行扣款
        if (NumberUtil.toBigDecimal(info.getTotalBalance()).compareTo(NumberUtil.toBigDecimal("0"))<=0
                && NumberUtil.toBigDecimal(info.getCreditAmount()).compareTo(NumberUtil.toBigDecimal("0")) > 0) {
            //退款金额大于余额
            if (NumberUtil.toBigDecimal(info.getCreditAmount()).compareTo(NumberUtil.toBigDecimal(financeRechargeInfo.getTotalAmount())) < 0) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
            }
            //设置冻结类型为授信冻结
            financeRechargeInfo.setFrozenType(FinanceRefundEnum.CREDIT_TYPE.getFrozenType());
            boolean isSuccess = financeRechargeInfoService.refundCreditAmount(financeRechargeInfo) > 0;
            if (isSuccess) {
                traceLoggerService.addTraceLogger(userAgent, "用户申请退款【{}】,申请金额【{}】元", userAgent.getMasterUser().getUsername(), financeRechargeInfo.getTotalAmount() + "");
                return new BaseResponse(StatusResponse.SUCCESS);
            }
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    /**
     * 撤销退款申请
     *
     * @param userAgent 用户
     * @return BaseResponse
     */
    @PostMapping("/admin/finance/recharge/cancel.json")
    @ResponseBody
    public BaseResponse cancel(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        FinanceRechargeInfo financeRechargeInfo = new FinanceRechargeInfo();
        financeRechargeInfo.setUserId(Integer.toString(userAgent.getMasterUser().getId()));
        FinanceRechargeInfo info = financeRechargeInfoService.queryInfoByUserId(Integer.toString(userAgent.getMasterUser().getId()));
        if (ObjectUtil.isEmpty(info)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "没有可撤销冻结金额!");
        }
        if (NumberUtil.toBigDecimal(info.getFrozenAmount()).compareTo(NumberUtil.toBigDecimal("0")) > 0) {
            financeRechargeInfo.setFrozenAmount(info.getFrozenAmount());
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "没有可撤销冻结金额!");
        }
        //冻结类型为授信额度，
        if (StrUtil.isNotEmpty(info.getFrozenType())
                && info.getFrozenType().equals(FinanceRefundEnum.CREDIT_TYPE.getFrozenType())) {
            boolean isSuccess = financeRechargeInfoService.cancelCredit(financeRechargeInfo) > 0;
            if (isSuccess) {
                traceLoggerService.addTraceLogger(userAgent, "用户撤销退款【{}】,撤销金额【{}】元", userAgent.getMasterUser().getUsername(), StrUtil.toString(financeRechargeInfo.getFrozenAmount()));
                return new BaseResponse(StatusResponse.SUCCESS);
            }
        }
        //冻结类型为空或者其它则直接把钱退还到余额
        boolean isSuccess = financeRechargeInfoService.cancel(financeRechargeInfo) > 0;
        if (isSuccess) {
            traceLoggerService.addTraceLogger(userAgent, "用户撤销退款【{}】,撤销金额【{}】元", userAgent.getMasterUser().getUsername(), StrUtil.toString(financeRechargeInfo.getFrozenAmount()));
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    /**
     * 退款确认
     *
     * @param userAgent           用户
     * @param financeRechargeInfo 充值
     * @return BaseResponse
     */
    @PostMapping("/admin/finance/recharge/confirmRefund.json")
    @ResponseBody
    public BaseResponse confirmRefund(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceRechargeInfo financeRechargeInfo) {
        if (!permissionManager.hasPermission(userAgent)) {

            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterUser mu = masterUserService.queryById(Integer.parseInt(financeRechargeInfo.getUserId()));
        if (ObjectUtil.isEmpty(mu)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户不存在不可进行退款!");
        }
        if (Integer.toString(userAgent.getMasterUser().getId()).equals(financeRechargeInfo.getUserId())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "不可对自己退款进行确认!");
        }
        //非财务账户和代理账户不可进行操作
        if (!(userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())
                || userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_AGENT.getType()))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "无操作权限");
        }
        FinanceRechargeInfo info = financeRechargeInfoService.queryInfoByUserId(financeRechargeInfo.getUserId());
        financeRechargeInfo.setFrozenAmount(info.getFrozenAmount());
        if (NumberUtil.toBigDecimal(info.getFrozenAmount()).compareTo(NumberUtil.toBigDecimal("0")) <= 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "无可退金额!");
        }
        //冻结金额且操作用户为一级代理
        if(info.getFrozenType().equals(FinanceRefundEnum.TOTAL_BAlNCE_TYPE.getFrozenType())
                &&userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_AGENT.getType())){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"退款金额为账户余额，无操作权限！");
        }
        if(info.getFrozenType().equals(FinanceRefundEnum.CREDIT_TYPE.getFrozenType())
                &&userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"退款金额为授信额度，无操作权限！");
        }
        //财务账户进行退款,退款账户钱减少
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())) {
            boolean isSuccess = financeRechargeInfoService.confirmRefund(userAgent.getMasterUser(), financeRechargeInfo) > 0;
            if (isSuccess) {
                traceLoggerService.addTraceLogger(userAgent, "用户退款成功！退款用户【{}】,退款金额【{}】元", mu.getUsername(), financeRechargeInfo.getFrozenAmount() + "");
                return new BaseResponse(StatusResponse.SUCCESS);
            }
        }

        //非财务角色进行退款
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SELL_AGENT.getType())) {
            //如果是授信额度进行退款;
            if (info.getFrozenType().equals(FinanceRefundEnum.CREDIT_TYPE.getFrozenType())) {
                boolean isSuccess = financeRechargeInfoService.agentConfirmRefund(userAgent.getMasterUser(), financeRechargeInfo, FinanceRefundEnum.CREDIT_TYPE.getFrozenType()) > 0;
                if (isSuccess) {
                    traceLoggerService.addTraceLogger(userAgent, "用户退款成功！退款用户【{}】,退款金额【{}】元", mu.getUsername(), financeRechargeInfo.getFrozenAmount() + "");
                    return new BaseResponse(StatusResponse.SUCCESS);
                }
            } else {
                boolean isSuccess = financeRechargeInfoService.agentConfirmRefund(userAgent.getMasterUser(), financeRechargeInfo, "") > 0;
                if (isSuccess) {
                    traceLoggerService.addTraceLogger(userAgent, "用户退款成功！退款用户【{}】,退款金额【{}】元", mu.getUsername(), financeRechargeInfo.getFrozenAmount() + "");
                    return new BaseResponse(StatusResponse.SUCCESS);
                }
            }
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    /**
     * 透支设置
     *
     * @param userAgent           用户
     * @param financeRechargeInfo 充值
     * @return BaseResponse
     */
    @PostMapping("/admin/finance/recharge/overdraft.json")
    @ResponseBody
    public BaseResponse overdraft(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceRechargeInfo financeRechargeInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterUser mu = masterUserService.queryById(Integer.parseInt(financeRechargeInfo.getUserId()));
        if (ObjectUtil.isEmpty(mu)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户不存在不可进行退款!");
        }
        if (Integer.toString(userAgent.getMasterUser().getId()).equals(financeRechargeInfo.getUserId())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "不可对自己账户进行设置!");
        }
        if(NumberUtil.toBigDecimal(financeRechargeInfo.getOverdraftAmount()).compareTo(NumberUtil.toBigDecimal(MAX_AMOUNT))>0){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "单笔充值金额不可大于"+MAX_AMOUNT+"元");
        }
        if(StrUtil.equals(financeRechargeInfo.getOverdraftStatus(),"1")){
            if(NumberUtil.toBigDecimal(financeRechargeInfo.getOverdraftAmount()).compareTo(NumberUtil.toBigDecimal("0"))==0){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "透支额度不可为0");
            }
        }
        //提交申请时,需要把审核状态设置为默认状态(待审)
        if (StrUtil.equals(financeRechargeInfo.getOverdraftType(),OVERDRAFT_TYPE_APPLY)) {
            financeRechargeInfo.setOverdraftVerifyStatus(DEFAULT_OVER_OVERDRAFT);
        }
        //审核状态时
        if (StrUtil.equals(financeRechargeInfo.getOverdraftType(), OVERDRAFT_TYPE_VERIFY)) {
            boolean success = financeRechargeInfoService.overdraftVerify(financeRechargeInfo);
            if (success) {
                return new BaseResponse(StatusResponse.SUCCESS);
            }
        }
        //ID为空说明还没有创建，需要先创建信息
        if (ObjectUtil.isEmpty(financeRechargeInfo.getId())) {
            boolean success= financeRechargeInfoService.overdraftAdd(financeRechargeInfo);
            if (success) {
                return new BaseResponse(StatusResponse.SUCCESS);
            }
        } else {
            boolean success = financeRechargeInfoService.overdraftSave(financeRechargeInfo);
            if (success) {
                return new BaseResponse(StatusResponse.SUCCESS);
            }
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }
}

