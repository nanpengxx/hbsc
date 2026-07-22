package com.ifacebox.web.media.utils;

import com.ifacebox.web.common.config.OssConfig;
import com.ifacebox.web.common.manager.JedisManager;
import com.ifacebox.web.media.model.MaterialList;
import com.ifacebox.web.media.model.MediaRequest;
import com.ifacebox.web.media.model.MediaResponse;
import com.ifacebox.web.media.model.MediaStatus;
import com.ifacebox.web.media.service.MediaOrderService;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class CoreUtils extends BaseUtils {
    public static Integer ADS_LIST_DB_INDEX = 101;
    public static Integer ORDER_NOTICE_DB_INDEX = 102;
    public static Integer ORDER_NOTICE_DB_INDEX_TEMP = 103;
    public static Integer ORDER_NOTICE_DB_INDEX_LOCK = 104;

    public static String ADS_LIST_BASE_KEY = "QLP_ADS_LIST_";
    public static String NULL_FLAG = "QLP_ORDER_IS_NUL";
    public static String CONNECT_FLAG = "&_";
    @Value("${config.onLineAds.noticeUrl}")
    public String noticeUrl;
    @Value("${config.onLineAds.expirationTime}")
    public int expirationTime;

    @Resource
    public JedisManager jedisManager;
    @Resource
    public MediaOrderService mediaOrderService;
    @Resource
    public OssConfig ossConfig;

    public List<MaterialList> getAdsList(MediaRequest request, AdsTypeInfo adsTypeInfo,PoiInfo poiInfo) throws Exception {
        String key = ADS_LIST_BASE_KEY+request.getAppId()+request.getAdslotId()+request.getDeviceInfo().getDeviceId();
        //String json = jedisManager.getValue(key,ADS_LIST_DB_INDEX);
        String json = null;
        if(ObjectUtils.isEmpty(json)){
            return adsListFormat(getAdsListByDb(adsTypeInfo,key,poiInfo),poiInfo,adsTypeInfo);
        }else{
            if(json.equals(NULL_FLAG)){
                return new ArrayList<>();
            }else{
                return adsListFormat(serializeUtils.jsonToList(json,MaterialList.class),poiInfo,adsTypeInfo);
            }
        }
    }

    public List<MaterialList> getAdsListByDb(AdsTypeInfo adsTypeInfo, String key, PoiInfo poiInfo) throws Exception {
        List<MaterialList> list = mediaOrderService.queryMediaOrderList(poiInfo.getPoiId(), adsTypeInfo.getParentId());
        if (list.size() > 0) {
            jedisManager.setValue(key, serializeUtils.listToJson(list), ADS_LIST_DB_INDEX);
        } else {
            jedisManager.setValue(key, NULL_FLAG, ADS_LIST_DB_INDEX);
        }
        return list;
    }

    public List<MaterialList> adsListFormat(List<MaterialList> list,PoiInfo poiInfo,AdsTypeInfo adsTypeInfo) throws Exception {
        for(MaterialList materialList:list){
            materialList.setExpirationTime(System.currentTimeMillis()+ 60L *1000*expirationTime);
            materialList.setMaterialUrl("https://"+ossConfig.getOssAdsPath()+"."+ossConfig.getOssDownPath()+"/"+materialList.getMaterialUrl());
            String key = materialList.getOrderId()+"/"+ poiInfo.getPoiId()+"/"+adsTypeInfo.getParentId()+"/"+BaseUtils.getUUID();
            //设置过期时间
            jedisManager.expire(key,"1",ORDER_NOTICE_DB_INDEX_TEMP,expirationTime*60);
            materialList.setNoticeUrl(noticeUrl+"media/notice/"+key);
        }
        return list;
    }
    /**
     *
     * @return true 有效展现,并记录.false:无效展现
     */
    public boolean isValid(String key) throws Exception {
        return jedisManager.exists(key,ORDER_NOTICE_DB_INDEX_TEMP);
    }

    public MediaResponse notice(String orderId,String poiId, String adType, String uuid) throws Exception {
        String key = orderId+"/"+poiId+"/"+adType+"/"+uuid;
        if (!isValid(key)) {
            return new MediaResponse(MediaStatus.INVALID_NOTICE);
        }
        //删除临时key
        jedisManager.delKey(key,ORDER_NOTICE_DB_INDEX_TEMP);
        String logKey = orderId+CONNECT_FLAG+poiId+CONNECT_FLAG+adType+CONNECT_FLAG+dateFormat(new Date(),"yyyy-MM-dd");
        //Redis累计
        jedisManager.SeqGenerator(logKey,ORDER_NOTICE_DB_INDEX);
        return new MediaResponse(MediaStatus.SUCCESS);
    }
}
