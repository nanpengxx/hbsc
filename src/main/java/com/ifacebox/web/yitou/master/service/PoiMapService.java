package com.ifacebox.web.yitou.master.service;

import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import com.ifacebox.web.yitou.master.dao.PoiMapDao;

import java.util.List;

@Service
public class PoiMapService {
    @Resource
    private PoiMapDao poiMapDao;

    public List<PoiPrice> getPoiMap(PoiPrice poiQuery){
       return poiMapDao.getPoiMap(poiQuery);
    }
}
