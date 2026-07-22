package com.ifacebox.web.modules.resource.poi.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.industry.model.count.PoiIndustryInfoTree;
import com.ifacebox.web.modules.resource.poi.model.PoiCountInfo;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.poi.service.AreaCountService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class AreaCountController extends BaseViewController {
    @Resource
    public AreaCountService areaCountService;

    @GetMapping("/views/resource/area_count.html")
    public ModelAndView areaCountHtml(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/resource/area_count");
        return modelAndView;
    }

    @GetMapping("/resource/poi/area_count.json")
    @ResponseBody
    public ModelResponse<List<PoiIndustryInfoTree>> areaCount(@UserAgentRequest UserAgent userAgent, PoiInfo poiQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        poiQuery = PoiInfo.getCity(poiQuery);
        return new ModelResponse<>(StatusResponse.SUCCESS, areaCountService.getAreaTree(poiQuery));
    }
}
