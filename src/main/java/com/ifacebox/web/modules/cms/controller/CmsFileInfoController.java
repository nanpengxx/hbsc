package com.ifacebox.web.modules.cms.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.cms.model.CmsFileInfo;
import com.ifacebox.web.modules.cms.model.CmsFileInfoQuery;
import com.ifacebox.web.modules.cms.service.CmsFileInfoService;
import com.ifacebox.web.modules.resource.utils.FileUtil;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.util.List;

@Controller
public class CmsFileInfoController extends BaseBodyController {

    @Resource
    private CmsFileInfoService cmsFileInfoService;

    @Resource
    private OsConfig osConfig;

    @GetMapping("/cms/file/list.json")
    @ResponseBody
    public ModelResponse<List<CmsFileInfo>> list(@UserAgentRequest UserAgent userAgent, CmsFileInfoQuery cmsFileInfoQuery) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsFileInfoService.total(cmsFileInfoQuery), cmsFileInfoService.queryAll(cmsFileInfoQuery));
    }

    @PostMapping(value = "/cms/file/upload")
    @ResponseBody
    public BaseResponse updateQualification(@UserAgentRequest UserAgent userAgent, @RequestParam MultipartFile file) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        File file1 = FileUtil.upload(file, osConfig.rootPath + osConfig.cmsPath);
        return new BaseResponse(StatusResponse.SUCCESS, osConfig.cmsPath + file1.getName());
    }

    @PostMapping("/cms/file/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody CmsFileInfo cmsFileInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (StrUtil.isEmpty(cmsFileInfo.getFileUrl())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "请先上传文件!");
        }
        boolean isSuccess = cmsFileInfoService.save(cmsFileInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }


    @PutMapping("/cms/file/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody CmsFileInfo cmsFileInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //查询旧的信息
        CmsFileInfo oldCmsFileInfo = cmsFileInfoService.queryById(cmsFileInfo.getId());

        //路径不为空
        if(StrUtil.isNotEmpty(cmsFileInfo.getFileUrl())){
            if(cmsFileInfo.getFileUrl().contains("http")){
            }else{
                //重新命名原有文件
                FileUtil.rename(new File(osConfig.rootPath + cmsFileInfo.getFileUrl()), osConfig.rootPath + oldCmsFileInfo.getFileUrl(), false, true);
            }
        }


        boolean isSuccess = cmsFileInfoService.edit(cmsFileInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @DeleteMapping("/cmd/file/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        CmsFileInfo cmsFileInfo = cmsFileInfoService.queryById(id);
        if (ObjectUtil.isEmpty(cmsFileInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "删除的文件信息不存在!");
        }
        if (StrUtil.isNotEmpty(cmsFileInfo.getFileUrl())) {
            cn.hutool.core.io.FileUtil.del(osConfig.rootPath + cmsFileInfo.getFileUrl());
        }
        Boolean isSuccess = cmsFileInfoService.deleteById(id) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.DELETE_FAIL);
    }

}
