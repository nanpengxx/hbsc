package com.ifacebox.web.modules.resource.price.service;

import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.adtype.service.AdsTypeInfoService;
import com.ifacebox.web.modules.resource.poi.service.PoiResourceService;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import org.springframework.util.ObjectUtils;

import java.util.List;
public class PriceRuleRunnable implements Runnable {
    PriceRuleService priceRuleService;
    AdsTypeInfoService adsTypeInfoService;
    PoiResourceService poiResourceService;
    PoiPriceService poiPriceService;

    public PriceRuleRunnable(PriceRuleService priceRuleService,AdsTypeInfoService adsTypeInfoService,PoiResourceService poiResourceService,PoiPriceService poiPriceService){
        this.priceRuleService = priceRuleService;
        this.adsTypeInfoService = adsTypeInfoService;
        this.poiResourceService = poiResourceService;
        this.poiPriceService = poiPriceService;
    }
    @Override
    public void run() {
        List<PoiPrice> list = priceRuleService.queryAllRule();
        for(PoiPrice poiPrice : list){
            doPrice(poiPrice,adsTypeInfoService,poiResourceService,poiPriceService);
        }
    }

    public boolean doPrice(PoiPrice poiPrice, AdsTypeInfoService adsTypeInfoService, PoiResourceService poiResourceService,PoiPriceService poiPriceService){
        try{
            List<AdsTypeInfo> adslotList = adsTypeInfoService.queryByParentId(poiPrice.getAdsTypeId());
            if (ObjectUtils.isEmpty(adslotList)){
                return true;
            }
            if (ObjectUtils.isEmpty(poiPrice.getAdslotId())){
                for (AdsTypeInfo adslot : adslotList) {
                    poiPrice.setMediaId(adslot.getMediaId());
                    List<PoiPrice> poiList = poiResourceService.bulkPricingList(poiPrice);
                    for (PoiPrice poi : poiList) {
                        poiPriceService.save(new PoiPrice(poi.getPoiId(), adslot.getId(), poiPrice.getPrice(),"系统"));
                    }
                }
            }else{
                AdsTypeInfo adslotInfo = adsTypeInfoService.queryById(poiPrice.getAdslotId());
                poiPrice.setMediaId(adslotInfo.getMediaId());
                List<PoiPrice> poiList = poiResourceService.bulkPricingList(poiPrice);
                for (PoiPrice poi:poiList){
                    poiPriceService.save(new PoiPrice(poi.getPoiId(), poiPrice.getAdslotId(), poiPrice.getPrice(), "系统"));
                }
            }
            return true;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }
}
