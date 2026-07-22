package com.ifacebox.web.modules.online.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.manager.RedisManager;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.cms.model.CmsFileInfoQuery;
import com.ifacebox.web.modules.cms_v2.model.CmsModelInfo;
import com.ifacebox.web.modules.cms_v2.service.CmsModelService;
import com.ifacebox.web.modules.online.model.PartnerInfo;
import com.ifacebox.web.modules.online.model.PartnerInfoQuery;
import com.ifacebox.web.modules.online.service.PartnerInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class PartnerInfoController extends BaseBodyController {

    @Resource
    private PartnerInfoService partnerInfoService;

    @Resource
    private RedisManager redisManager;

    @GetMapping("/online/partner/list.json")
    @ResponseBody
    public ModelResponse<List<PartnerInfo>> list(@UserAgentRequest UserAgent userAgent, PartnerInfoQuery partnerInfoQuery) {
        return new ModelResponse<>(StatusResponse.SUCCESS, partnerInfoService.total(partnerInfoQuery), partnerInfoService.queryAll(partnerInfoQuery));
    }
    @PostMapping("/online/partner/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody  PartnerInfo partnerInfo) {
       Integer code= (Integer) redisManager.get(partnerInfo.getTelephone());
       if(ObjectUtil.isEmpty(code)){
           return new BaseResponse(StatusResponse.SAVE_FAIL,"验证码超时!");
       }
        if(StrUtil.isEmpty(partnerInfo.getCode())){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"验证码不可为空!");
        }
        if(!partnerInfo.getCode().equals(code+"")){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"验证码不正确");
        }
        boolean isSuccess = partnerInfoService.save(partnerInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }
    @PostMapping("/online/partner/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody  PartnerInfo partnerInfo) {
        boolean isSuccess = partnerInfoService.edit(partnerInfo) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }
}
