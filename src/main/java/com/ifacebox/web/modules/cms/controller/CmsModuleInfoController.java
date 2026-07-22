package com.ifacebox.web.modules.cms.controller;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.cms.model.CmsModuleInfo;
import com.ifacebox.web.modules.cms.service.CmsModuleInfoService;
import com.ifacebox.web.modules.resource.utils.FileUtil;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.util.List;

@Controller
public class CmsModuleInfoController extends BaseBodyController {

    @Resource
    OsConfig osConfig;

    @Resource
    private CmsModuleInfoService cmsModuleInfoService;

    @GetMapping("/cms/module/list.json")
    @ResponseBody
    public ModelResponse<List<CmsModuleInfo>> list(@UserAgentRequest UserAgent userAgent, Integer index, String status) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsModuleInfoService.queryByModuleId(index, 0, status));
    }

    @GetMapping("/cms/module/getFirstId.json")
    @ResponseBody
    public ModelResponse<Integer> findTheFirstId(@UserAgentRequest UserAgent userAgent, Integer index) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsModuleInfoService.findTheFirstId(index));
    }


    @GetMapping("/cms/module/tree/list.json")
    @ResponseBody
    public ModelResponse<List<CmsModuleInfo>> treeList(@UserAgentRequest UserAgent userAgent, Integer id) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsModuleInfoService.queryByParentId(0));
    }

    @GetMapping("/cms/module/list1.json")
    @ResponseBody
    public ModelResponse<List<CmsModuleInfo>> list1(@UserAgentRequest UserAgent userAgent, Integer id) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsModuleInfoService.queryByModuleId1(1, 0));
    }

    @PostMapping("/cms/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated CmsModuleInfo cmsModuleInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //新增加顶级菜单
        if (cmsModuleInfo.getParentId() == 0) {
            if (cmsModuleInfoService.queryByParentId(0).size() >= 5) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "顶级菜单最多可添加5个!");
            }
        }

        boolean isLastLevel = cmsModuleInfoService.isLastLevel(cmsModuleInfo.getParentId());
        if (isLastLevel) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "最多支持四级目录!");
        }

        Boolean isSuccess = cmsModuleInfoService.save(cmsModuleInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @PostMapping("/cms/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated CmsModuleInfo cmsModuleInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        Boolean isSuccess = cmsModuleInfoService.edit(cmsModuleInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @PostMapping(value = "/cms/content/uploadPicture")
    @ResponseBody
    public BaseResponse updateQualification(@UserAgentRequest UserAgent userAgent, @RequestParam(value = "edit") MultipartFile file) {
        File file1 = FileUtil.upload(file, osConfig.rootPath + osConfig.cmsPath);


        return new ModelResponse<Object>(StatusResponse.SUCCESS, 0L, osConfig.suffixUrl + osConfig.cmsPath + file1.getName());
        // return new BaseResponse(StatusResponse.SUCCESS, osConfig.qualificationPath + file1.getName());
    }

    @DeleteMapping("/cms/module/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        CmsModuleInfo cmsModuleInfo = cmsModuleInfoService.selectOneByParentId(id);
        if (ObjectUtil.isNotEmpty(cmsModuleInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "请先删除下级内容!");
        }
        Boolean isSuccess = cmsModuleInfoService.delete(id) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.DELETE_FAIL);
    }


}
