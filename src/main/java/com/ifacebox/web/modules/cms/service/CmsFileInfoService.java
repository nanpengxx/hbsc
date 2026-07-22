package com.ifacebox.web.modules.cms.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.cms.dao.CmsFileInfoDao;
import com.ifacebox.web.modules.cms.model.CmsFileInfo;
import com.ifacebox.web.modules.cms.model.CmsFileInfoQuery;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class CmsFileInfoService {

    @Resource
    private CmsFileInfoDao cmsFileInfoDao;
    @Resource
    private OsConfig osConfig;

    public List<CmsFileInfo> queryAll(CmsFileInfoQuery cmsFileInfoQuery) {
        return formatter(cmsFileInfoDao.queryAll(cmsFileInfoQuery));
    }

    public List<CmsFileInfo> formatter(List<CmsFileInfo> list) {
        if (ObjectUtil.isEmpty(list)) {
            return list;
        }
        for (CmsFileInfo cmsFileInfo : list) {
            if (StrUtil.isNotEmpty(cmsFileInfo.getFileUrl())) {
                cmsFileInfo.setFileUrl(osConfig.suffixUrl + cmsFileInfo.getFileUrl());
            }
        }
        return list;
    }

    public Long total(CmsFileInfoQuery cmsFileInfoQuery) {
        return cmsFileInfoDao.total(cmsFileInfoQuery);
    }

    public Integer save(CmsFileInfo cmsFileInfo) {
        return cmsFileInfoDao.save(cmsFileInfo);
    }

    public Integer edit(CmsFileInfo cmsFileInfo) {
        return cmsFileInfoDao.edit(cmsFileInfo);
    }

    public CmsFileInfo queryById(Integer id) {
        return cmsFileInfoDao.queryById(id);
    }

    public Integer deleteById(Integer id) {
        return cmsFileInfoDao.deleteById(id);
    }


}
