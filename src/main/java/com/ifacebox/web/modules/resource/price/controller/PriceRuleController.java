package com.ifacebox.web.modules.resource.price.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.adtype.service.AdsTypeInfoService;
import com.ifacebox.web.modules.resource.poi.service.PoiResourceService;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.resource.price.service.PoiPriceService;
import com.ifacebox.web.modules.resource.price.service.PriceRuleRunnable;
import com.ifacebox.web.modules.resource.price.service.PriceRuleService;
import com.ifacebox.web.modules.resource.progress.model.Progress;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.List;


@Controller
public class PriceRuleController extends BaseViewController {
    @Resource
    public PriceRuleService priceRuleService;
    @Resource
    public AdsTypeInfoService adsTypeInfoService;
    @Resource
    public PoiResourceService poiResourceService;
    @Resource
    public PoiPriceService poiPriceService;


    @GetMapping("/views/resource/price_rule.html")
    public ModelAndView priceRule(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/resource/price_rule");
        return modelAndView;
    }

    @GetMapping("/resource/price/rule/list.json")
    @ResponseBody
    public ModelResponse<List<PoiPrice>> list(@UserAgentRequest UserAgent userAgent, PoiPrice poiPriceQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        poiPriceQuery = PoiPrice.getCity(poiPriceQuery);
        return new ModelResponse<>(StatusResponse.SUCCESS, priceRuleService.total(poiPriceQuery), priceRuleService.queryPrice(poiPriceQuery));
    }
    @PutMapping("/resource/price/rule/save.json")
    @ResponseBody
    public BaseResponse ruleSave(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated PoiPrice poiPrice) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //广告类型是否存在
        if (ObjectUtils.isEmpty(adsTypeInfoService.queryById(poiPrice.getAdsTypeId()))){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "广告类型不存在！");
        }
        //该广告类型下没有创建广告位
        List<AdsTypeInfo> adslotList = adsTypeInfoService.queryByParentId(poiPrice.getAdsTypeId());
        if (ObjectUtils.isEmpty(adslotList)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "广告类型下未创建媒体广告位！");
        }
        poiPrice = PoiPrice.getCity(poiPrice);
        if(!priceRuleService.saveRule(poiPrice)){
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        };
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @PutMapping("/resource/price/rule/edit.json")
    @ResponseBody
    public BaseResponse ruleEdit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated PoiPrice poiPrice) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //广告类型是否存在
        if (ObjectUtils.isEmpty(adsTypeInfoService.queryById(poiPrice.getAdsTypeId()))){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "广告类型不存在！");
        }
        //该广告类型下没有创建广告位
        List<AdsTypeInfo> adslotList = adsTypeInfoService.queryByParentId(poiPrice.getAdsTypeId());
        if (ObjectUtils.isEmpty(adslotList)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "广告类型下未创建媒体广告位！");
        }
        poiPrice = PoiPrice.getCity(poiPrice);
        if(!priceRuleService.editRule(poiPrice)){
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        };
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @DeleteMapping("/resource/price/rule/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam String id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (priceRuleService.delete(id)) {
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @PostMapping ("/resource/price/rule/refresh.json")
    @ResponseBody
    public BaseResponse refresh(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        try{
            Thread thread = new Thread(new PriceRuleRunnable(priceRuleService,adsTypeInfoService,poiResourceService,poiPriceService));
            thread.start();
            return new BaseResponse(StatusResponse.SUCCESS);
        }catch (Exception e){
            return new BaseResponse(StatusResponse.EXCEPTION,e.getMessage());
        }
    }
}
