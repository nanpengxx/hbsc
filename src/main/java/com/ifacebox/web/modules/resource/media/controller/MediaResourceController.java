package com.ifacebox.web.modules.resource.media.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import com.ifacebox.web.modules.resource.media.service.MediaResourceService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class MediaResourceController extends BaseViewController{

    @Resource
    public MediaResourceService mediaResourceService;
    @GetMapping("/views/resource/media_info.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/resource/media_info");
        return modelAndView;
    }

    @GetMapping("/resource/media/list.json")
    @ResponseBody
    public ModelResponse<List<MediaInfo>> list(@UserAgentRequest UserAgent userAgent, MediaInfo mediaInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, mediaResourceService.total(mediaInfo), mediaResourceService.query(mediaInfo));
    }

    @PostMapping("/resource/media/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated MediaInfo mediaInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (!ObjectUtils.isEmpty(mediaResourceService.queryByMediaName(mediaInfo.getMediaName()))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "名称已存在！");
        }
        if (mediaResourceService.save(mediaInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "添加广告类型/广告位成功！【{}】", mediaInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PutMapping("/resource/media/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated MediaInfo mediaInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MediaInfo oldMediaInfo = mediaResourceService.queryByMediaId(mediaInfo.getMediaId());
        if (ObjectUtils.isEmpty(oldMediaInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "修改的媒体方不存在！");
        }
        if (mediaResourceService.edit(mediaInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "修改媒体方成功！【{}】", mediaInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @DeleteMapping("/resource/media/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam String mediaId) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MediaInfo oldMediaInfo = mediaResourceService.queryByMediaId(mediaId);
        if (ObjectUtils.isEmpty(oldMediaInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "删除的媒体方不存在！");
        }
        if (mediaResourceService.delete(mediaId)) {
            traceLoggerService.addTraceLogger(userAgent, "删除媒体方成功！【{}】", oldMediaInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @GetMapping("/resource/media/node.json")
    @ResponseBody
    public ModelResponse<List<MediaInfo>> root(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        MasterUser user = userAgent.getMasterUser();
        if(user.getType().equals(MasterUserTypeEnum.TYPE_MEDIA.getType())){
            return new ModelResponse<>(StatusResponse.SUCCESS, mediaResourceService.queryBindNode(user.getId()));
        }else{
            return new ModelResponse<>(StatusResponse.SUCCESS, mediaResourceService.queryNode());
        }
    }
}
