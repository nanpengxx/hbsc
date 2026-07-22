package com.ifacebox.web.modules.cms_v2.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.cms_v2.model.CmsModuleV2Info;
import com.ifacebox.web.modules.cms_v2.service.CmsModuleV2InfoService;
import com.ifacebox.web.modules.resource.utils.FileUtil;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.util.List;

@Controller
public class CmsModuleV2InfoController extends BaseBodyController {

    @Resource
    OsConfig osConfig;

    @Resource
    private CmsModuleV2InfoService cmsModuleV2InfoService;

    @GetMapping("/cms/v2/module/list.json")
    @ResponseBody
    public ModelResponse<List<CmsModuleV2Info>> list(@UserAgentRequest UserAgent userAgent, Integer index, String status,String type) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsModuleV2InfoService.queryByModuleId(index, 0, status,type));
    }

    @GetMapping("/cms/v2/module/listByModelId.json")
    @ResponseBody
    public ModelResponse<List<CmsModuleV2Info>> list(@UserAgentRequest UserAgent userAgent,String  modelId) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsModuleV2InfoService.queryByModuleId(modelId));
    }

    @GetMapping("/cms/v2/module/getFirstId.json")
    @ResponseBody
    public ModelResponse<Integer> findTheFirstId(@UserAgentRequest UserAgent userAgent, Integer index,String type) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsModuleV2InfoService.findTheFirstId(index,type));
    }


    @GetMapping("/cms/v2/module/tree/list.json")
    @ResponseBody
    public ModelResponse<List<CmsModuleV2Info>> treeList(@UserAgentRequest UserAgent userAgent, Integer id,String type) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsModuleV2InfoService.queryByParentId(0,type));
    }

    @GetMapping("/cms/v2/module/list1.json")
    @ResponseBody
    public ModelResponse<List<CmsModuleV2Info>> list1(@UserAgentRequest UserAgent userAgent, Integer id,String type) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsModuleV2InfoService.queryByModuleId1(1, 0,type));
    }
    @GetMapping("/cms/v2/module/list2.json")
    @ResponseBody
    public ModelResponse<List<CmsModuleV2Info>> list2(@UserAgentRequest UserAgent userAgent, Integer moduleId,String type) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsModuleV2InfoService.queryTreeByModelId(moduleId,type));
    }

    @PostMapping("/cms/v2/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated CmsModuleV2Info cmsModuleInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //新增加顶级菜单
        if (cmsModuleInfo.getParentId() == 0) {
            if (cmsModuleV2InfoService.queryByParentId(0,cmsModuleInfo.getType()).size() >= 6) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "顶级菜单最多可添加6个!");
            }
        }

        boolean isLastLevel = cmsModuleV2InfoService.isLastLevel(cmsModuleInfo.getParentId());
        if (isLastLevel) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "最多支持四级目录!");
        }

        Boolean isSuccess = cmsModuleV2InfoService.save(cmsModuleInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @PostMapping("/cms/v2/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated CmsModuleV2Info cmsModuleInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        Boolean isSuccess = cmsModuleV2InfoService.edit(cmsModuleInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @PostMapping(value = "/cms/v2/content/uploadPicture")
    @ResponseBody
    public BaseResponse updateQualification(@UserAgentRequest UserAgent userAgent, @RequestParam(value = "edit") MultipartFile file) {
        File file1 = FileUtil.upload(file, osConfig.rootPath + osConfig.cmsPath);

        return new ModelResponse<Object>(StatusResponse.SUCCESS, 0L, osConfig.suffixUrl + osConfig.cmsPath + file1.getName());
        // return new BaseResponse(StatusResponse.SUCCESS, osConfig.qualificationPath + file1.getName());
    }

    @DeleteMapping("/cms/v2/module/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        CmsModuleV2Info cms = cmsModuleV2InfoService.selectOneById(id);
        if(ObjectUtil.isEmpty(cms)){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "记录不存在不可被删除!");
        }
        if(StrUtil.isNotEmpty(cms.getStatus())&&cms.getStatus().equals("1")){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "启用状态不可被删除");
        }

        CmsModuleV2Info cmsModuleInfo = cmsModuleV2InfoService.selectOneByParentId(id);
        if (ObjectUtil.isNotEmpty(cmsModuleInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "请先删除下级内容!");
        }
        Boolean isSuccess = cmsModuleV2InfoService.delete(id) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.DELETE_FAIL);
    }
}
