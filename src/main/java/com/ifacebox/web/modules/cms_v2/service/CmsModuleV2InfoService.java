package com.ifacebox.web.modules.cms_v2.service;

import cn.hutool.core.util.EscapeUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.modules.cms.dao.CmsBannerInfoDao;
import com.ifacebox.web.modules.cms.dao.CmsContentInfoDao;
import com.ifacebox.web.modules.cms.dao.CmsModuleInfoDao;
import com.ifacebox.web.modules.cms.model.CmsContentInfo;
import com.ifacebox.web.modules.cms.model.CmsModuleInfo;
import com.ifacebox.web.modules.cms_v2.dao.CmsModuleV2InfoDao;
import com.ifacebox.web.modules.cms_v2.dao.ModelInfoDao;
import com.ifacebox.web.modules.cms_v2.model.CmsModelInfo;
import com.ifacebox.web.modules.cms_v2.model.CmsModuleV2Info;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class CmsModuleV2InfoService {

    @Resource
    private CmsModuleV2InfoDao cmsModuleV2InfoDao;

    @Resource
    private CmsContentInfoDao cmsContentInfoDao;

    @Resource
    private ModelInfoDao modelInfoDao;

    public Integer save(CmsModuleV2Info cmsModuleInfo) {
        return cmsModuleV2InfoDao.save(cmsModuleInfo);
    }

    public Integer edit(CmsModuleV2Info cmsModuleInfo) {
        return cmsModuleV2InfoDao.edit(cmsModuleInfo);
    }

    public List<CmsModuleV2Info> queryByModuleId(Integer index, Integer parentId, String status,String type) {
        CmsModuleInfo cmi = cmsModuleV2InfoDao.queryRowIndex(index, status,type);
        return createTree(cmsModuleV2InfoDao.queryByParentIdAndStatus(cmi.getId(), status), status,type);
    }

    public List<CmsModuleV2Info> queryByModuleId(String modelId) {

        List<CmsModuleV2Info> list = appendCmsContent(cmsModuleV2InfoDao.queryByModuleIdExParent(modelId));
        return list;
    }

    public List<CmsModuleV2Info> appendCmsContent(List<CmsModuleV2Info> list) {
        if (ObjectUtil.isEmpty(list)) {
            return list;
        }
        for (CmsModuleV2Info cmsModuleV2Info : list) {
            CmsContentInfo cmsContentInfoLevel1 = cmsContentInfoDao.queryByModuleId(cmsModuleV2Info.getId());
            if(ObjectUtil.isNotEmpty(cmsContentInfoLevel1)){
                if (StrUtil.isNotEmpty(cmsContentInfoLevel1.getContent())) {
                    cmsContentInfoLevel1.setContent(EscapeUtil.unescapeHtml4(cmsContentInfoLevel1.getContent()));
                }
                cmsModuleV2Info.setCmsContentInfo(cmsContentInfoLevel1);
            }
            cmsModuleV2Info.setModelInfoList(modelInfoDao.queryByModuleId(cmsModuleV2Info.getId() + ""));
            if (ObjectUtil.isNotEmpty(cmsModuleV2Info)) {
                if (ObjectUtil.isNotEmpty(cmsModuleV2Info.getChildren())) {
                    for (CmsModuleV2Info cmsModuleV2Info1 : cmsModuleV2Info.getChildren()) {
                        CmsContentInfo cmsContentInfo = cmsContentInfoDao.queryByModuleId(cmsModuleV2Info1.getId());
                        cmsModuleV2Info.setModelInfoList(modelInfoDao.queryByModuleId(cmsModuleV2Info1.getId() + ""));
                        cmsModuleV2Info1.setModelInfoList(modelInfoDao.queryByModuleId(cmsModuleV2Info1.getId() + ""));
                        //html内容进行转义
                        if (ObjectUtil.isNotEmpty(cmsContentInfo)) {
                            if (StrUtil.isNotEmpty(cmsContentInfo.getContent())) {
                                cmsContentInfo.setContent(EscapeUtil.unescapeHtml4(cmsContentInfo.getContent()));
                            }
                        }
                        cmsModuleV2Info1.setCmsContentInfo(cmsContentInfo);
                    }
                }
            }
        }
        return list;
    }

    public List<CmsModuleV2Info> queryByParentId(Integer parentId,String type) {
        return createTree(cmsModuleV2InfoDao.queryByParentId(parentId, null,type), null,type);
    }

    public List<CmsModuleV2Info> queryByModuleId1(Integer moduleId, Integer parentId,String type) {
        return createTree1(cmsModuleV2InfoDao.queryByParentId(0, null,type), true,type);
    }

    public List<CmsModuleV2Info> queryTreeByModelId(Integer moduleId,String type) {
        CmsModuleV2Info cmsModuleV2Info = cmsModuleV2InfoDao.queryByModuleIdInParent(moduleId + "",type);
        if (ObjectUtil.isNotEmpty(cmsModuleV2Info)) {
            return appendCmsContent(createTree1(cmsModuleV2InfoDao.queryByParentId(cmsModuleV2Info.getId(), "1",type), false,type));
        }
        return new ArrayList<CmsModuleV2Info>();
    }

    public Integer findTheFirstId(Integer index,String type){
        CmsModuleInfo cmi = cmsModuleV2InfoDao.queryRowIndex(index, "1",type);
        List<CmsModuleV2Info> cmsList = cmsModuleV2InfoDao.queryByParentId(cmi.getId(), "1",type);
        //没有子节点返回父节点ID;
        if (ObjectUtil.isEmpty(cmsList)) {
            return cmi.getId();
        }
        for (CmsModuleV2Info cmi1 : cmsList) {
            List<CmsModuleV2Info> cmsList1 = cmsModuleV2InfoDao.queryByParentId(cmi1.getId(), "1",type);
            if (ObjectUtil.isEmpty(cmsList1)) {
                return cmi1.getId();
            }
            for (CmsModuleV2Info cmi2 : cmsList1) {
                List<CmsModuleV2Info> cmsList2 = cmsModuleV2InfoDao.queryByParentId(cmi2.getId(), "1",type);
                if (ObjectUtil.isEmpty(cmsList2)) {
                    return cmi2.getId();
                }
                List<CmsModuleV2Info> cmsList3 = cmsModuleV2InfoDao.queryByParentId(cmi2.getId(), "1",type);
                if (ObjectUtil.isEmpty(cmsList3)) {
                    return cmi2.getId();
                }
                for (CmsModuleV2Info cmi3 : cmsList3) {
                    return cmi3.getId();
                }
            }
        }
        return cmi.getId();
    }

    public List<CmsModuleV2Info> createTree1(List<CmsModuleV2Info> list, boolean flag,String type) {
        if (ObjectUtil.isEmpty(list)) {
            return list;
        }
        //构造第二级菜单
        for (CmsModuleV2Info cms : list) {
            if (ObjectUtil.isEmpty(cms.getChildren())) {
                cms.setChildren(cmsModuleV2InfoDao.queryByParentId(cms.getId(), "1",type));
            }
        }
        //构造第三级目录
        for (CmsModuleV2Info cms : list) {
            if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                for (CmsModuleV2Info cms2 : cms.getChildren()) {
                    cms2.setChildren(cmsModuleV2InfoDao.queryByParentId(cms2.getId(), "1",type));
                }
            }
        }
        //构造第四级目录
        for (CmsModuleV2Info cms : list) {
            if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                for (CmsModuleV2Info cms2 : cms.getChildren()) {
                    if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                        for (CmsModuleV2Info cms3 : cms2.getChildren()) {
                            cms3.setChildren(cmsModuleV2InfoDao.queryByParentId(cms3.getId(), "1",type));
                        }
                    }
                }
            }
        }
        if (flag) {
            CmsModuleV2Info cmsModuleInfo = new CmsModuleV2Info();
            cmsModuleInfo.setId(0);
            cmsModuleInfo.setName("顶级菜单");
            cmsModuleInfo.setChildren(list);
            List reList = new ArrayList<>();
            reList.add(cmsModuleInfo);
            return reList;
        } else {
            return list;
        }

    }

    public List<CmsModuleV2Info> createTree(List<CmsModuleV2Info> list, String status,String type) {
        if (ObjectUtil.isEmpty(list)) {
            return list;
        }
        //构造第二级菜单
        for (CmsModuleV2Info cms : list) {
            if (ObjectUtil.isEmpty(cms.getChildren())) {
                cms.setChildren(cmsModuleV2InfoDao.queryByParentId(cms.getId(), status,type));
            }
        }
        //构造第三级目录
        for (CmsModuleV2Info cms : list) {
            if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                for (CmsModuleV2Info cms2 : cms.getChildren()) {
                    cms2.setChildren(cmsModuleV2InfoDao.queryByParentId(cms2.getId(), status,type));
                }
            }
        }
        //构造第四级目录
        for (CmsModuleV2Info cms : list) {
            if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                for (CmsModuleV2Info cms2 : cms.getChildren()) {
                    if (ObjectUtil.isNotEmpty(cms.getChildren())) {
                        for (CmsModuleV2Info cms3 : cms2.getChildren()) {
                            cms3.setChildren(cmsModuleV2InfoDao.queryByParentId(cms3.getId(), status,type));
                        }
                    }
                }
            }
        }
        return list;
    }

    public boolean isLastLevel(Integer parentId) {
        CmsModuleV2Info cmsModuleInfo = cmsModuleV2InfoDao.selectOneById(parentId);
        if (ObjectUtil.isNotEmpty(cmsModuleInfo)) {
            if (cmsModuleInfo.getParentId() == 0) {
                return false;
            }
        } else {
            return false;
        }
        CmsModuleV2Info cmsModuleInfo1 = cmsModuleV2InfoDao.selectOneById(cmsModuleInfo.getParentId());
        if (ObjectUtil.isNotEmpty(cmsModuleInfo1)) {
            if (cmsModuleInfo1.getParentId() == 0) {
                return false;
            }
        } else {
            return false;
        }

        CmsModuleV2Info cmsModuleInfo2 = cmsModuleV2InfoDao.selectOneById(cmsModuleInfo1.getParentId());
        if (ObjectUtil.isNotEmpty(cmsModuleInfo2)) {
            return cmsModuleInfo2.getParentId() != 0;
        }
        return true;
    }


    @Transactional
    public Integer delete(Integer id) {
        //删除内容
        cmsContentInfoDao.delByModuleId(id);
        //删除banner图片
        modelInfoDao.deleteByModuleId(id);
        return cmsModuleV2InfoDao.delete(id);
    }

    public CmsModuleV2Info selectOneByParentId(Integer parentId) {
        return cmsModuleV2InfoDao.selectOneByParentId(parentId);
    }
    public CmsModuleV2Info selectOneById(Integer id) {
        return cmsModuleV2InfoDao.selectOneById(id);
    }

}
