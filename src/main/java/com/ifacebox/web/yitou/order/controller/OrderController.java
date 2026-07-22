package com.ifacebox.web.yitou.order.controller;

import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.yitou.order.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.resource.poi.service.PoiResourceService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

@Controller
public class OrderController extends BaseBodyController  {
    @Resource
    private OrderService orderService;
    @Resource
    private PoiResourceService poiResourceService;

    @PostMapping("/yitou/order/launch.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody PoiPrice orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if (orderService.launch(userAgent,orderInfo,true)) {
            traceLoggerService.addTraceLogger(userAgent, "订单创建成功！【{}】", orderInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PostMapping("/yitou/order/launch_selection.json")
    @ResponseBody
    public BaseResponse launchSelection(@UserAgentRequest UserAgent userAgent, @RequestBody PoiPrice orderInfo){
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if (orderService.launch(userAgent,orderInfo,false)) {
            traceLoggerService.addTraceLogger(userAgent, "订单创建成功！【{}】", orderInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PostMapping("/yitou/order/home_terminal.json")
    @ResponseBody
    public ModelResponse<List<PoiInfo>> launchHome(@UserAgentRequest UserAgent userAgent, PoiPrice p, HttpServletRequest request) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        List<PoiInfo> result = new ArrayList<PoiInfo>();
        String pois[] = p.getPoiId().split(",");
        for (int i = (p.getPage()-1)*p.getLimit();i<=p.getPage()*p.getLimit()-1;i++){
            if(i<pois.length){
                result.add(poiResourceService.queryByPoiId(pois[i]));
            }else{
                break;
            }
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, Long.parseLong(pois.length+""),result);
    }
}
