package com.ifacebox.web.modules.finance.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.ifacebox.web.admin.controller.BaseController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.finance.model.*;
import com.ifacebox.web.modules.finance.service.FinanceApplyBillService;
import com.ifacebox.web.modules.finance.service.FinanceBillOrderService;
import com.ifacebox.web.modules.finance.service.FinanceInfoManagerService;
import com.ifacebox.web.modules.finance.service.FinanceRechargeDetailInfoService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.io.FileOutputStream;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class FinanceApplyBillController extends BaseController {

    @Resource
    private FinanceApplyBillService financeApplyBillService;

    @Resource
    private FinanceInfoManagerService financeInfoManagerService;

    @Resource
    private FinanceBillOrderService financeBillOrderService;

    @Resource
    private FinanceRechargeDetailInfoService financeRechargeDetailInfoService;

    @Resource
    public OsConfig config;



    @GetMapping("/admin/finance/apply/bill/list.json")
    @ResponseBody
    public ModelResponse<List<FinanceApplyBill>> queryAllList(@UserAgentRequest UserAgent userAgent, FinanceApplyBillQuery financeApplyBillQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeApplyBillService.countAll(userAgent.getMasterUser(),financeApplyBillQuery), financeApplyBillService.queryAll(userAgent.getMasterUser(),financeApplyBillQuery));
    }

    /**
     * 保存财务信息
     *
     * @param userAgent
     * @return
     */
    @PostMapping("/admin/finance/apply/bill/apply.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated FinanceApplyBill financeApplyBill) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (StrUtil.isEmpty(financeApplyBill.getBillAmount())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "发票金额不可为空!");
        }
        if (ObjectUtil.isEmpty(financeApplyBill.getOrderIds())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单号不可为空!");
        }

        FinanceInfoManager financeInfoManager=financeInfoManagerService.queryByUserId(Integer.toString(userAgent.getMasterUser().getId()));
        if(ObjectUtil.isEmpty(financeInfoManager)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "发票信息不可为空!");
        }
        if(StrUtil.isEmpty(financeInfoManager.getBillBankNo())||StrUtil.isEmpty(financeInfoManager.getCompanyAddr())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "发票信息不可为空!");
        }

        String orderIds=financeApplyBill.getOrderIds().stream().collect(Collectors.joining(","));

        List<FinanceRechargeDetailInfo> detailInfos=financeRechargeDetailInfoService.queryByOrderIds(orderIds);
        if(ObjectUtil.isEmpty(detailInfos)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单信息不存在");
        }
        for(FinanceRechargeDetailInfo financeRechargeDetailInfo:detailInfos){
            if(!financeRechargeDetailInfo.getUserId().equals(StrUtil.toString(userAgent.getMasterUser().getId()))){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "只可对自己账户消耗记录进行开票！");
            }
        }
        financeApplyBill.setUserId(StrUtil.toString(userAgent.getMasterUser().getId()));
        //查询是否已经申请过开票；
        Integer orderNumbers=financeBillOrderService.queryByOrderId(orderIds);
        if(orderNumbers>0){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单已申请过开票!");
        }
        financeApplyBillService.save(financeApplyBill,financeInfoManager);

        return new BaseResponse(StatusResponse.SUCCESS);
    }


    @PostMapping ("/admin/finance/apply/bill/down.json")
    @ResponseBody
    public BaseResponse down( @UserAgentRequest UserAgent userAgent, FinanceApplyBillQuery financeApplyBillQuery){
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        String fileName = "开票记录-"+ BaseUtils.getUUID()+".xlsx";
        try {
            if (!permissionManager.hasPermission(userAgent)) {
                return new ModelResponse<>(StatusResponse.LOGOUT);
            }
            String floder = config.rootPath + config.reportPath;
            BaseUtils.createFolder(floder);
            String filePath = floder + fileName;
            List<FinanceAppBillExcel> data = financeApplyBillService.queryAllExcel(userAgent.getMasterUser(),financeApplyBillQuery);
            ExportParams exportParams = new ExportParams("开票记录", "分配统计");
            //参数1：表格参数  参数2：实体类  参数3：数据
            Workbook sheets = ExcelExportUtil.exportExcel(exportParams, FinanceAppBillExcel.class, data);
            FileOutputStream fos = new FileOutputStream(filePath);
            sheets.write(fos);
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }

    @GetMapping("/admin/finance/apply/bill/detail_list.json")
    @ResponseBody
    public ModelResponse<List<FinanceRechargeDetailInfoExcel>> queryDetailList(@UserAgentRequest UserAgent userAgent, FinanceApplyBillQuery financeApplyBillQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeApplyBillService.countFinanceDetail(financeApplyBillQuery), financeApplyBillService.queryFinanceDetail(financeApplyBillQuery));
    }


}
