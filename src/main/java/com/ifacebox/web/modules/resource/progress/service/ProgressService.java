package com.ifacebox.web.modules.resource.progress.service;

import com.ifacebox.web.modules.resource.progress.dao.ProgressDao;
import com.ifacebox.web.modules.resource.progress.model.Progress;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
@Service
public class ProgressService {
 @Resource
 public ProgressDao progressDao;

 public boolean jobLog(Progress progress){
  if (ObjectUtils.isEmpty(this.findById(progress.getJobId()))){
    return !ObjectUtils.isEmpty(progressDao.insert(progress));
  }else{
    return !ObjectUtils.isEmpty(progressDao.update(progress));
  }
 }

 public Progress findById(String id){
  return progressDao.findById(id);
 };

}