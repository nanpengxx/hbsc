package com.ifacebox.web.media.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.admin.master.model.MasterRole;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.media.service.MediaAuthService;
import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Controller
public class MediaAuthController extends BaseViewController {
    @Resource
    public MasterUserService masterUserService;
    @Resource
    public MediaAuthService mediaAuthService;
    @GetMapping("/views/media/user_auth.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/media/user_auth");
        return modelAndView;
    }

    @PostMapping("/user/media/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody MasterRole masterRole) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterUser user = masterUserService.queryById(masterRole.getId());
        if (ObjectUtils.isEmpty(user)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "用户不存在！");
        }
        if (mediaAuthService.save(masterRole)) {
            traceLoggerService.addTraceLogger(userAgent, "用户-媒体绑定成功！【{}】", user.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PostMapping("/user/media/find.json")
    @ResponseBody
    public BaseResponse find(@UserAgentRequest UserAgent userAgent, @RequestBody MasterRole masterRole) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterUser user = masterUserService.queryById(masterRole.getId());
        if (ObjectUtils.isEmpty(user)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "用户不存在！");
        }
        List<MasterRole> mediaList = mediaAuthService.find(masterRole.getId());
        return new BaseResponse(StatusResponse.SUCCESS,mediaList);
    }
}
