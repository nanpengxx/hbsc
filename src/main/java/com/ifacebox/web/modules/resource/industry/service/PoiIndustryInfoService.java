package com.ifacebox.web.modules.resource.industry.service;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.modules.resource.industry.dao.count.PoiIndustryInfoDao;
import com.ifacebox.web.modules.resource.industry.model.count.PoiIndustryInfo;
import com.ifacebox.web.modules.resource.industry.model.count.PoiIndustryInfoTree;
import com.ifacebox.web.modules.resource.poi.dao.PoiResourceCountDao;
import com.ifacebox.web.modules.resource.poi.model.PoiCountInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PoiIndustryInfoService {

    /**
     * 顶级行业的上级编码
     */
    public static final int TREE_ROOT = 0;
    @Autowired
    private PoiIndustryInfoDao industryInfoDao;

    @Autowired
    private PoiResourceCountDao poiResourceCountDao;

    public List<PoiIndustryInfo> queryByParentId(Integer parentId) {
        return industryInfoDao.queryByParentId(parentId);
    }

    public PoiIndustryInfo queryById(Integer id) {
        return industryInfoDao.queryById(id);
    }


    /**
     * 设置场景点位数和行业点位数
     * @param list
     * @return
     */
    public List<PoiIndustryInfoTree> formatter(List<PoiIndustryInfoTree> list) {
        //获取行业信息
        long startms=System.currentTimeMillis();
        List<PoiCountInfo> poiCountInfos = poiResourceCountDao.countAllByIndustry();
        //获取场景信息
        List<PoiCountInfo> poiSceneInfos = poiResourceCountDao.countAllBySceneId();
        if (ObjectUtil.isNotEmpty(list)) {
            long startms1=System.currentTimeMillis();
            for (PoiIndustryInfoTree poiIndustryInfoTree : list) {
                //设置行业点位和行业数量
                if (poiIndustryInfoTree.getParentId() == 0) {
                    formatterPoiNumber(poiCountInfos, poiIndustryInfoTree);
                }
                //设置场景点位和数量
                if (ObjectUtil.isNotEmpty(poiIndustryInfoTree.getChildren())) {
                    formatterScene(poiSceneInfos, poiIndustryInfoTree);
                }
            }
        }
        return list;
    }

    //设置场景点位数和场景屏幕数
    private void formatterScene(List<PoiCountInfo> poiSceneInfos, PoiIndustryInfoTree poiIndustryInfoTree) {
        for (PoiIndustryInfoTree poiIndustryInfoTree1 : poiIndustryInfoTree.getChildren()) {
            if (ObjectUtil.isNotEmpty(poiSceneInfos)) {
                for (PoiCountInfo poiCountInfo1 : poiSceneInfos) {
                    if (Integer.toString(poiIndustryInfoTree1.getId()).equals(poiCountInfo1.getSceneId())) {
                        poiIndustryInfoTree1.setPoiNum(poiCountInfo1.getPoiNum());
                        poiIndustryInfoTree1.setScreenNum(poiCountInfo1.getScreenNum());
                    }
                }
            }
        }
    }

    //设置行业点位和行业屏幕数
    private void formatterPoiNumber(List<PoiCountInfo> poiCountInfos, PoiIndustryInfoTree poiIndustryInfoTree) {
        if (ObjectUtil.isNotEmpty(poiCountInfos)) {
            for (PoiCountInfo poiCountInfo : poiCountInfos) {
                if (Integer.toString(poiIndustryInfoTree.getId()).equals(poiCountInfo.getIndustryId())) {
                    poiIndustryInfoTree.setPoiNum(poiCountInfo.getPoiNum());
                    poiIndustryInfoTree.setScreenNum(poiCountInfo.getScreenNum());
                }
            }
        }
    }

    public List<PoiIndustryInfoTree> queryTree() {
        List<PoiIndustryInfoTree> industryInfoTreeList = queryTreeByParentId(TREE_ROOT);
       // List<PoiCountInfo> poiCountInfos = poiResourceCountDao.countAllByIndustry();
        for (PoiIndustryInfoTree industryInfoTree : industryInfoTreeList) {
            industryInfoTree.setChildren(this.queryTreeByParentId(industryInfoTree.getId()));
        }
        return industryInfoTreeList;
    }

    private List<PoiIndustryInfoTree> queryTreeByParentId(Integer parentId) {
        List<PoiIndustryInfoTree> masterMenuTreeList = new ArrayList<>();
       // List<PoiCountInfo> poiCountInfos = poiResourceCountDao.countAllBySceneId();
        List<PoiIndustryInfo> industryInfoList = queryByParentId(parentId);
        //设置点位数量和屏幕数量
        for (PoiIndustryInfo poiIndustryInfo : industryInfoList) {
            PoiIndustryInfoTree poiIndustryInfoTree = new PoiIndustryInfoTree();
            BeanUtils.copyProperties(poiIndustryInfo, poiIndustryInfoTree);
            poiIndustryInfoTree.setChildren(queryTreeByParentId(poiIndustryInfoTree.getId()));
            masterMenuTreeList.add(poiIndustryInfoTree);
        }
        return masterMenuTreeList;
    }

}
