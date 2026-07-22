package com.ifacebox.web.modules.resource.adtype.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.admin.master.service.MasterMenuService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfoTree;
import com.ifacebox.web.modules.resource.adtype.service.AdsTypeInfoService;
import com.ifacebox.web.modules.resource.industry.model.IndustryInfo;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Controller
public class AdsTypeController extends BaseViewController{

    @Resource
    private AdsTypeInfoService adsTypeInfoService;

    @GetMapping("/views/resource/adsType_info.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/resource/adsType_info");
        return modelAndView;
    }

    @GetMapping("/resource/adsType/root.json")
    @ResponseBody
    public ModelResponse<List<AdsTypeInfo>> root(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, adsTypeInfoService.queryByParentId(AdsTypeInfoService.TREE_ROOT));
    }

    @PostMapping("/resource/adsType/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated AdsTypeInfo adsTypeInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        boolean flag = adsTypeInfo.getAttribute().equals(AdsTypeInfo.ADS_TYPE);
        if(flag){
            adsTypeInfo.setMediaId(null);
            adsTypeInfo.setParentId(AdsTypeInfoService.TREE_ROOT);
        }else{
            if(ObjectUtils.isEmpty(adsTypeInfo.getParentId())||ObjectUtils.isEmpty(adsTypeInfo.getMediaId())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "广告类型&媒体方不能为空！");
            }
            if(ObjectUtils.isEmpty(adsTypeInfo.getShowNumber())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "日展现数不能为空格！");
            }
            if(ObjectUtils.isEmpty(adsTypeInfo.getShowTime())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "展现时长不能为空！");
            }
        }
        if(!ObjectUtils.isEmpty(adsTypeInfoService.queryByTypeAndMedia(adsTypeInfo.getParentId(),adsTypeInfo.getMediaId()))){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "该媒体已存在同类广告位！");
        }
        if (!ObjectUtils.isEmpty(adsTypeInfoService.queryByName(adsTypeInfo.getTitle()))) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, flag?"广告类型":"广告位"+"名称已存在！");
        }
        if (!flag){
            if (!AdsTypeInfoService.TREE_ROOT.equals(adsTypeInfo.getParentId())
                    && ObjectUtils.isEmpty(adsTypeInfoService.queryById(adsTypeInfo.getParentId()))) {
                return new BaseResponse(StatusResponse.UPDATE_FAIL, "所属广告类型不存在！");
            }
            if(ObjectUtils.isEmpty(adsTypeInfo.getShowNumber())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "日展现数不能为空格！");
            }
            if(ObjectUtils.isEmpty(adsTypeInfo.getShowTime())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "展现时长不能为空！");
            }
        }
        if (adsTypeInfoService.save(adsTypeInfo, userAgent)) {
            traceLoggerService.addTraceLogger(userAgent, "添加"+(flag?"广告类型":"广告位")+"成功！【{}】", adsTypeInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PutMapping("/resource/adsType/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated AdsTypeInfo adsTypeInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        boolean flag = adsTypeInfo.getAttribute().equals(AdsTypeInfo.ADS_TYPE);
        if(flag){
            adsTypeInfo.setMediaId(null);
            adsTypeInfo.setParentId(AdsTypeInfoService.TREE_ROOT);
        }else{
            if(ObjectUtils.isEmpty(adsTypeInfo.getParentId())||ObjectUtils.isEmpty(adsTypeInfo.getMediaId())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "广告类型&媒体方不能为空！");
            }
        }
        AdsTypeInfo oldadsTypeInfo = adsTypeInfoService.queryById(adsTypeInfo.getId());
        if (ObjectUtils.isEmpty(oldadsTypeInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "修改的"+(flag?"广告类型":"广告位")+"不存在！");
        }
        if (!oldadsTypeInfo.getTitle().equals(adsTypeInfo.getTitle())
                && !ObjectUtils.isEmpty(adsTypeInfoService.queryByName(adsTypeInfo.getTitle()))) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, flag?"广告类型":"广告位"+"名称已存在！");
        }
        if (AdsTypeInfoService.TREE_ROOT != adsTypeInfo.getParentId()
                && ObjectUtils.isEmpty(adsTypeInfoService.queryById(adsTypeInfo.getParentId()))) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "广告类型不存在！");
        }
        if (adsTypeInfoService.edit(adsTypeInfo, userAgent)) {
            traceLoggerService.addTraceLogger(userAgent, "修改"+(flag?"广告类型":"广告位")+"成功！【{}】", adsTypeInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @GetMapping("/resource/adsType/list.json")
    @ResponseBody
    public ModelResponse<List<AdsTypeInfoTree>> list(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, adsTypeInfoService.queryTree());
    }

    @DeleteMapping("/resource/adsType/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam String id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        AdsTypeInfo adsTypeInfo = adsTypeInfoService.queryById(id);
        if (ObjectUtils.isEmpty(adsTypeInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "删除的广告类型/广告位不存在！");
        }
        if (!ObjectUtils.isEmpty(adsTypeInfoService.queryByParentId(id))) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "请先删除该广告类型下的广告位！");
        }
        if (adsTypeInfoService.delete(id)) {
            traceLoggerService.addTraceLogger(userAgent, "删除广告类型/广告位成功！【{}】", adsTypeInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @GetMapping("/resource/adsType/adslot.json")
    @ResponseBody
    public ModelResponse<List<AdsTypeInfo>> scene(@UserAgentRequest UserAgent userAgent, HttpServletRequest request) {
        String parentId = request.getParameter("parentId");
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, adsTypeInfoService.queryByParentId(parentId));
    }
}
