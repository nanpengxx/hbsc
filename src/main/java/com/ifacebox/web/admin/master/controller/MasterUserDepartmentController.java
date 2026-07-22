package com.ifacebox.web.admin.master.controller;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.admin.master.model.*;
import com.ifacebox.web.admin.master.service.MasterUserDepartmentService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Controller
public class MasterUserDepartmentController extends BaseBodyController {

    @Resource
    private MasterUserDepartmentService masterUserDepartmentService;

    @GetMapping("/admin/user/department/list.json")
    @ResponseBody
    public ModelResponse<List<MasterUserDepartment>> list(@UserAgentRequest UserAgent userAgent, MasterUserDepartmentQuery masterUserDepartmentQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, masterUserDepartmentService.total(masterUserDepartmentQuery,userAgent.getMasterUser()), masterUserDepartmentService.query(masterUserDepartmentQuery, userAgent.getMasterUser()));
    }

    @PostMapping("/admin/user/department/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated MasterUserDepartment masterUserDepartment) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //销售副总和销售总监可创建部门
        if(!(userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SALES_VP.getType())
                ||userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SALES_DIRECTOR.getType()))){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"无操作权限!");
        }
        masterUserDepartment.setCreateUser(userAgent.getMasterUser().getUsername());
        //查询名称是否已存在
        MasterUserDepartment oldDepartment=masterUserDepartmentService.queryByDepartment(masterUserDepartment.getDepartment());

        if(ObjectUtil.isNotEmpty(oldDepartment)){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"部门名称已存在!");
        }

        if (masterUserDepartmentService.save(masterUserDepartment)) {
            traceLoggerService.addTraceLogger(userAgent, "添加部门成功！【{}】", masterUserDepartment.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PutMapping("/admin/user/department/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated MasterUserDepartment masterUserDepartment) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //销售副总和销售总监可创建部门
        if(!(userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SALES_VP.getType())
                ||userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SALES_DIRECTOR.getType()))){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"无操作权限!");
        }
        //修改时，也不能修改成已存在的名称
        MasterUserDepartment oldDepartment=masterUserDepartmentService.queryByDepartmentAndId(masterUserDepartment.getDepartment(),masterUserDepartment.getId());
        if(ObjectUtil.isNotEmpty(oldDepartment)){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"部门名称已存在!");
        }
        if (masterUserDepartmentService.edit(masterUserDepartment)) {
            traceLoggerService.addTraceLogger(userAgent, "修改部门成功！【{}】", masterUserDepartment.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @DeleteMapping("/admin/user/department/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //销售副总和销售总监可创建部门
        if(!(userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SALES_VP.getType())
                ||userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_SALES_DIRECTOR.getType()))){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"无操作权限!");
        }
        MasterUserDepartment masterUserDepartment=masterUserDepartmentService.queryById(id);

        if(ObjectUtil.isEmpty(masterUserDepartment)){
            return new BaseResponse(StatusResponse.DELETE_FAIL,"部门信息不存在!");
        }

        //查询用户表，部门是否被使用，使用中的部门不可被删除
        Integer departmentNum=masterUserDepartmentService.queryContByDepartmentId(id);
        if(ObjectUtil.isNotEmpty(departmentNum)&&departmentNum>0){
            return new BaseResponse(StatusResponse.DELETE_FAIL,"部门正在被使用,不可被删除！");
        }
        if (masterUserDepartmentService.delete(id)) {
            traceLoggerService.addTraceLogger(userAgent, "删除部门成功！【{}】", masterUserDepartment.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }
    @GetMapping("/admin/user/department/department.json")
    @ResponseBody
    public ModelResponse<List<Map<String, Object>>> status(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS,masterUserDepartmentService.getDepartment(userAgent.getMasterUser()) );
    }

}
