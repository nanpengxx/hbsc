package com.ifacebox.web.modules.cms.service;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.modules.cms.dao.CmsContentInfoDao;
import com.ifacebox.web.modules.cms.model.CmsContentInfo;
import com.ifacebox.web.modules.finance.dao.FinanceCountDao;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class CmsContentInfoService {

    @Resource
    private CmsContentInfoDao cmsContentInfoDao;

    public CmsContentInfo queryById(Integer id) {
        return cmsContentInfoDao.queryById(id);
    }

    public Integer save(CmsContentInfo cmsContentInfo) {

        if (ObjectUtil.isEmpty(cmsContentInfoDao.queryByModuleId(cmsContentInfo.getModuleId()))) {
            return cmsContentInfoDao.save(cmsContentInfo);
        }
        return cmsContentInfoDao.edit(cmsContentInfo);

    }

    public CmsContentInfo queryByModuleId(Integer moduleId) {
        return cmsContentInfoDao.queryByModuleId(moduleId);
    }

}
