package com.ifacebox.web.modules.resource.adtype.service;

import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.adtype.dao.AdsTypeDao;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfoTree;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdsTypeInfoService {
    /**
     * 顶级行业的上级编码
     */
    public static final String TREE_ROOT = "0";
    @Resource
    private AdsTypeDao adsTypeDao;

    public List<AdsTypeInfo> queryByParentId(String treeRoot) {
        return adsTypeDao.queryByParentId(treeRoot);
    };

    public AdsTypeInfo queryByName(String title) {
        return adsTypeDao.queryByName(title);
    }

    public AdsTypeInfo queryById(String id) {
        return adsTypeDao.queryById(id);
    }

    public boolean save(AdsTypeInfo adsTypeInfo, UserAgent userAgent) {
        String id;
        do {
            id = BaseUtils.getUUID(8);
        } while (!ObjectUtils.isEmpty(queryById(id)));
        adsTypeInfo.setId(id);
        adsTypeInfo.setCreateUser(userAgent.getMasterUser().getUsername());
        return !ObjectUtils.isEmpty(adsTypeDao.save(adsTypeInfo));
    }

    public boolean edit(AdsTypeInfo adsTypeInfo, UserAgent userAgent) {
        adsTypeInfo.setUpdateUser(userAgent.getMasterUser().getUsername());
        return !ObjectUtils.isEmpty(adsTypeDao.edit(adsTypeInfo));
    }

    public List<AdsTypeInfoTree> queryTree() {
        List<AdsTypeInfoTree> adsTypeInfoTreeList = this.queryTreeByParentId(TREE_ROOT);
        for (AdsTypeInfoTree adsTypeInfoTree : adsTypeInfoTreeList) {
            adsTypeInfoTree.setChildren(this.queryTreeByParentId(adsTypeInfoTree.getId()));
        }
        return adsTypeInfoTreeList;
    }

    private List<AdsTypeInfoTree> queryTreeByParentId(String parentId) {
        List<AdsTypeInfoTree> masterMenuTreeList = new ArrayList<>();
        List<AdsTypeInfo> adsTypeInfoList = this.queryByParentId(parentId);
        for (AdsTypeInfo adsTypeInfo : adsTypeInfoList) {
            AdsTypeInfoTree adsTypeInfoTree = new AdsTypeInfoTree();
            BeanUtils.copyProperties(adsTypeInfo, adsTypeInfoTree);
            adsTypeInfoTree.setChildren(this.queryTreeByParentId(adsTypeInfoTree.getId()));
            masterMenuTreeList.add(adsTypeInfoTree);
        }
        return masterMenuTreeList;
    }

    public boolean delete(String id) {
        return !ObjectUtils.isEmpty(adsTypeDao.delete(id));
    }

    public List<AdsTypeInfo> queryByMedia(String mediaId) {
        return adsTypeDao.queryByMedia(mediaId);
    }

    public AdsTypeInfo queryByTypeAndMedia(String adsType,String mediaId) {
        return adsTypeDao.queryByTypeAndMedia(adsType,mediaId);
    }
}


