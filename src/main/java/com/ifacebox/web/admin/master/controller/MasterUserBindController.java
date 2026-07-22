package com.ifacebox.web.admin.master.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.admin.master.model.*;
import com.ifacebox.web.admin.master.service.MasterUserAgentBindService;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class MasterUserBindController extends BaseBodyController {

    @Resource
    private MasterUserService masterUserService;

    @Resource
    private MasterUserAgentBindService masterUserAgentBindService;

    /**
     * 用户绑定
     * @param userAgent
     * @param masterUserBindQuery
     * @return
     */
    @GetMapping("/admin/user/agent/bind/list.json")
    @ResponseBody
    public ModelResponse<List<MasterUser>> list(@UserAgentRequest UserAgent userAgent, MasterUserBindQuery masterUserBindQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, masterUserService.totalByType(userAgent.getMasterUser(),masterUserBindQuery, StrUtil.toString(MasterUserTypeEnum.TYPE_SELL_COMMON.getType())), masterUserService.queryByType(userAgent.getMasterUser(),masterUserBindQuery,StrUtil.toString(MasterUserTypeEnum.TYPE_SELL_COMMON.getType())));
    }

    @GetMapping("/admin/user/agent/bind/first_agent.json")
    @ResponseBody
    public ModelResponse<List<MasterUser>> firstAgent(@UserAgentRequest UserAgent userAgent, MasterUserBindQuery masterUserBindQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, masterUserService.totalByType(userAgent.getMasterUser(),masterUserBindQuery, StrUtil.toString(MasterUserTypeEnum.TYPE_SELL_AGENT.getType())),masterUserService.queryByType(userAgent.getMasterUser(),masterUserBindQuery,StrUtil.toString(MasterUserTypeEnum.TYPE_SELL_AGENT.getType())));
    }

    @PostMapping("/admin/user/agent/bind/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody MasterUserAgentBind masterUserAgentBind) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //查询渠道代理和一级代理是否已绑定
        Boolean isBind=masterUserAgentBindService.isBind(masterUserAgentBind);
        if(isBind){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"已进行绑定,不可重复绑定");
        }
        //渠道代理创建的一级代理，也不可进行绑定
        MasterUser ma=masterUserService.queryById(masterUserAgentBind.getUserId());
        if(ObjectUtil.isNotEmpty(ma)){
            MasterUser agentUser=masterUserService.queryByUsername(ma.getCreateUser());
            if(ObjectUtil.isNotEmpty(ma)&&ObjectUtil.isNotEmpty(agentUser)){
                //如果绑定的渠道代理和创建用户的渠道代理一样，提示不可进行绑定；
                if(masterUserAgentBind.getBindUserId().equals(agentUser.getId())){
                    return new BaseResponse(StatusResponse.SAVE_FAIL,"拥有直接创建关系，不可进行绑定！");
                }
            }
        }
        if (masterUserAgentBindService.save(masterUserAgentBind)) {
            traceLoggerService.addTraceLogger(userAgent, "用户绑定成功！【{}】", JSONUtil.toJsonStr(masterUserAgentBind));
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PostMapping("/admin/user/agent/unbind/save.json")
    @ResponseBody
    public BaseResponse unBindSave(@UserAgentRequest UserAgent userAgent, @RequestBody MasterUserAgentBind masterUserAgentBind) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (masterUserAgentBindService.unBindSave(masterUserAgentBind)) {
            traceLoggerService.addTraceLogger(userAgent, "用户解绑成功！【{}】", JSONUtil.toJsonStr(masterUserAgentBind));
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }
}
