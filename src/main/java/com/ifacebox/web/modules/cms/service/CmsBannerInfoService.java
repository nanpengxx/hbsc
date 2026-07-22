package com.ifacebox.web.modules.cms.service;

import com.ifacebox.web.modules.cms.dao.CmsBannerInfoDao;
import com.ifacebox.web.modules.cms.model.CmsBannerInfo;
import com.ifacebox.web.modules.cms.model.CmsFileInfoQuery;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class CmsBannerInfoService {

    @Resource
    private CmsBannerInfoDao cmsBannerInfoDao;

    public List<CmsBannerInfo> queryAll(CmsFileInfoQuery cmsFileInfoQuery) {
        return cmsBannerInfoDao.queryAll(cmsFileInfoQuery);
    }

    public Long total(CmsFileInfoQuery cmsFileInfoQuery) {
        return cmsBannerInfoDao.total(cmsFileInfoQuery);
    }

    public Integer save(CmsBannerInfo cmsBannerInfo) {
        return cmsBannerInfoDao.save(cmsBannerInfo);
    }

    public Integer edit(CmsBannerInfo cmsBannerInfo) {
        return cmsBannerInfoDao.edit(cmsBannerInfo);
    }

    public Integer deleteById(Integer id) {
        return cmsBannerInfoDao.deleteById(id);
    }
}
