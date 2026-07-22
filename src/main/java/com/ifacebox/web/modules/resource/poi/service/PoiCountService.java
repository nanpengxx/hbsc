package com.ifacebox.web.modules.resource.poi.service;


import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import com.ifacebox.web.modules.resource.poi.dao.PoiResourceCountDao;
import com.ifacebox.web.modules.resource.poi.model.PoiAreaMap;
import com.ifacebox.web.modules.resource.poi.model.PoiCountInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class PoiCountService {

    @Resource
    private PoiResourceCountDao poiResourceCountDao;

    public List<PoiCountInfo> countAllByIndustry(){
        return poiResourceCountDao.countAllByIndustry();
    }
    public PoiCountInfo countAll(){
        return poiResourceCountDao.countAll();
    }
    public List<PoiCountInfo> countAllByProvince(){
        return poiResourceCountDao.countAllByProvince();
    }

    public List<PoiCountInfo> setShortProvince(List<PoiCountInfo> list){
        if(ObjectUtil.isNotEmpty(list)){
            for(PoiCountInfo poiCountInfo:list){
                poiCountInfo.setShortProvince(PoiAreaMap.areaMap.get(poiCountInfo.getProvince()));
            }
        }
        return list;
    }

    /**
     * 设置媒体点位数量和屏幕数量
     * @return
     */
    public List<MediaInfo> formatterMediaInfo(List<MediaInfo> list){
        List<PoiCountInfo> poiCountInfos=poiResourceCountDao.countAllByMediaId();
        if(ObjectUtil.isNotEmpty(list)){
            if(ObjectUtil.isNotEmpty(poiCountInfos)){
                for(MediaInfo mediaInfo:list){
                    for(PoiCountInfo poiCountInfo:poiCountInfos){
                        if(mediaInfo.getMediaId().equals(poiCountInfo.getMediaId())){
                            mediaInfo.setPoiNumber(poiCountInfo.getPoiNum());
                            mediaInfo.setScreenNumber(poiCountInfo.getScreenNum());
                        }
                    }
                }
            }
        }
        return list;
    }

}
