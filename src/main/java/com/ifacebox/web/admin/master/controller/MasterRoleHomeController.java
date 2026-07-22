package com.ifacebox.web.admin.master.controller;

import com.ifacebox.web.admin.controller.BaseController;
import com.ifacebox.web.admin.master.model.MasterRole;
import com.ifacebox.web.admin.master.service.MasterRoleHomeService;
import com.ifacebox.web.admin.master.service.MasterRoleService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;

@Controller
public class MasterRoleHomeController extends BaseController {
    @Resource
    public MasterRoleService masterRoleService;
    @Resource
    public MasterRoleHomeService masterRoleHomeService;

    @GetMapping("/views/admin/role_home.html")
    public ModelAndView roleOperate(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/master/role_home");
        return modelAndView;
    }

    @PostMapping("/admin/role/home/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody MasterRole masterRole) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterRole oldMasterRole = masterRoleService.queryById(masterRole.getId());
        if (ObjectUtils.isEmpty(oldMasterRole)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "角色不存在！");
        }
        if (masterRoleHomeService.save(masterRole)) {
            traceLoggerService.addTraceLogger(userAgent, "绑定首页成功！【{}】", oldMasterRole.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PostMapping("/admin/role/home/query.json")
    @ResponseBody
    public BaseResponse query(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        return new BaseResponse(StatusResponse.SUCCESS,masterRoleHomeService.getHome(userAgent.getMasterUser().getId()));
    }
}
