package com.ifacebox.web.modules.finance.controller;

import cn.hutool.core.lang.UUID;
import cn.hutool.poi.excel.ExcelUtil;
import com.alibaba.excel.EasyExcel;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.finance.model.FinanceRechargeDetailInfo;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfoQuery;
import com.ifacebox.web.modules.finance.service.FinanceRechargeDetailInfoService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.util.List;

@Controller
public class RechargeDetailController extends BaseBodyController {

    @Resource
    private FinanceRechargeDetailInfoService detailInfoService;

    @Resource
    public OsConfig config;

    @GetMapping("/admin/finance/recharge/detail/list.json")
    @ResponseBody
    public ModelResponse<List<FinanceRechargeDetailInfo>> list(@UserAgentRequest UserAgent userAgent, FinanceRechargeInfoQuery financeRechargeInfoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //如果是易投用户，只查看自己流水
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_YITOU.getType())){
            financeRechargeInfoQuery.setUserName(userAgent.getMasterUser().getUsername());
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, detailInfoService.total(userAgent.getMasterUser(),financeRechargeInfoQuery), detailInfoService.query(userAgent.getMasterUser(),financeRechargeInfoQuery));
    }
    @GetMapping("/admin/finance/recharge/detail/bill_list.json")
    @ResponseBody
    public ModelResponse<List<FinanceRechargeDetailInfo>> billList(@UserAgentRequest UserAgent userAgent, FinanceRechargeInfoQuery financeRechargeInfoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //如果是易投用户，只查看自己流水
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_YITOU.getType())){
            financeRechargeInfoQuery.setUserName(userAgent.getMasterUser().getUsername());
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, detailInfoService.totalRechargeBill(userAgent.getMasterUser(),financeRechargeInfoQuery), detailInfoService.queryRechargeBill(userAgent.getMasterUser(),financeRechargeInfoQuery));
    }

    @GetMapping("/admin/finance/recharge/detail/download")
    public void download(HttpServletResponse response, @UserAgentRequest UserAgent userAgent, FinanceRechargeInfoQuery financeRechargeInfoQuery)  {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("交易明细", "UTF-8").replaceAll("\\+", "%20")+ UUID.fastUUID();
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            List<FinanceRechargeDetailInfo> list=detailInfoService.query(userAgent.getMasterUser(),financeRechargeInfoQuery);
            EasyExcel.write(response.getOutputStream(), FinanceRechargeDetailInfo.class).sheet("模板").doWrite(list);
        }catch (Exception e){

            e.printStackTrace();
        }
    }

    @PostMapping ("/admin/finance/recharge/detail/down.json")
    @ResponseBody
    public BaseResponse down( @UserAgentRequest UserAgent userAgent, FinanceRechargeInfoQuery financeRechargeInfoQuery){
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        String fileName = "交易明细-"+ BaseUtils.getUUID()+".xlsx";
        try {
            if (!permissionManager.hasPermission(userAgent)) {
                return new ModelResponse<>(StatusResponse.LOGOUT);
            }
            String floder = config.rootPath+config.reportPath;
            BaseUtils.createFolder(floder);
            String filePath = floder+fileName;
            EasyExcel.write(filePath, FinanceRechargeDetailInfo.class).sheet("交易明细").doWrite(detailInfoService.query(userAgent.getMasterUser(),financeRechargeInfoQuery));
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }


}