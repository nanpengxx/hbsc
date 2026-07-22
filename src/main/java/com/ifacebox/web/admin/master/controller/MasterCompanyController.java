package com.ifacebox.web.admin.master.controller;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.controller.BaseController;
import com.ifacebox.web.admin.master.model.MasterCompany;
import com.ifacebox.web.admin.master.model.MasterCompanyQuery;
import com.ifacebox.web.admin.master.service.MasterCompanyService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import com.ifacebox.web.modules.transaction.order.service.PushOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Controller
public class MasterCompanyController extends BaseController {

    @Resource
    private MasterCompanyService masterCompanyService;

    @Resource
    private OrderInfoService orderInfoService;

    @Resource
    private PushOrderService pushOrderService;

    @GetMapping("/admin/user/master/company/list.json")
    @ResponseBody
    public ModelResponse<List<MasterCompany>> list(@UserAgentRequest UserAgent userAgent, MasterCompanyQuery masterCompanyQuery) {
        if (!permissionManager.hasPermission( userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, masterCompanyService.total(masterCompanyQuery), masterCompanyService.query(masterCompanyQuery));
    }

    @PostMapping("/admin/user/company/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated MasterCompany masterCompany) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //查询名称是否已存在
        MasterCompany oldCompany=masterCompanyService.queryByCompany(masterCompany.getCompany());

        if(ObjectUtil.isNotEmpty(oldCompany)){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"公司名称已存在!");
        }
        if (masterCompanyService.save(masterCompany)) {
            traceLoggerService.addTraceLogger(userAgent, "添加公司名称成功！【{}】", masterCompany.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PutMapping("/admin/user/company/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated MasterCompany masterCompany) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //修改时，也不能修改成已存在的名称
        MasterCompany oldCompany=masterCompanyService.queryByCompanyAndId(masterCompany.getCompany(),masterCompany.getId());
        if(ObjectUtil.isNotEmpty(oldCompany)){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"公司名称已存在!");
        }
        if (masterCompanyService.edit(masterCompany)) {
            traceLoggerService.addTraceLogger(userAgent, "修改公司名称成功！【{}】", masterCompany.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @DeleteMapping("/admin/user/company/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam String id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterCompany masterCompany=masterCompanyService.queryById(id);

        if(ObjectUtil.isEmpty(masterCompany)){
            return new BaseResponse(StatusResponse.DELETE_FAIL,"公司信息不存在!");
        }
        //公司是否与订单进行绑定
        Boolean ifUsed=orderInfoService.queryByCompanyId(id)>0;
        if(ifUsed){
             return new BaseResponse(StatusResponse.DELETE_FAIL,"公司已绑定订单,不可被删除!");
        }
        //公司是否与信息流订单进行绑定
        boolean ifPushUsed=pushOrderService.queryByCompanyId(id);
        if(ifPushUsed){
            return new BaseResponse(StatusResponse.DELETE_FAIL,"公司已绑定订单,不可被删除!");
        }
        if (masterCompanyService.delete(id)) {
            traceLoggerService.addTraceLogger(userAgent, "删除公司信息成功！【{}】", masterCompany.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }
    @GetMapping("/admin/user/company/company.json")
    @ResponseBody
    public ModelResponse<List<Map<String, Object>>> companyInfo(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS,masterCompanyService.getCompany(userAgent.getMasterUser()) );
    }
}
