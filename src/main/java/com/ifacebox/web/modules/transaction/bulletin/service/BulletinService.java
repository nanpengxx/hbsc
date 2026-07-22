package com.ifacebox.web.modules.transaction.bulletin.service;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.transaction.bulletin.controller.BulletinController;
import com.ifacebox.web.modules.transaction.bulletin.dao.BulletinDao;
import com.ifacebox.web.modules.transaction.bulletin.model.AreaData;
import com.ifacebox.web.modules.transaction.bulletin.model.BulletinData;
import com.ifacebox.web.modules.transaction.bulletin.model.PoiInfoDown;
import com.ifacebox.web.modules.transaction.material.dao.MaterialWebDao;
import com.ifacebox.web.modules.transaction.order.dao.OrderInfoDao;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderMonitorService;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

@Service
public class BulletinService {
    @Resource
    public BulletinDao bulletinDao;
    @Resource
    public OrderInfoDao orderInfoDao;
    @Resource
    public MaterialWebDao materialWebDao;
    @Resource
    public OrderMonitorService orderMonitorService;

    public BulletinData getBulletinData(BulletinData bulletinArg) {
        if(ObjectUtil.isEmpty(bulletinArg.getPage())){
            bulletinArg.setPage(1);
        }
        BulletinData result =  new BulletinData();
        OrderInfo orderInfo = orderInfoDao.getOrderById(bulletinArg.getOrderId());
        result.setMaterialInfo(materialWebDao.queryById(orderInfo.getMaterialId()));
        result.setOrderProgress(orderMonitorService.queryProgress(bulletinArg.getOrderId()));
        //没有省级参数,默认统计省级别数据
        if(ObjectUtils.isEmpty(bulletinArg.getProvince())){
            result.setAreaData(bulletinDao.getProvinceAreaData(bulletinArg));
        }else{
            if(Arrays.asList(BulletinController.specialCity.split(",")).contains(bulletinArg.getProvince())){
                result.setAreaData(bulletinDao.getCountyAreaData(bulletinArg));
            }else{
                result.setAreaData(bulletinDao.getCityAreaData(bulletinArg));
            }
        }
        result.setPoiList(bulletinDao.getPoiList(bulletinArg));
        result.setPoiCount(bulletinDao.getPoiCount(bulletinArg));
        result.setPoiAreaCount(bulletinDao.getPoiCountByProvince(bulletinArg));
        result.setPhotoList(bulletinDao.getPhotoListByOrderId(bulletinArg.getOrderId()));
        return result;
    }

    public List<AreaData> getMapData(BulletinData bulletinArg, boolean flag) {
        if(flag){
            return this.getCountyMap(bulletinArg);
        }else{
            return this.getCityMap(bulletinArg);
        }
    }

    private List<AreaData> getCityMap(BulletinData bulletinArg) {
        return bulletinDao.getCityMap(bulletinArg);
    }

    private List<AreaData> getCountyMap(BulletinData bulletinArg) {
        return bulletinDao.getCountyMap(bulletinArg);
    }

    public List<OrderInfo> getAllOrder(OrderInfo orderInfo) {
        return bulletinDao.getAllOrder(orderInfo);
    }

    public List<PoiInfo> getAllTerminal(PoiInfo poiInfo) {
        return bulletinDao.getAllTerminal(poiInfo);
    }

    public boolean savePhoto(PoiInfo poiInfo) {
        return !ObjectUtils.isEmpty(bulletinDao.savePhoto(poiInfo));
    }

    public PoiInfo queryPhotoById(String id) {
        return bulletinDao.queryPhotoById(id);
    }

    public boolean deletePhoto(String id) {
        return !ObjectUtils.isEmpty(bulletinDao.deletePhoto(id));
    }

    public List<PoiInfo> queryPhoto(PoiInfo poiInfo) {
        return bulletinDao.queryPhoto(poiInfo);
    }

    public boolean photoStatus(PoiInfo poiInfo) {
        return !ObjectUtils.isEmpty(bulletinDao.photoStatus(poiInfo));
    }

    public List<PoiInfoDown> getPoiList(BulletinData bulletinArg){
        return bulletinDao.getPoiListAll(bulletinArg);
    }
}
