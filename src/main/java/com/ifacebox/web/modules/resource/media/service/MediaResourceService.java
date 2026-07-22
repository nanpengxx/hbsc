package com.ifacebox.web.modules.resource.media.service;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.modules.resource.media.dao.MediaResourceDao;
import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.List;
@Service
public class MediaResourceService {
 @Resource
 public MediaResourceDao mediaResourceDao;

 public List<MediaInfo> query(MediaInfo mediaInfo) {
     //用户Id,不为空,需要查询当前用户所绑定的媒体
     if(mediaInfo.getUserId()!=null && !mediaInfo.getUserId().isEmpty()){
         List<MediaInfo> result = mediaResourceDao.queryByUser(mediaInfo);
         for(MediaInfo media:result){
             media.setLAY_CHECKED(true);
         }
         return result;
     }else{
         return mediaResourceDao.query(mediaInfo);
     }
 }

 public MediaInfo queryById(String appId){
    return mediaResourceDao.queryByMediaId(appId);
 }

 public Long total(MediaInfo mediaInfo) {
     //用户Id,不为空,需要查询当前用户所绑定的媒体
     if(mediaInfo.getUserId()!=null && !mediaInfo.getUserId().isEmpty()){
         return mediaResourceDao.totalByUser(mediaInfo);
     }else{
         return mediaResourceDao.total(mediaInfo);
     }
 }

 public List<MediaInfo> queryNode() {
    return mediaResourceDao.queryNode();
 };
 public List<MediaInfo> queryBindNode(Integer id) {
      return mediaResourceDao.queryBindNode(id);
 }

 public MediaInfo queryByMediaName(String mediaName) { return mediaResourceDao.queryByMediaName(mediaName); }
 public MediaInfo queryByMediaId(String mediaId) { return mediaResourceDao.queryByMediaId(mediaId); }

   public boolean save(MediaInfo mediaInfo) {
    //设置ID
    String mediaId;
    do {
      mediaId = BaseUtils.getUUID(8);
    } while (!ObjectUtils.isEmpty(queryByMediaId(mediaId)));
      mediaInfo.setMediaId(mediaId);
    return mediaResourceDao.save(mediaInfo)>0;
   }

    public boolean edit(MediaInfo mediaInfo) {
     return !ObjectUtils.isEmpty(mediaResourceDao.edit(mediaInfo));
    }

    public boolean delete(String mediaId) {
     return !ObjectUtils.isEmpty(mediaResourceDao.delete(mediaId));
    }

}