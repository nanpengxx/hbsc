package com.ifacebox.web.modules.resource.poi.service;

import com.ifacebox.web.modules.resource.poi.dao.PoiResourceDao;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

@Service
public class PoiResourceService {

    @Resource
    private PoiResourceDao poiResourceDao;

    public Long total(PoiInfo poiQuery) {
        return poiResourceDao.total(poiQuery);
    }

    public List<PoiInfo> query(PoiInfo poiQuery) {
        return poiResourceDao.query(poiQuery);
    }
    public List<PoiPrice> queryPrice(PoiPrice poiPrice) {
        return poiResourceDao.queryPrice(poiPrice);
    }
    public List<PoiPrice> bulkPricingList(PoiPrice poiPrice) {
        return poiResourceDao.bulkPricingList(poiPrice);
    }
    public List<PoiInfo> downData(PoiInfo poiQuery) {
        return poiResourceDao.downData(poiQuery);
    }

    public List<PoiPrice> downPriceData(PoiPrice poiQuery) {
        return poiResourceDao.downPriceData(poiQuery);
    }


    public PoiInfo queryExcel(PoiInfo poiQuery){
        return poiResourceDao.queryExcel(poiQuery);
    }

    private PoiInfo queryDevice(PoiInfo excelP) {
        return poiResourceDao.queryByDeviceId(excelP);
    }

    public PoiInfo queryByPoiId(String poiId) {return poiResourceDao.queryByPoiId(poiId);}

    public PoiInfo queryByDevice(String deviceId,String mediaId) {return poiResourceDao.queryByDevice(deviceId,mediaId);}

    public boolean updateExcel(PoiInfo p) {
        return !ObjectUtils.isEmpty(poiResourceDao.updateExcel(p));
    }
    public boolean updatePoi(PoiInfo fromP) {
        return !ObjectUtils.isEmpty(poiResourceDao.updatePoi(fromP));
    }
    public boolean updatePoiPhoto(PoiInfo fromP) {
        return !ObjectUtils.isEmpty(poiResourceDao.updatePoiPhoto(fromP));
    }
    public boolean insertExcel(PoiInfo p) {
        return !ObjectUtils.isEmpty(poiResourceDao.insertExcel(p));
    }

    public boolean saveExcel(PoiInfo excelP, PoiInfo fromP) {
        //是否存在点位，有则更新，无责添加
        excelP.setMediaId(fromP.getMediaId());
        excelP.setIndustryId(fromP.getIndustryId());
        excelP.setSceneId(fromP.getSceneId());
        excelP.setPoiId(getPoiId(excelP));
        PoiInfo dbPoi = this.queryByPoiId(excelP.getPoiId());
        if (!ObjectUtils.isEmpty(dbPoi)){
            return this.updateExcel(excelP);
        }else{
            return this.insertExcel(excelP);
        }
    }

    public boolean delete(Integer[] id) {
        for (int i = 0; id != null && i < id.length; i++) {
            if (!this.delete(id[i])) {
                return false;
            }
        }
        return true;
    }

    public boolean delete(Integer id) {
        return !ObjectUtils.isEmpty(poiResourceDao.delete(id));
    }

    public boolean plDelete(PoiInfo poiInfo) {
        return !ObjectUtils.isEmpty(poiResourceDao.plDelete(poiInfo));
    }

    public List<PoiInfo> getPoiLabel() {
        return poiResourceDao.getPoiLabel();
    }

    public void updateLabel() {
        List<PoiInfo> labelList = this.getPoiLabel();
        //删除全部标签库
        poiResourceDao.delLabel();
        for(PoiInfo labelPoi:labelList){
            String labelStr = labelPoi.getPoiLabel();
            if(labelStr.contains(":")){
                String[] group = labelStr.split(";");
                for(String labels:group){
                    String[] label = labels.split(":");
                    if(label.length!=2){
                        continue;
                    }
                    //是否有了,无则添加
                    if(poiResourceDao.haveLabel(label[0],label[1])==0){
                        poiResourceDao.insertLabel(label[0],label[1]);
                    }
                }
            }
        }
    }
    public List<PoiInfo> queryLabelRoot() {
        return poiResourceDao.queryLabelRoot();
    }

    public List<PoiInfo> queryByLabelList(String parentName) {
        return poiResourceDao.queryByLabelList(parentName);
    }

    public String getPoiId(PoiInfo poiInfo){
        String str = poiInfo.getProvince()
                +poiInfo.getCity()
                +poiInfo.getCounty()
                +poiInfo.getMediaId()
                +poiInfo.getIndustryId()
                +poiInfo.getSceneId()
                +poiInfo.getPoiName()
                +poiInfo.getDeviceId();
        return getMd5(str);
    }

    public static String getMd5(String plainText){
        byte[] secretBytes = null;
        try {
            secretBytes = MessageDigest.getInstance("md5").digest(
                    plainText.getBytes());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("没有这个md5算法！");
        }
        String md5code = new BigInteger(1, secretBytes).toString(16);
        for (int i = 0; i < 32 - md5code.length(); i++) {
            md5code = "0" + md5code;
        }
        return md5code;
    }
}
