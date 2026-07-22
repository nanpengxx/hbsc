package com.ifacebox.web.media.controller;
import com.ifacebox.web.media.utils.CoreUtils;
import com.ifacebox.web.media.model.*;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.adtype.service.AdsTypeInfoService;
import com.ifacebox.web.modules.resource.media.service.MediaResourceService;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.poi.service.PoiResourceService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Controller
public class AcquireAdsController {
    @Resource
    public MediaResourceService mediaResourceService;
    @Resource
    public AdsTypeInfoService AdsTypeInfoService;
    @Resource
    public PoiResourceService poiResourceService;
    @Resource
    public CoreUtils coreUtils;


    @PostMapping("/media/acquire/order.json")
    @ResponseBody
    public MediaResponse getAds(@RequestBody MediaRequest request) {
        try {
            if(ObjectUtils.isEmpty(request.getRequestId())){
                return new MediaResponse(MediaStatus.REQUESTID_ISNULL,request);
            }
            if(ObjectUtils.isEmpty(request.getAppId())){
                return new MediaResponse(MediaStatus.APPID_ISNULL,request);
            }
            if(ObjectUtils.isEmpty(request.getAdslotId())){
                return new MediaResponse(MediaStatus.ADSLOT_ISNULL,request);
            }
            DeviceInfo device = request.getDeviceInfo();
            if(ObjectUtils.isEmpty(device)){
                return new MediaResponse(MediaStatus.DEVICE_ISNULL,request);
            }
            if (ObjectUtils.isEmpty(device.getDeviceId())){
                return new MediaResponse(MediaStatus.DEVICEID_ISNULL,request);
            }
            if(ObjectUtils.isEmpty(mediaResourceService.queryByMediaId(request.getAppId()))){
                return new MediaResponse(MediaStatus.APPID_NON_EXISTENT,request);
            }
            AdsTypeInfo adsType = AdsTypeInfoService.queryById(request.getAdslotId());
            if(ObjectUtils.isEmpty(adsType)){
                return new MediaResponse(MediaStatus.ADSLOT_NON_EXISTENT,request);
            }
            if(!adsType.getMediaId().equals(request.getAppId())){
                return new MediaResponse(MediaStatus.BIND_NON_EXISTENT,request);
            }
            PoiInfo poiInfo = poiResourceService.queryByDevice(device.getDeviceId(),request.getAppId());
            if(ObjectUtils.isEmpty(poiInfo)){
                return new MediaResponse(MediaStatus.DEVICE_NON_EXISTENT,request);
            }
            List<MaterialList> materialList = coreUtils.getAdsList(request,adsType,poiInfo);
            return new MediaResponse(MediaStatus.SUCCESS,request,materialList);
        }catch (Exception e){
            e.printStackTrace();
            return new MediaResponse(MediaStatus.EXCEPTION,request);
        }
    }

    ///Y9iV8ybx/ntvdsWpD/000000000095/e26a5b133561478fa5c9926f1ec1a514/d8ecf64f3e4d4975b2c7bd5f74485570"
    @GetMapping("/media/notice/{orderId}/{poiId}/{adType}/{uuid}")
    @ResponseBody
    public MediaResponse notice(@PathVariable String orderId, @PathVariable String poiId, @PathVariable String adType,@PathVariable String uuid) {
        try {
            return coreUtils.notice(orderId,poiId,adType,uuid);
        }catch (Exception e){
            e.printStackTrace();
            return new MediaResponse(MediaStatus.EXCEPTION);
        }
    }
}
