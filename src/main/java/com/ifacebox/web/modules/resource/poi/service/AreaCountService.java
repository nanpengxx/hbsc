package com.ifacebox.web.modules.resource.poi.service;

import com.ifacebox.web.modules.resource.industry.model.count.PoiIndustryInfoTree;
import com.ifacebox.web.modules.resource.poi.dao.AreaCountDao;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class AreaCountService {
    @Resource
    public AreaCountDao areaCountDao;

    public List<PoiIndustryInfoTree> getAreaTree(PoiInfo poiQuery) {
        //查询省份集合
        List<PoiIndustryInfoTree> list = areaCountDao.getProvinceCount(poiQuery);
        for(PoiIndustryInfoTree root:list){
            //查询城市集合
            List<PoiIndustryInfoTree> cityList = areaCountDao.getCityCount(poiQuery,root.getCityName());
            root.setChildren(cityList);
            for(PoiIndustryInfoTree city:cityList){
                city.setChildren( areaCountDao.getCountyCount(poiQuery,root.getCityName(),city.getCityName()));
            }
        }
        return list;
    }
}
