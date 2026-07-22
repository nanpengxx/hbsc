package com.ifacebox.web.modules.invoice.controller;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.export.styler.ExcelExportStylerBorderImpl;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.invoice.model.*;
import com.ifacebox.web.modules.invoice.service.InvoiceApplyInfoService;
import com.ifacebox.web.modules.invoice.service.InvoiceRecordService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.resource.utils.FileUtil;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

/**
 * @Author : zyq
 * @Date: 2024-11-11
 */
@Controller
public class InvoiceRecordInfoController extends BaseBodyController {

    @Resource
    OsConfig osConfig;

    @Resource
    private InvoiceRecordService invoiceRecordService;

    @Resource
    private InvoiceApplyInfoService applyInfoService;

    @GetMapping("/invoice/record/list.json")
    @ResponseBody
    public ModelResponse<List<InvoiceRecordInfo>> list(@UserAgentRequest UserAgent userAgent, InvoiceApplyInfoQuery infoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, invoiceRecordService.total(userAgent.getMasterUser(),infoQuery), invoiceRecordService.query(userAgent.getMasterUser(),infoQuery));
    }

    @GetMapping("/invoice/record/recordUploadList.json")
    @ResponseBody
    public ModelResponse<List<InvoiceRecordInfo>> recordUploadList(@UserAgentRequest UserAgent userAgent, InvoiceApplyInfoQuery infoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, invoiceRecordService.totalRecordInfo(infoQuery), invoiceRecordService.queryRecordInfo(infoQuery));
    }

    @PostMapping("/invoice/record/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody InvoiceRecordInfo recordInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if(NumberUtil.toBigDecimal(recordInfo.getActualAmount()).compareTo(NumberUtil.toBigDecimal("0"))<=0){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "发票金额需大于0元!");
        }
        InvoiceApplyInfo applyInfo = applyInfoService.queryById(recordInfo.getApplyId());
        if (ObjectUtil.isEmpty(applyInfo)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "开票信息不存在!");
        }
        if (!StrUtil.equals(applyInfo.getAuditStatus(), "1")) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "只有审核通过才可开具发票!");
        }
        if(StrUtil.isEmpty(recordInfo.getBillPath())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "发票不可为空!");
        }

        if (invoiceRecordService.save(recordInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "添加开票记录成功！【{}】", recordInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PutMapping("/invoice/record/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody InvoiceRecordInfo recordInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if(NumberUtil.toBigDecimal(recordInfo.getActualAmount()).compareTo(NumberUtil.toBigDecimal("0"))<=0){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "发票金额需大于0元!");
        }
        InvoiceRecordInfo info = invoiceRecordService.queryById(recordInfo.getId());
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "修改的记录不存在");
        }
        if(StrUtil.isEmpty(recordInfo.getBillPath())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "发票不可为空!");
        }
        if (invoiceRecordService.edit(recordInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "编辑开票记录成功！【{}】", recordInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @DeleteMapping("/invoice/record/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        InvoiceRecordInfo recordInfo = invoiceRecordService.queryById(id);
        if (ObjectUtils.isEmpty(recordInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "删除的记录不存在");
        }
        if (invoiceRecordService.delete(id)) {
            traceLoggerService.addTraceLogger(userAgent, "删除开票记录成功！【{}】", recordInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @PostMapping(value = "/uploadBill")
    @ResponseBody
    public BaseResponse updateQualification(@UserAgentRequest UserAgent userAgent, @RequestParam MultipartFile file) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        File file1 = FileUtil.upload(file, osConfig.rootPath + osConfig.billPath);
        traceLoggerService.addTraceLogger(userAgent, "上传开票文件成功！【{}】", osConfig.billPath + file1.getName());
        return new BaseResponse(StatusResponse.SUCCESS, osConfig.billPath + file1.getName());
    }

    @PostMapping ("/invoice/record/down.json")
    @ResponseBody
    public BaseResponse down(HttpServletRequest httpRequest, @UserAgentRequest UserAgent userAgent, InvoiceApplyInfoQuery infoQuery){
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        infoQuery.setInvoicingStatus(InvoicingStatusEnum.INVOICED.getInvoicingStatus());
        String fileName = "开票申请-"+ BaseUtils.getUUID()+".xlsx";
        try {
            String floder = osConfig.rootPath+osConfig.reportPath;
            BaseUtils.createFolder(floder);
            String filePath = floder+fileName;

            List<InvoiceApplyInfo> applyInfoList=applyInfoService.query(userAgent.getMasterUser(),infoQuery);
            List<InvoiceApplyExcelInfo> invoiceApplyExcelInfoList=applyInfoService.applyInfo2ExcelInfo(applyInfoList);
            if(ObjectUtil.isNotEmpty(invoiceApplyExcelInfoList)){
                for(InvoiceApplyExcelInfo excelInfo:invoiceApplyExcelInfoList){
                    excelInfo.setDownInfoList(invoiceRecordService.queryListByApplyId(excelInfo.getId()));
                }
            }
            ExportParams exportParams = new ExportParams("开票记录", "开票记录");
            //参数1：表格参数  参数2：实体类  参数3：数据
            Workbook sheets = ExcelExportUtil.exportExcel(exportParams, InvoiceApplyExcelInfo.class, invoiceApplyExcelInfoList);
            FileOutputStream fos = new FileOutputStream(filePath);
            sheets.write(fos);
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        traceLoggerService.addTraceLogger(userAgent, "下载开票记录成功！【{}】",fileName);
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }
}
