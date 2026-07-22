package com.ifacebox.web.modules.cms_v2.service;

import com.ifacebox.web.modules.cms_v2.dao.ModelInfoDao;
import com.ifacebox.web.modules.cms_v2.model.CmsModelInfo;
import com.ifacebox.web.modules.cms_v2.model.CmsModelInfoQuery;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class CmsModelService {

    @Resource
    private ModelInfoDao modelInfoDao;

    public Integer save(CmsModelInfo cmsModelInfo) {
        return modelInfoDao.save(cmsModelInfo);
    }

    public List<CmsModelInfo> queryByModuleId(String moduleId) {
        return modelInfoDao.queryByModuleId(moduleId);
    }

    public List<CmsModelInfo> queryAllByOrderId(String orderId,String type){
        return modelInfoDao.queryAllByOrderId(orderId,type);
    }

    public Integer edit(CmsModelInfo cmsModelInfo) {
        return modelInfoDao.edit(cmsModelInfo);
    }

    public Integer deleteById(Integer id) {
        return modelInfoDao.deleteById(id);
    }

    public List<CmsModelInfo> queryAll(CmsModelInfoQuery cmsModelInfoQuery) {
        return modelInfoDao.queryAll(cmsModelInfoQuery);
    }

    public Long total(CmsModelInfoQuery cmsModelInfoQuery) {
        return modelInfoDao.total(cmsModelInfoQuery);
    }

    public CmsModelInfo queryByIndex(String index) {
        return modelInfoDao.queryByIndex(index);
    }

    public CmsModelInfo queryById(String id) {
        return modelInfoDao.queryById(id);
    }

    public Boolean queryByModelSortAndImgType(String index, String imgType) {
        return modelInfoDao.queryByModelSortAndImgType(index, imgType) > 0;
    }
}
