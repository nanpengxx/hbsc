package com.ifacebox.web.modules.finance.controller;

import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.finance.model.FinanceInfoManager;
import com.ifacebox.web.modules.finance.model.FinanceInfoQuery;
import com.ifacebox.web.modules.finance.service.FinanceInfoManagerService;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class FinanceInfoController extends BaseBodyController {

    @Resource
    private FinanceInfoManagerService financeInfoManagerService;

    /**
     * 财务列表信息
     *
     * @param userAgent
     * @param financeInfoQuery
     * @return
     */
    @GetMapping("/admin/finance/list.json")
    @ResponseBody
    public ModelResponse<List<FinanceInfoManager>> list(@UserAgentRequest UserAgent userAgent, FinanceInfoQuery financeInfoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeInfoManagerService.total(userAgent.getMasterUser(), financeInfoQuery), financeInfoManagerService.query(userAgent.getMasterUser(), financeInfoQuery));
    }

    /**
     * 查询三川财务信息；
     * 三川财务信息的type为sc
     *
     * @param userAgent
     * @return
     */
    @GetMapping("/admin/finance/queryByType.json")
    @ResponseBody
    public ModelResponse<FinanceInfoManager> queryByType(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeInfoManagerService.queryByType());
    }

    /**
     * 根据用户ID查询信息
     *
     * @param userAgent
     * @return
     */
    @GetMapping("/admin/finance/queryByUserId.json")
    @ResponseBody
    public ModelResponse<FinanceInfoManager> queryByUserId(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())) {
            return new ModelResponse<>(StatusResponse.SUCCESS, financeInfoManagerService.queryByType());
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeInfoManagerService.queryByUserId(Integer.toString(userAgent.getMasterUser().getId())));
    }

    @GetMapping("/admin/finance/queryInfoByUserId.json")
    @ResponseBody
    public ModelResponse<FinanceInfoManager> queryInfoByUserId(@UserAgentRequest UserAgent userAgent,String userId) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())) {
            return new ModelResponse<>(StatusResponse.SUCCESS, financeInfoManagerService.queryByType());
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeInfoManagerService.queryByUserId(userId));
    }

    /**
     * 保存财务信息
     *
     * @param userAgent
     * @param financeInfoManager
     * @return
     */
    @PostMapping("/admin/finance/saveFinance.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceInfoManager financeInfoManager) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        financeInfoManager.setUserId(Integer.toString(userAgent.getMasterUser().getId()));
        String defaultType = "";
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())) {
            defaultType = "sc";
        }
        financeInfoManager.setType(defaultType);
        boolean isSuccess = financeInfoManagerService.editFinance(financeInfoManager) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    /**
     * 保存发票信息
     *
     * @param userAgent
     * @param financeInfoManager
     * @return
     */
    @PostMapping("/admin/finance/saveBill.json")
    @ResponseBody
    public BaseResponse saveBill(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceInfoManager financeInfoManager) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        financeInfoManager.setUserId(Integer.toString(userAgent.getMasterUser().getId()));
        String defaultType = "";
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())) {
            defaultType = "sc";
        }
        financeInfoManager.setType(defaultType);
        boolean isSuccess = financeInfoManagerService.editBill(financeInfoManager) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    /**
     * 添加发票邮寄地址
     *
     * @param userAgent
     * @param financeInfoManager
     * @return
     */
    @PostMapping("/admin/finance/savePostal.json")
    @ResponseBody
    public BaseResponse savePostal(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceInfoManager financeInfoManager) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        financeInfoManager.setUserId(Integer.toString(userAgent.getMasterUser().getId()));
        String defaultType = "";
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())) {
            defaultType = "sc";
        }
        financeInfoManager.setType(defaultType);
        boolean isSuccess = financeInfoManagerService.editPostal(financeInfoManager) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @DeleteMapping("/admin/finance/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, FinanceInfoManager financeInfoManager) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        boolean isSuccess = financeInfoManagerService.delete(financeInfoManager.getId()+"") > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.DELETE_FAIL);
    }

    @GetMapping("/admin/finance/apply.json")
    @ResponseBody
    public ModelResponse<List<FinanceInfoManager>> applyList(@UserAgentRequest UserAgent userAgent, FinanceInfoQuery financeInfoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        financeInfoQuery.setUserId(userAgent.getMasterUser().getId());
        return new ModelResponse<>(StatusResponse.SUCCESS, financeInfoManagerService.applyTotal(userAgent.getMasterUser(), financeInfoQuery), financeInfoManagerService.applyQuery(userAgent.getMasterUser(), financeInfoQuery));
    }

    @GetMapping("/admin/finance/apply_all.json")
    @ResponseBody
    public ModelResponse<List<FinanceInfoManager>> allApplyList(@UserAgentRequest UserAgent userAgent, FinanceInfoQuery financeInfoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //判断用户类型, 财务可以看到销售审核通过的所以记录
        //销售可以看到自己创建账户的申请记录
        if(MasterUserTypeEnum.TYPE_FINANCE.getType().equals(userAgent.getMasterUser().getType())){
            financeInfoQuery.setSalespersonStatus(1);
        }else{
            financeInfoQuery.setCreateUser(userAgent.getMasterUser().getUsername());
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeInfoManagerService.applyTotal(userAgent.getMasterUser(), financeInfoQuery), financeInfoManagerService.applyQuery(userAgent.getMasterUser(), financeInfoQuery));
    }

    @PostMapping("/admin/finance/apply/examine.json")
    @ResponseBody
    public BaseResponse examine(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceInfoManager examineInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //查询要审核的申请
        FinanceInfoManager apply = financeInfoManagerService.getApplyById(examineInfo.getId());
        if (ObjectUtils.isEmpty(apply)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "充值申请不存在！");
        }
        if (apply.getExamineStatus()==1) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "财务已审核通过，不可变更状态！");
        }
        //判断用户类型, 财务可以看到销售审核通过的所以记录
        //销售可以看到自己创建账户的申请记录
        if(MasterUserTypeEnum.TYPE_FINANCE.getType().equals(userAgent.getMasterUser().getType())){
            if (financeInfoManagerService.applyExamine(userAgent.getMasterUser(),examineInfo,apply)){
                return new BaseResponse(StatusResponse.SUCCESS, "审核成功！");
            }else{
                return new BaseResponse(StatusResponse.UPDATE_FAIL);
            }
        }else{
            if (financeInfoManagerService.salespersonExamine(userAgent.getMasterUser().getUsername(),examineInfo)){
                return new BaseResponse(StatusResponse.SUCCESS, "审核成功！");
            }else{
                return new BaseResponse(StatusResponse.UPDATE_FAIL);
            }
        }
    }
}
