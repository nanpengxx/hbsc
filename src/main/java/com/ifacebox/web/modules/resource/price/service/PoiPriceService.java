package com.ifacebox.web.modules.resource.price.service;

import ch.qos.logback.core.net.SyslogOutputStream;
import com.ifacebox.web.modules.resource.adtype.dao.AdsTypeDao;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.media.dao.MediaResourceDao;
import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import com.ifacebox.web.modules.resource.poi.dao.PoiResourceDao;
import com.ifacebox.web.modules.resource.price.dao.PoiPriceDao;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PoiPriceService {
 @Resource
 public MediaResourceDao mediaResourceDao;
 @Resource
 public PoiResourceDao poiResourceDao;
 @Resource
 public AdsTypeDao adsTypeDao;
 @Resource
 public PoiPriceDao poiPriceDao;

 public PoiPrice queryById(String poiId,String adslotId){return poiPriceDao.queryById(poiId,adslotId);};
 public List<PoiPrice> queryPrice(PoiPrice poiPriceQuery) {
   List<PoiPrice> result = new ArrayList<PoiPrice>();
   //查询有哪些媒体广告位，旗的广告位
   List<MediaInfo> mediaList =  mediaResourceDao.queryNode();
   List<AdsTypeInfo> adsTypeInfoList = adsTypeDao.queryByParentId(AdsTypeInfo.INIT_PARENT_ID);
   Map<String,String> adsTypeMap = new HashMap<>();
   for (AdsTypeInfo adsType:adsTypeInfoList){
       adsTypeMap.put(adsType.getId(),adsType.getTitle());
   }
   //全部广告类型集合
   Map<String,List<AdsTypeInfo>> adslotMap = new HashMap<>();
   for (MediaInfo mediaInfo:mediaList){
       List<AdsTypeInfo> adslotType = adsTypeDao.queryByMedia(mediaInfo.getMediaId());
       adslotMap.put(mediaInfo.getMediaId(),adslotType);
   }
   //点位表
   List<PoiPrice> list = poiResourceDao.queryPrice(poiPriceQuery);
     //遍历点位点位
   for (PoiPrice poi:list){
       //该点位的媒体是否创建广告位
       if (adslotMap.containsKey(poi.getMediaId())){
           List<AdsTypeInfo> adslotList = adslotMap.get(poi.getMediaId());
           for (AdsTypeInfo adslot:adslotList){
               //是否存在
               PoiPrice initPrice = new PoiPrice(poi,adslot.getParentId(),adsTypeMap.get(adslot.getParentId()),adslot.getId(),adslot.getTitle(),null);
               //是否存在定价
               PoiPrice priceInfo = this.queryById(poi.getPoiId(),adslot.getId());
                if (!ObjectUtils.isEmpty(priceInfo)){
                    initPrice.setPrice(priceInfo.getPrice());
                    initPrice.setUpdateUser(priceInfo.getUpdateUser());
                    initPrice.setUpdateTime(priceInfo.getUpdateTime());
                }
               result.add(initPrice);
           }
           if (adslotList.size()==0){
               result.add(poi);
           }
       }else{
           result.add(poi);
       }
   }
   return result;
 }

 public Integer excelTotal(PoiPrice poiPriceQuery){
     Integer result = 0;
     //查询有哪些媒体广告位，旗的广告位
     List<MediaInfo> mediaList =  mediaResourceDao.queryNode();
     List<AdsTypeInfo> adsTypeInfoList = adsTypeDao.queryByParentId(AdsTypeInfo.INIT_PARENT_ID);
     Map<String,String> adsTypeMap = new HashMap<>();
     for (AdsTypeInfo adsType:adsTypeInfoList){
         adsTypeMap.put(adsType.getId(),adsType.getTitle());
     }
     //全部广告类型集合
     Map<String,List<AdsTypeInfo>> adslotMap = new HashMap<>();
     for (MediaInfo mediaInfo:mediaList){
         List<AdsTypeInfo> adslotType = adsTypeDao.queryByMedia(mediaInfo.getMediaId());
         adslotMap.put(mediaInfo.getMediaId(),adslotType);
     }
     //点位表
     List<PoiPrice> list = poiResourceDao.downPriceData(poiPriceQuery);
     //遍历点位点位
     for (PoiPrice poi:list){
         //该点位的媒体是否创建广告位
         if (adslotMap.containsKey(poi.getMediaId())){
             List<AdsTypeInfo> adslotList = adslotMap.get(poi.getMediaId());
             result = result+adslotList.size();
         }else{
             result++;
         }
     }
     return result;
 }

 public Long total(PoiPrice poiPriceQuery) { return poiResourceDao.total(poiPriceQuery);}

 public boolean save(PoiPrice poiPrice) {
        //是否存在定价
     if (ObjectUtils.isEmpty(this.queryById(poiPrice.getPoiId(),poiPrice.getAdslotId()))){
         return !ObjectUtils.isEmpty(poiPriceDao.insert(poiPrice));
     }else{
         return !ObjectUtils.isEmpty(poiPriceDao.update(poiPrice));
     }
 }

    public int getBulkPricingTotal(List<AdsTypeInfo> adslotList, PoiPrice poiPrice) {
        int result = 0;
        if (ObjectUtils.isEmpty(poiPrice.getAdslotId())){
            for (AdsTypeInfo adslot : adslotList){
                poiPrice.setMediaId(adslot.getMediaId());
                List<PoiPrice> poiList = poiResourceDao.bulkPricingList(poiPrice);
                if (result==0){
                    result = poiList.size();
                }else{
                    result = result+poiList.size();
                }
            }
        }else{
            AdsTypeInfo adslotInfo = adsTypeDao.queryById(poiPrice.getAdslotId());
            poiPrice.setMediaId(adslotInfo.getMediaId());
            List<PoiPrice> poiList = poiResourceDao.bulkPricingList(poiPrice);
                result = poiList.size();
        }
        return result;
    }
}