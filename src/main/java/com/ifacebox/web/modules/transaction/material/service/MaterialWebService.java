package com.ifacebox.web.modules.transaction.material.service;

import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.transaction.material.dao.MaterialWebDao;
import com.ifacebox.web.modules.transaction.material.model.MaterialInfo;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.List;

@Service
public class MaterialWebService  {

    @Resource
    public MaterialWebDao materialWebDao;

    public boolean save(MaterialInfo materialInfo, UserAgent userAgent) {
        materialInfo.setCreateUser(userAgent.getMasterUser().getId());
        return !ObjectUtils.isEmpty(materialWebDao.save(materialInfo));
    }

    public Long total(MaterialInfo materialInfo) {
        return materialWebDao.total(materialInfo);
    }

    public List<MaterialInfo> query(MaterialInfo materialInfo) {
        return materialWebDao.query(materialInfo);
    }

    public boolean delete(Integer id) {
        return !ObjectUtils.isEmpty(materialWebDao.delete(id));
    }

    public MaterialInfo queryById(Integer id) {
        return materialWebDao.queryById(id);
    }

    public boolean examine(MaterialInfo materialInfo) {
        return !ObjectUtils.isEmpty(materialWebDao.examine(materialInfo));
    }

    public boolean updateCreative(MaterialInfo materialInfo) {
        return !ObjectUtils.isEmpty(materialWebDao.updateCreative(materialInfo));
    }
}
