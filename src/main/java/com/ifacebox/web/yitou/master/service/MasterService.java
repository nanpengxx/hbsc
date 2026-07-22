package com.ifacebox.web.yitou.master.service;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.wexinpay.model.WxUserInfo;
import org.springframework.stereotype.Service;
import com.ifacebox.web.yitou.master.dao.MasterDao;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.Random;

@Service
public class MasterService {

    @Resource
    private MasterDao masterDao;

    @Transactional(rollbackFor = Exception.class)
    public boolean register(MasterUser masterUser) {
        if(StringUtils.isEmpty(masterUser.getCommissionRate())){
            masterUser.setCommissionRate("0");
        }
        if (!ObjectUtils.isEmpty(masterDao.save(masterUser))) {
            //创建,自己的邀请码
            return addRecommendCode(masterUser);
        }
        return false;
    }

    public boolean addRecommendCode(MasterUser masterUser){
        return !ObjectUtils.isEmpty(masterDao.addRecommendCode(this.getRecommendCode(),masterUser.getUsername()));
    }

    public String getRecommendCode(){
        while (true){
            try {
                String str = (new Random().nextDouble()+"").substring(2,10);
                if(ObjectUtils.isEmpty(masterDao.getRecommendModel(str))){
                    return str;
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    public MasterUser getRecommendModel(String str){
        return masterDao.getRecommendModel(str);
    }

    public MasterUser getRecommendModelByName(String str){
        return masterDao.getRecommendModelByName(str);
    }

    public boolean bindWx(WxUserInfo wxUserInfo) {
        return masterDao.bindWx(wxUserInfo)>0;
    }

    public WxUserInfo getWxBindUser(Integer userId) {
        return masterDao.getWxBindUser(userId);
    }

    public boolean delBind(Integer userId) {
        return masterDao.delBind(userId)>0;
    }

    public WxUserInfo getBindInfoByOppeId(String openId) {
        return masterDao.getBindInfoByOppeId(openId);
    }
}
