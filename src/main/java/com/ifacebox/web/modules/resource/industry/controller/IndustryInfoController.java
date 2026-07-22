package com.ifacebox.web.modules.resource.industry.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.admin.master.model.MasterMenu;
import com.ifacebox.web.admin.master.model.MasterMenuTree;
import com.ifacebox.web.admin.master.service.MasterMenuService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.industry.model.IndustryInfo;
import com.ifacebox.web.modules.resource.industry.model.IndustryInfoTree;
import com.ifacebox.web.modules.resource.industry.service.IndustryInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Controller
public class IndustryInfoController extends BaseViewController{

    @Resource
    private IndustryInfoService industryInfoService;

    @GetMapping("/views/resource/industry_info.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/resource/industry_info");
        return modelAndView;
    }

    @GetMapping("/resource/industry/root.json")
    @ResponseBody
    public ModelResponse<List<IndustryInfo>> root(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, industryInfoService.queryByParentId(IndustryInfoService.TREE_ROOT));
    }

    @GetMapping("/resource/industry/scene.json")
    @ResponseBody
    public ModelResponse<List<IndustryInfo>> scene(@UserAgentRequest UserAgent userAgent, HttpServletRequest request) {
        String parentId = request.getParameter("parentId");
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, industryInfoService.queryByParentId(Integer.parseInt(parentId)));
    }

    @PostMapping("/resource/industry/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated IndustryInfo industryInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (!ObjectUtils.isEmpty(industryInfoService.queryByName(industryInfo.getTitle()))) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "使用场景/屏幕类型名称已存在！");
        }
        if (MasterMenuService.TREE_ROOT != industryInfo.getParentId()
                && ObjectUtils.isEmpty(industryInfoService.queryById(industryInfo.getParentId()))) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "上级使用场景不存在！");
        }
        if (industryInfoService.save(industryInfo, userAgent)) {
            traceLoggerService.addTraceLogger(userAgent, "添加使用场景成功！【{}】", industryInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PutMapping("/resource/industry/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated IndustryInfo industryInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        IndustryInfo oldIndustryInfo = industryInfoService.queryById(industryInfo.getId());
        if (ObjectUtils.isEmpty(oldIndustryInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "修改的使用场景/屏幕类型不存在！");
        }
        if (!oldIndustryInfo.getTitle().equals(industryInfo.getTitle())
                && !ObjectUtils.isEmpty(industryInfoService.queryByName(industryInfo.getTitle()))) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "使用场景/屏幕类型名称已存在！");
        }
        if (industryInfo.getId().equals(industryInfo.getParentId())) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "上级使用场景不能选择自己！");
        }
        if (IndustryInfoService.TREE_ROOT != industryInfo.getParentId()
                && ObjectUtils.isEmpty(industryInfoService.queryById(industryInfo.getParentId()))) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "上级使用场景不存在！");
        }
        if (industryInfoService.edit(industryInfo, userAgent)) {
            traceLoggerService.addTraceLogger(userAgent, "修改使用场景/屏幕类型成功！【{}】", industryInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @GetMapping("/resource/industry/list.json")
    @ResponseBody
    public ModelResponse<List<IndustryInfoTree>> list(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, industryInfoService.queryTree());
    }

    @DeleteMapping("/resource/industry/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        IndustryInfo industryInfo = industryInfoService.queryById(id);
        if (ObjectUtils.isEmpty(industryInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "删除的使用场景/屏幕类型不存在！");
        }
        if (!ObjectUtils.isEmpty(industryInfoService.queryByParentId(id))) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "请先删除该使用场景下的屏幕类型！");
        }
        //该场景使用中？
        if (!ObjectUtils.isEmpty(industryInfoService.queryTerminal(id))) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "请先删除该使用场景/屏幕类型下的点位！");
        }
        if (industryInfoService.delete(id)) {
            traceLoggerService.addTraceLogger(userAgent, "删除使用场景/屏幕类型成功！【{}】", industryInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }
}
