package com.ifacebox.web.modules.resource.poi.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.industry.model.count.PoiIndustryInfoTree;
import com.ifacebox.web.modules.resource.industry.service.PoiIndustryInfoService;
import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import com.ifacebox.web.modules.resource.media.service.MediaResourceService;
import com.ifacebox.web.modules.resource.poi.model.PoiCountInfo;
import com.ifacebox.web.modules.resource.poi.service.PoiCountService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.List;
import java.util.UUID;

@Controller
public class PoiCountController extends BaseViewController {

    @Resource
    private PoiCountService poiCountService;

    @Resource
    private PoiIndustryInfoService poiIndustryInfoService;

    @Resource
    private MediaResourceService mediaResourceService;


    @GetMapping("/views/resource/poi_count.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/resource/poi_count");
        return modelAndView;
    }

    @GetMapping("/views/resource/media_count.html")
    public ModelAndView media(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/resource/media_count");
        return modelAndView;
    }

    @GetMapping("/resource/poi/countAll.json")
    @ResponseBody
    public ModelResponse list(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        PoiCountInfo list=poiCountService.countAll();
        return new ModelResponse(StatusResponse.SUCCESS,list);
    }

    @GetMapping("/resource/poi/countAllByIndustry.json")
    @ResponseBody
    public ModelResponse countAllByIndustry(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        List<PoiCountInfo> list=poiCountService.countAllByIndustry();
        return new ModelResponse(StatusResponse.SUCCESS,list);
    }

    @GetMapping("/resource/poi/countAllByProvince.json")
    @ResponseBody
    public ModelResponse countAllByProvince(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        List<PoiCountInfo> list=poiCountService.setShortProvince(poiCountService.countAllByProvince());
        return new ModelResponse(StatusResponse.SUCCESS,list);
    }

    @GetMapping("/resource/poi/listCount.json")
    @ResponseBody
    public ModelResponse<List<PoiIndustryInfoTree>> industryList(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, poiIndustryInfoService.formatter(poiIndustryInfoService.queryTree()));
    }


    @GetMapping("/resource/media/countList.json")
    @ResponseBody
    public ModelResponse<List<MediaInfo>> countList(@UserAgentRequest UserAgent userAgent, MediaInfo mediaInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, mediaResourceService.total(mediaInfo),poiCountService.formatterMediaInfo(mediaResourceService.query(mediaInfo)));
    }

    public static void main(String[] args) {
        long time = System.currentTimeMillis();
        UUID.randomUUID();
    }
}
