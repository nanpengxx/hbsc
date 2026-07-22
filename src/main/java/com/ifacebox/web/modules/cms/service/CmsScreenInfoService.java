package com.ifacebox.web.modules.cms.service;

import com.ifacebox.web.modules.cms.dao.FullScreenInfoDao;
import com.ifacebox.web.modules.cms.model.CmsFileInfoQuery;
import com.ifacebox.web.modules.cms.model.FullScreenInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class CmsScreenInfoService {

    @Resource
    private FullScreenInfoDao fullScreenInfoDao;

    public List<FullScreenInfo> queryAll(CmsFileInfoQuery cmsFileInfoQuery) {
        return fullScreenInfoDao.queryAll(cmsFileInfoQuery);
    }

    public Long total(CmsFileInfoQuery cmsFileInfoQuery) {
        return fullScreenInfoDao.total(cmsFileInfoQuery);
    }

    public Integer save(FullScreenInfo fullScreenInfo) {
        return fullScreenInfoDao.save(fullScreenInfo);
    }

    public Integer edit(FullScreenInfo fullScreenInfo) {
        return fullScreenInfoDao.edit(fullScreenInfo);
    }

    public Integer deleteById(Integer id) {
        return fullScreenInfoDao.deleteById(id);
    }


}
