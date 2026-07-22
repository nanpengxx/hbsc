package com.ifacebox.web.modules.invoice.controller;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.invoice.model.AuditStatusEnum;
import com.ifacebox.web.modules.invoice.model.InvoiceApplyInfo;
import com.ifacebox.web.modules.invoice.model.InvoiceApplyInfoQuery;
import com.ifacebox.web.modules.invoice.service.InvoiceApplyInfoService;
import com.ifacebox.web.modules.invoice.service.InvoiceRecordService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 开票申请
 * @Author : zyq
 * @Date: 2024-11-08
 */
@Controller
public class InvoiceApplyInfoController extends BaseBodyController {

    @Resource
    OsConfig osConfig;

    @Resource
    private InvoiceApplyInfoService invoiceApplyInfoService;

    @Resource
    private InvoiceRecordService invoiceRecordService;

    @GetMapping("/admin/invoice/list.json")
    @ResponseBody
    public ModelResponse<List<InvoiceApplyInfo>> list(@UserAgentRequest UserAgent userAgent, InvoiceApplyInfoQuery infoQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, invoiceApplyInfoService.total(userAgent.getMasterUser(),infoQuery), invoiceApplyInfoService.query(userAgent.getMasterUser(),infoQuery));
    }

    @PostMapping("/admin/invoice/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody InvoiceApplyInfo invoiceApplyInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if(NumberUtil.toBigDecimal(invoiceApplyInfo.getInvoiceAmount()).compareTo(NumberUtil.toBigDecimal("0"))<=0){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"开票金额要大于0元!");
        }
        if (invoiceApplyInfoService.save(invoiceApplyInfo,userAgent)) {
            traceLoggerService.addTraceLogger(userAgent, "添加开票申请成功！【{}】", invoiceApplyInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PutMapping("/admin/invoice/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody InvoiceApplyInfo invoiceApplyInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if(NumberUtil.toBigDecimal(invoiceApplyInfo.getInvoiceAmount()).compareTo(NumberUtil.toBigDecimal("0"))<=0){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"开票金额要大于0元!");
        }
        InvoiceApplyInfo applyInfo = invoiceApplyInfoService.queryById(invoiceApplyInfo.getId());
        if (ObjectUtils.isEmpty(applyInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "修改的信息不存在！");
        }
        //审核状态非待审状态不可进行删除
        if(!StrUtil.equals(applyInfo.getAuditStatus(), AuditStatusEnum.PENDING.getAuditStatus())){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "该记录已进行审核，不可进行编辑!");
        }
        if (invoiceApplyInfoService.edit(invoiceApplyInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "编辑开票申请成功！【{}】", applyInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @DeleteMapping("/admin/invoice/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        InvoiceApplyInfo applyInfo = invoiceApplyInfoService.queryById(id);
        if (ObjectUtils.isEmpty(applyInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "删除的信息不存在！");
        }
        //审核状态非待审状态不可进行删除
        if(!StrUtil.equals(applyInfo.getAuditStatus(),AuditStatusEnum.PENDING.getAuditStatus())){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "该记录已进行审核,不可被删除！");
        }
        if (invoiceApplyInfoService.delete(id)) {
            traceLoggerService.addTraceLogger(userAgent, "删除开票申请成功！【{}】", applyInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @PostMapping("/admin/invoice/auditSave.json")
    @ResponseBody
    public BaseResponse auditSave(@UserAgentRequest UserAgent userAgent, @RequestBody InvoiceApplyInfo invoiceApplyInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //查询是否有开票记录
        Long recordNumber=invoiceRecordService.queryByApplyId(invoiceApplyInfo.getId());
        if(recordNumber>0L){
            if(!StrUtil.equals(invoiceApplyInfo.getAuditStatus(),"1")){
                return new BaseResponse(StatusResponse.SAVE_FAIL,"已开具发票，状态不可修改");
            }
        }
        if (invoiceApplyInfoService.auditEdit(invoiceApplyInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "审核开票申请成功！【{}】", invoiceApplyInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PostMapping("/admin/invoice/invoiceStatusSave.json")
    @ResponseBody
    public BaseResponse invoiceStatusSave(@UserAgentRequest UserAgent userAgent, @RequestBody InvoiceApplyInfo invoiceApplyInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //开票状态为成功，发票记录不能为空
        Long recordNumber = invoiceRecordService.queryByApplyId(invoiceApplyInfo.getId());
        if (StrUtil.equals(invoiceApplyInfo.getInvoicingStatus(), "1")) {
            if (recordNumber < 1) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "发票记录未上传，不可修改为[已开票]状态!");
            }
        }

        if (invoiceApplyInfoService.invoicingStatusEdit(invoiceApplyInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "开票状态成功！【{}】", invoiceApplyInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PostMapping ("/admin/invoice/down.json")
    @ResponseBody
    public BaseResponse down( @UserAgentRequest UserAgent userAgent, InvoiceApplyInfoQuery infoQuery){
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        String fileName = "开票申请-"+ BaseUtils.getUUID()+".xlsx";
        try {
            if (!permissionManager.hasPermission(userAgent)) {
                return new ModelResponse<>(StatusResponse.LOGOUT);
            }
            String floder = osConfig.rootPath+osConfig.reportPath;
            BaseUtils.createFolder(floder);
            String filePath = floder+fileName;
            EasyExcel.write(filePath, InvoiceApplyInfo.class).sheet("开票申请").doWrite(invoiceApplyInfoService.query(userAgent.getMasterUser(),infoQuery));
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        traceLoggerService.addTraceLogger(userAgent, "导出开票申请成功！【{}】", fileName);
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }

}
