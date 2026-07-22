package com.ifacebox.web.modules.resource.price.service;

import com.ifacebox.web.modules.resource.price.dao.PriceRuleDao;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.List;

@Service
public class PriceRuleService {
    @Resource
    public PriceRuleDao priceRuleDao;

    public Long total(PoiPrice poiPriceQuery) {
        return priceRuleDao.total(poiPriceQuery);
    }

    public List<PoiPrice> queryPrice(PoiPrice poiPriceQuery) {
        return priceRuleDao.queryPrice(poiPriceQuery);
    }

    public boolean saveRule(PoiPrice poiPrice) {
        return priceRuleDao.saveRule(poiPrice)>0;
    }

    public boolean editRule(PoiPrice poiPrice) {
        return priceRuleDao.editRule(poiPrice)>0;
    }

    public boolean delete(String id) {
        return !ObjectUtils.isEmpty(priceRuleDao.delete(id));
    }
    public List<PoiPrice> queryAllRule() {
        return priceRuleDao.queryAllRule();
    }

}
