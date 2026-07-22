package com.ifacebox.web.media.service;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.jobs.NoticeJob;
import com.ifacebox.web.media.dao.MediaOrderDao;
import com.ifacebox.web.media.model.MaterialList;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.beans.Transient;
import java.util.List;

@Service
public class MediaOrderService {
    @Resource
    public MediaOrderDao mediaOrderDao;
    @Resource
    public NoticeJob noticeJob;

    public List<OrderInfo> queryList(OrderInfo orderInfo,MasterUser user) {
        return mediaOrderDao.queryList(orderInfo,user.getId());
    }

    public Long queryTotal(OrderInfo orderInfo, MasterUser user) {
        return mediaOrderDao.queryTotal(orderInfo,user.getId());
    }
    @Transactional
    public boolean examine(OrderInfo orderInfo, MasterUser masterUser) {
        return !ObjectUtils.isEmpty(mediaOrderDao.examine(orderInfo,masterUser.getId()));
    }

    public Long queryExResultTotal(OrderInfo orderInfo) {
        return mediaOrderDao.queryExResultTotal(orderInfo);
    }

    public List<OrderInfo> queryExResultList(OrderInfo orderInfo) {
        return mediaOrderDao.queryExResultList(orderInfo);
    }

    public boolean judge(OrderInfo orderInfo) {
        return mediaOrderDao.judge(orderInfo)==0;
    }

    public List<MaterialList> queryMediaOrderList(String poiId, String type){
        return mediaOrderDao.queryMediaOrderList(poiId,type);
    };

    public List<OrderInfo> queryMediaOrderById(String orderId){
        return mediaOrderDao.queryMediaOrderById(orderId);
    }

    public boolean updateNotice(String[] args, int value) {
        String orderId = noticeJob.getOrderId(args);
        String poiId = noticeJob.getPoiId(args);
        String adType= noticeJob.getAdType(args);
        String time = noticeJob.getTime(args);
        if(!updateNoticeLog(orderId,poiId,adType,time,value)){
            return insertNoticeLog(orderId,poiId,adType,time,value);
        }
        return true;
    };

    public boolean updateNoticeLog(String orderId, String poiId, String adType, String time, int value) {
        return mediaOrderDao.updateNoticeLog(orderId,poiId,adType,time,value)>0;
    }

    public boolean insertNoticeLog(String orderId, String poiId, String adType, String time,int value) {
        return mediaOrderDao.insertNoticeLog(orderId,poiId,adType,time,value)>0;
    }

}
