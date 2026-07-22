package com.ifacebox.web.modules.cms.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.cms.model.CmsBannerInfo;
import com.ifacebox.web.modules.cms.model.CmsFileInfo;
import com.ifacebox.web.modules.cms.model.CmsFileInfoQuery;
import com.ifacebox.web.modules.cms.service.CmsBannerInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class CmsBannerInfoController extends BaseBodyController {

    @Resource
    private CmsBannerInfoService cmsBannerInfoService;

    @GetMapping("/cms/banner/list.json")
    @ResponseBody
    public ModelResponse<List<CmsBannerInfo>> list(@UserAgentRequest UserAgent userAgent, CmsFileInfoQuery cmsFileInfoQuery) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsBannerInfoService.total(cmsFileInfoQuery), cmsBannerInfoService.queryAll(cmsFileInfoQuery));
    }

    @PostMapping("/cms/banner/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody CmsBannerInfo cmsBannerInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (StrUtil.isEmpty(cmsBannerInfo.getFileUrl())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "图片地址不可为空!");
        }

        boolean isSuccess = cmsBannerInfoService.save(cmsBannerInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }


    @PutMapping("/cms/banner/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody CmsBannerInfo cmsBannerInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        boolean isSuccess = cmsBannerInfoService.edit(cmsBannerInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @DeleteMapping("/cms/banner/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        Boolean isSuccess = cmsBannerInfoService.deleteById(id) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.DELETE_FAIL);
    }
}
