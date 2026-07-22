package com.ifacebox.web.modules.cms_v2.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.cms.model.CmsFileInfoQuery;
import com.ifacebox.web.modules.cms_v2.model.CmsModelInfo;
import com.ifacebox.web.modules.cms_v2.model.CmsModelInfoQuery;
import com.ifacebox.web.modules.cms_v2.service.CmsModelService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * cms 模块管理
 * 管理的模块包括首页
 */
@Controller
public class CmsModelController extends BaseBodyController {
    @Resource
    private CmsModelService cmsModelService;

    @GetMapping("/cms/v2/model/list.json")
    @ResponseBody
    public ModelResponse<List<CmsModelInfo>> list(@UserAgentRequest UserAgent userAgent, CmsModelInfoQuery cmsModelInfoQuery) {
        return new ModelResponse<>(StatusResponse.SUCCESS, cmsModelService.total(cmsModelInfoQuery), cmsModelService.queryAll(cmsModelInfoQuery));
    }

    @GetMapping("/cms/v2/model/getByIndex.json")
    @ResponseBody
    public ModelResponse<CmsModelInfo> list(@UserAgentRequest UserAgent userAgent, String index) {
        return new ModelResponse<CmsModelInfo>(StatusResponse.SUCCESS, cmsModelService.queryByIndex(index));
    }
    @GetMapping("/cms/v2/model/getByOrderId.json")
    @ResponseBody
    public ModelResponse<List<CmsModelInfo>> orderList(@UserAgentRequest UserAgent userAgent, String orderId,String type) {
        return new ModelResponse<List<CmsModelInfo>>(StatusResponse.SUCCESS, cmsModelService.queryAllByOrderId(orderId,type));
    }

    @PostMapping("/cms/v2/model/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody CmsModelInfo cmsModelInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        boolean isSuccess = cmsModelService.save(cmsModelInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @PutMapping("/cms/v2/model/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody CmsModelInfo cmsModelInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        boolean isSuccess = cmsModelService.edit(cmsModelInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @DeleteMapping("/cms/v2/model/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        CmsModelInfo cmsModelInfo = cmsModelService.queryById(id + "");
        if (ObjectUtil.isNotEmpty(cmsModelInfo)) {
            if (StrUtil.isNotEmpty(cmsModelInfo.getStatus())) {
                if (cmsModelInfo.getStatus().equals("1")) {
                    return new BaseResponse(StatusResponse.DELETE_FAIL, "启用状态不可被删除!");
                }
            }
        }
        Boolean isSuccess = cmsModelService.deleteById(id) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.DELETE_FAIL);
    }
}
