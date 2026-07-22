package com.ifacebox.web.modules.resource.industry.service;

import com.ifacebox.web.admin.master.dao.MasterMenuDao;
import com.ifacebox.web.admin.master.model.MasterMenu;
import com.ifacebox.web.admin.master.model.MasterMenuAttr;
import com.ifacebox.web.admin.master.model.MasterMenuStatus;
import com.ifacebox.web.admin.master.model.MasterMenuTree;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.industry.dao.IndustryInfoDao;
import com.ifacebox.web.modules.resource.industry.model.IndustryInfo;
import com.ifacebox.web.modules.resource.industry.model.IndustryInfoTree;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class IndustryInfoService {

    /**
     * 顶级行业的上级编码
     */
    public static final int TREE_ROOT = 0;
    @Resource
    private IndustryInfoDao industryInfoDao;

    public List<IndustryInfo> queryByParentId(int treeRoot) {
        return industryInfoDao.queryByParentId(treeRoot);
    };

    public IndustryInfo queryByName(String title) {
        return industryInfoDao.queryByName(title);
    }

    public IndustryInfo queryById(Integer id) {
        return industryInfoDao.queryById(id);
    }

    public boolean save(IndustryInfo industryInfo, UserAgent userAgent) {
        industryInfo.setCreateUser(userAgent.getMasterUser().getUsername());
        return !ObjectUtils.isEmpty(industryInfoDao.save(industryInfo));
    }

    public boolean edit(IndustryInfo industryInfo, UserAgent userAgent) {
        industryInfo.setUpdateUser(userAgent.getMasterUser().getUsername());
        return !ObjectUtils.isEmpty(industryInfoDao.edit(industryInfo));
    }

    public List<IndustryInfoTree> queryTree() {
        List<IndustryInfoTree> industryInfoTreeList = this.queryTreeByParentId(TREE_ROOT);
        for (IndustryInfoTree industryInfoTree : industryInfoTreeList) {
            industryInfoTree.setChildren(this.queryTreeByParentId(industryInfoTree.getId()));
        }
        return industryInfoTreeList;
    }

    private List<IndustryInfoTree> queryTreeByParentId(Integer parentId) {
        List<IndustryInfoTree> masterMenuTreeList = new ArrayList<>();
        List<IndustryInfo> industryInfoList = this.queryByParentId(parentId);
        for (IndustryInfo industryInfo : industryInfoList) {
            IndustryInfoTree industryInfoTree = new IndustryInfoTree();
            BeanUtils.copyProperties(industryInfo, industryInfoTree);
            industryInfoTree.setChildren(this.queryTreeByParentId(industryInfoTree.getId()));
            masterMenuTreeList.add(industryInfoTree);
        }
        return masterMenuTreeList;
    }

    public boolean delete(Integer id) {
        return !ObjectUtils.isEmpty(industryInfoDao.delete(id));
    }

    public List<PoiInfo> queryTerminal(Integer id) {
        return industryInfoDao.queryTerminal(id);
    }
}


