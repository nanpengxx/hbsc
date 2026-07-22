package com.ifacebox.web.modules.cms.controller;

import cn.hutool.core.util.EscapeUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.*;
import com.ifacebox.web.modules.cms.model.CmsContentInfo;
import com.ifacebox.web.modules.cms.model.CmsModuleInfo;
import com.ifacebox.web.modules.cms.service.CmsContentInfoService;
import com.ifacebox.web.modules.finance.model.FinanceCountInfo;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfoQuery;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class CmsContentInfoController extends BaseBodyController {

    @Resource
    private PlatformProperties platformProperties;

    @Resource
    private CmsContentInfoService cmsContentInfoService;

    @GetMapping("/cms/list.json")
    @ResponseBody
    public ModelResponse<CmsContentInfo> list(@UserAgentRequest UserAgent userAgent, Integer id) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsContentInfoService.queryById(id));
    }

    @GetMapping("/cms/queryByModuleId.json")
    @ResponseBody
    public ModelResponse<CmsContentInfo> queryByModuleId(@UserAgentRequest UserAgent userAgent, Integer moduleId) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsContentInfoService.queryByModuleId(moduleId));
    }

    @PostMapping("/cms/content/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated CmsContentInfo cmsContentInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        cmsContentInfo.setModuleId(cmsContentInfo.getId());
        String content= EscapeUtil.unescapeHtml4(cmsContentInfo.getContent());
        Boolean isSuccess = cmsContentInfoService.save(cmsContentInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @GetMapping("/cms/queryPlatformProperties.json")
    @ResponseBody
    public ModelResponse<PlatformProperties> queryByModuleId(@UserAgentRequest UserAgent userAgent) {
        return new ModelResponse<>(StatusResponse.SUCCESS, platformProperties);
    }

}
