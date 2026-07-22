package com.ifacebox.web.modules.cms.service;


import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.modules.cms.dao.CmsContentInfoDao;
import com.ifacebox.web.modules.cms.dao.CmsModuleInfoDao;
import com.ifacebox.web.modules.cms.model.CmsModuleInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class CmsModuleInfoService {

    @Resource
    private CmsModuleInfoDao cmsModuleInfoDao;
    @Resource
    private CmsContentInfoDao cmsContentInfoDao;

    public Integer save(CmsModuleInfo cmsModuleInfo) {
        return cmsModuleInfoDao.save(cmsModuleInfo);
    }

    public Integer edit(CmsModuleInfo cmsModuleInfo) {
        return cmsModuleInfoDao.edit(cmsModuleInfo);
    }

    public List<CmsModuleInfo> queryByModuleId(Integer index, Integer parentId, String status) {
        CmsModuleInfo cmi = cmsModuleInfoDao.queryRowIndex(index, status);
        return createTree(cmsModuleInfoDao.queryByParentIdAndStatus(cmi.getId(), status), status);
    }

    public List<CmsModuleInfo> queryByParentId(Integer parentId) {
        return createTree(cmsModuleInfoDao.queryByParentId(parentId, null), null);
    }

    public List<CmsModuleInfo> queryByModuleId1(Integer moduleId, Integer parentId) {
        return createTree1(cmsModuleInfoDao.queryByParentId(0, null));
    }

    public Integer findTheFirstId(Integer index) {
        CmsModuleInfo cmi = cmsModuleInfoDao.queryRowIndex(index, "1");
        List<CmsModuleInfo> cmsList = cmsModuleInfoDao.queryByParentId(cmi.getId(), "1");
        //没有子节点返回父节点ID;
        if (ObjectUtil.isEmpty(cmsList)) {
            return cmi.getId();
        }
        for (CmsModuleInfo cmi1 : cmsList) {
            List<CmsModuleInfo> cmsList1 = cmsModuleInfoDao.queryByParentId(cmi1.getId(), "1");
            if (ObjectUtil.isEmpty(cmsList1)) {
                return cmi1.getId();
            }
            for (CmsModuleInfo cmi2 : cmsList1) {
                List<CmsModuleInfo> cmsList2 = cmsModuleInfoDao.queryByParentId(cmi2.getId(), "1");
                if (ObjectUtil.isEmpty(cmsList2)) {
                    return cmi2.getId();
                }
                List<CmsModuleInfo> cmsList3 = cmsModuleInfoDao.queryByParentId(cmi2.getId(), "1");
                if (ObjectUtil.isEmpty(cmsList3)) {
                    return cmi2.getId();
                }
                for (CmsModuleInfo cmi3 : cmsList3) {
                    return cmi3.getId();
                }
            }
        }
        return cmi.getId();
    }

    public List<CmsModuleInfo> createTree1(List<CmsModuleInfo> list) {
        if (ObjectUtil.isEmpty(list)) {
            return list;
        }
        //构造第二级菜单
        for (CmsModuleInfo cms : list) {
            if (ObjectUtil.isEmpty(cms.getChildren())) {
                cms.setChildren(cmsModuleInfoDao.queryByParentId(cms.getId(), null));
            }
        }
        //构造第三级目录
        for (CmsModuleInfo cms : list) {
            if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                for (CmsModuleInfo cms2 : cms.getChildren()) {
                    cms2.setChildren(cmsModuleInfoDao.queryByParentId(cms2.getId(), null));
                }
            }
        }
        //构造第四级目录
        for (CmsModuleInfo cms : list) {
            if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                for (CmsModuleInfo cms2 : cms.getChildren()) {
                    if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                        for (CmsModuleInfo cms3 : cms2.getChildren()) {
                            cms3.setChildren(cmsModuleInfoDao.queryByParentId(cms3.getId(), null));
                        }
                    }
                }
            }
        }
        CmsModuleInfo cmsModuleInfo = new CmsModuleInfo();
        cmsModuleInfo.setId(0);
        cmsModuleInfo.setName("顶级菜单");
        cmsModuleInfo.setChildren(list);
        List reList = new ArrayList<>();
        reList.add(cmsModuleInfo);
        return reList;
    }

    public List<CmsModuleInfo> createTree(List<CmsModuleInfo> list, String status) {
        if (ObjectUtil.isEmpty(list)) {
            return list;
        }
        //构造第二级菜单
        for (CmsModuleInfo cms : list) {
            if (ObjectUtil.isEmpty(cms.getChildren())) {
                cms.setChildren(cmsModuleInfoDao.queryByParentId(cms.getId(), status));
            }
        }
        //构造第三级目录
        for (CmsModuleInfo cms : list) {
            if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                for (CmsModuleInfo cms2 : cms.getChildren()) {
                    cms2.setChildren(cmsModuleInfoDao.queryByParentId(cms2.getId(), status));
                }
            }
        }
        //构造第四级目录
        for (CmsModuleInfo cms : list) {
            if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                for (CmsModuleInfo cms2 : cms.getChildren()) {
                    if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                        for (CmsModuleInfo cms3 : cms2.getChildren()) {
                            cms3.setChildren(cmsModuleInfoDao.queryByParentId(cms3.getId(), status));
                        }
                    }
                }
            }
        }
        return list;
    }

    public boolean isLastLevel(Integer parentId) {
        CmsModuleInfo cmsModuleInfo = cmsModuleInfoDao.selectOneById(parentId);
        if (ObjectUtil.isNotEmpty(cmsModuleInfo)) {
            if (cmsModuleInfo.getParentId() == 0) {
                return false;
            }
        } else {
            return false;
        }
        CmsModuleInfo cmsModuleInfo1 = cmsModuleInfoDao.selectOneById(cmsModuleInfo.getParentId());
        if (ObjectUtil.isNotEmpty(cmsModuleInfo1)) {
            if (cmsModuleInfo1.getParentId() == 0) {
                return false;
            }
        } else {
            return false;
        }

        CmsModuleInfo cmsModuleInfo2 = cmsModuleInfoDao.selectOneById(cmsModuleInfo1.getParentId());
        if (ObjectUtil.isNotEmpty(cmsModuleInfo2)) {
            return cmsModuleInfo2.getParentId() != 0;
        }
        return true;
    }

    @Transactional
    public Integer delete(Integer id) {
        //删除内容ID
        cmsContentInfoDao.delByModuleId(id);
        return cmsModuleInfoDao.delete(id);
    }

    public CmsModuleInfo selectOneByParentId(Integer parentId) {
        return cmsModuleInfoDao.selectOneByParentId(parentId);
    }

}
