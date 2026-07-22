package com.ifacebox.web.modules.cms.controller;

import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.cms.model.CmsBannerInfo;
import com.ifacebox.web.modules.cms.model.CmsFileInfoQuery;
import com.ifacebox.web.modules.cms.model.FullScreenInfo;
import com.ifacebox.web.modules.cms.service.CmsScreenInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class CmsScreenInfoController extends BaseBodyController {

    @Resource
    private CmsScreenInfoService cmsScreenInfoService;

    @GetMapping("/cms/screen/list.json")
    @ResponseBody
    public ModelResponse<List<FullScreenInfo>> list(@UserAgentRequest UserAgent userAgent, CmsFileInfoQuery cmsFileInfoQuery) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsScreenInfoService.total(cmsFileInfoQuery), cmsScreenInfoService.queryAll(cmsFileInfoQuery));
    }

    @PostMapping("/cms/screen/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody FullScreenInfo fullScreenInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (StrUtil.isEmpty(fullScreenInfo.getIconUrl())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "图标地址不可为空!");
        }
        if (StrUtil.isEmpty(fullScreenInfo.getFileUrl())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "背景地址不可为空!");
        }

        boolean isSuccess = cmsScreenInfoService.save(fullScreenInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }


    @PutMapping("/cms/screen/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody FullScreenInfo fullScreenInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        boolean isSuccess = cmsScreenInfoService.edit(fullScreenInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @DeleteMapping("/cms/screen/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        Boolean isSuccess = cmsScreenInfoService.deleteById(id) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.DELETE_FAIL);
    }

}
