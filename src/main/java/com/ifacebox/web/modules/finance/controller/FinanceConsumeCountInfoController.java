package com.ifacebox.web.modules.finance.controller;

import com.alibaba.excel.EasyExcel;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.finance.model.*;
import com.ifacebox.web.modules.finance.service.FinanceConsumeCountInfoService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class FinanceConsumeCountInfoController extends BaseBodyController {

    @Resource
    public OsConfig config;

    @Resource
    private FinanceConsumeCountInfoService financeConsumeCountInfoService;

    @GetMapping("/admin/finance/consume/count/list.json")
    @ResponseBody
    public ModelResponse<List<FinanceConsumeCountInfo>> queryAllList(@UserAgentRequest UserAgent userAgent, FinanceConsumeQueryInfo financeConsumeQueryInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeConsumeCountInfoService.countAllConsume(userAgent.getMasterUser(),financeConsumeQueryInfo),financeConsumeCountInfoService.queryAllConsume(userAgent.getMasterUser(),financeConsumeQueryInfo));
    }

    @GetMapping("/admin/finance/consume/count/list1.json")
    @ResponseBody
    public ModelResponse<List<FinanceConsumeCountInfo>> queryAllList1(@UserAgentRequest UserAgent userAgent, FinanceConsumeQueryInfo financeConsumeQueryInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeConsumeCountInfoService.countAllConsumeCount(userAgent.getMasterUser(),financeConsumeQueryInfo),financeConsumeCountInfoService.queryAllConsumeCount(userAgent.getMasterUser(),financeConsumeQueryInfo));
    }


    @PostMapping("/admin/finance/consume/count/down.json")
    @ResponseBody
    public BaseResponse down(@UserAgentRequest UserAgent userAgent, FinanceConsumeQueryInfo financeConsumeQueryInfo){
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        String fileName = "消费明细-"+ BaseUtils.getUUID()+".xlsx";
        try {
            if (!permissionManager.hasPermission(userAgent)) {
                return new ModelResponse<>(StatusResponse.LOGOUT);
            }
            String floder = config.rootPath+config.reportPath;
            BaseUtils.createFolder(floder);
            String filePath = floder+fileName;
            EasyExcel.write(filePath, FinanceConsumeCountInfo.class).sheet("消费明细").doWrite(financeConsumeCountInfoService.queryAllConsume(userAgent.getMasterUser(),financeConsumeQueryInfo));
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }

    @PostMapping("/admin/finance/consume/count/down1.json")
    @ResponseBody
    public BaseResponse countDown(@UserAgentRequest UserAgent userAgent, FinanceConsumeQueryInfo financeConsumeQueryInfo){
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        String fileName = "消费统计-"+ BaseUtils.getUUID()+".xlsx";
        try {
            if (!permissionManager.hasPermission(userAgent)) {
                return new ModelResponse<>(StatusResponse.LOGOUT);
            }
            String floder = config.rootPath+config.reportPath;
            BaseUtils.createFolder(floder);
            String filePath = floder+fileName;
            EasyExcel.write(filePath, FinanceConsumeCountInfoCount.class).sheet("消费统计").doWrite(financeConsumeCountInfoService.queryAllConsumeCount(userAgent.getMasterUser(),financeConsumeQueryInfo));
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }

}
