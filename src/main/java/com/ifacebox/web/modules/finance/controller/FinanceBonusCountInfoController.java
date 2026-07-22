package com.ifacebox.web.modules.finance.controller;


import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import com.ifacebox.web.admin.controller.BaseController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.finance.model.*;
import com.ifacebox.web.modules.finance.service.FinanceBonusCountService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.io.FileOutputStream;
import java.util.List;

@Controller
public class FinanceBonusCountInfoController extends BaseController{


    @Resource
    public OsConfig config;

    @Resource
    private FinanceBonusCountService financeBonusCountService;

    @GetMapping("/admin/finance/bonus/count/list.json")
    @ResponseBody
    public ModelResponse<List<FinanceBonusCountInfo>> queryAllList(@UserAgentRequest UserAgent userAgent, FinanceConsumeQueryInfo financeConsumeQueryInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, financeBonusCountService.countAllBonus(userAgent.getMasterUser(),financeConsumeQueryInfo),financeBonusCountService.queryAllBonus(userAgent.getMasterUser(),financeConsumeQueryInfo));
    }
    @PostMapping("/admin/finance/bonus/count/down.json")
    @ResponseBody
    public BaseResponse down(@UserAgentRequest UserAgent userAgent, FinanceConsumeQueryInfo financeConsumeQueryInfo){
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        String fileName = "消费统计-"+ BaseUtils.getUUID()+".xlsx";
        try {
            if (!permissionManager.hasPermission(userAgent)) {
                return new ModelResponse<>(StatusResponse.LOGOUT);
            }
            String floder = config.rootPath + config.reportPath;
            BaseUtils.createFolder(floder);
            String filePath = floder + fileName;
            List<FinanceBonusCountExcelInfo> data = financeBonusCountService.queryAllBonusExcel(userAgent.getMasterUser(),financeConsumeQueryInfo);
            ExportParams exportParams = new ExportParams("分配统计", "分配统计");
            //参数1：表格参数  参数2：实体类  参数3：数据
            Workbook sheets = ExcelExportUtil.exportExcel(exportParams, FinanceBonusCountExcelInfo.class, data);
            FileOutputStream fos = new FileOutputStream(filePath);
            sheets.write(fos);
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }

}
