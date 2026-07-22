package com.ifacebox.web.modules.advertiser.service;


import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.master.model.MasterMenuAttr;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserAttr;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.advertiser.dao.QualificationDao;
import com.ifacebox.web.modules.advertiser.model.Qualification;
import com.ifacebox.web.modules.advertiser.model.QualificationQuery;
import com.ifacebox.web.modules.advertiser.model.QualificationStatusEnum;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;

@Service
public class QualificationService {

    @Resource
    OsConfig osConfig;

    @Resource
    private QualificationDao qualificationDao;

    public List<Qualification> query(QualificationQuery qualificationQuery,MasterUser masterUser) {
        List<Qualification>  list=qualificationDao.query(qualificationQuery,masterUser);
        if(ObjectUtil.isNotEmpty(list)){
            for(Qualification qualification:list){
                qualification.setStatusExplain(this.getAttrExplain(qualification.getStatus()));
            }
        }
        return list;
    }

    public Long total(QualificationQuery qualificationQuery,MasterUser masterUser) {
        return qualificationDao.total(qualificationQuery,masterUser);
    }

    public Integer save(Qualification qualification) {
        return qualificationDao.save(qualification);
    }

    public List<Qualification> isShow(MasterUser masterUser, List<Qualification> list) {
        if (ObjectUtil.isNotEmpty(list)) {
            for (Qualification qualification : list) {
                //市场、管理员和admin拥有审核权限
                qualification.setShow(masterUser.getType() == MasterUserTypeEnum.TYPE_MARKET.getType()
                        || masterUser.getAttrId() == MasterUserAttr.ADMIN.getAttrId()
                        || masterUser.getName().equals(MasterUserService.ADMIN_NAME));
            }
        }
        return list;
    }

    public Integer edit(Qualification qualification) {
        if (StringUtils.isEmpty(qualification.getBusinessLicenseUrl())) {
            return qualificationDao.editIfUrlIsNull(qualification);
        }
        return qualificationDao.edit(qualification);
    }

    public Integer verify(Qualification qualification) {
        return qualificationDao.verify(qualification);
    }

    public Integer queryByUserId(String userId) {
        return qualificationDao.queryByUserId(userId);
    }

    public Qualification queryQualificationByUserId(String userId) {
        return formatterExplain(qualificationDao.queryQualificationByUserId(userId));
    }
    public  Qualification queryQualificationById(Integer id){
        return qualificationDao.queryQualificationById(id);
    }

    public Integer deleteById(String id) {
        return qualificationDao.deleteById(id);
    }

    public Qualification formatterExplain(Qualification qualification){
        if(ObjectUtil.isEmpty(qualification)){
            return qualification;
        }
        for (QualificationStatusEnum qualificationStatusEnum : QualificationStatusEnum.values()) {
            if (Integer.toString(qualificationStatusEnum.getStatus()).equals(qualification.getStatus())) {
                qualification.setStatusExplain(qualificationStatusEnum.getStatusExplain());
            }
        }
        return qualification;
    }
    private String getAttrExplain(String status) {
        for (QualificationStatusEnum qualificationStatusEnum : QualificationStatusEnum.values()) {
            if (Integer.toString(qualificationStatusEnum.getStatus()).equals(status)) {
                return qualificationStatusEnum.getStatusExplain();
            }
        }
        return QualificationStatusEnum.DEFAULT.getStatusExplain();
    }

}
