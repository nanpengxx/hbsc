package com.ifacebox.web.yitou.home.controller;

import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.yitou.master.service.PoiMapService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class PoiMapController extends BaseBodyController {
    @Resource
    private PoiMapService poiMapService;

    @PostMapping("/yitou/poi/map.json")
    @ResponseBody
    public ModelResponse<List<PoiPrice>> list(@UserAgentRequest UserAgent userAgent,@RequestBody PoiPrice poiQuery) {
        try{
            if (!permissionManager.hasPermission(userAgent)) {
                return new ModelResponse<>(StatusResponse.LOGOUT);
            }
            List<PoiPrice> result = poiMapService.getPoiMap(poiQuery);
            return new ModelResponse(StatusResponse.SUCCESS,result);
        }catch (Exception e){
            return new ModelResponse(StatusResponse.EXCEPTION,e.getMessage());
        }
    }
}
