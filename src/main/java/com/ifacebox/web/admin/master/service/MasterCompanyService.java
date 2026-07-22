package com.ifacebox.web.admin.master.service;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.master.dao.MasterCompanyDao;
import com.ifacebox.web.admin.master.model.MasterCompany;
import com.ifacebox.web.admin.master.model.MasterCompanyQuery;
import com.ifacebox.web.admin.master.model.MasterUser;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class MasterCompanyService {

    @Resource
    private MasterCompanyDao masterCompanyDao;


    public List<MasterCompany> query(MasterCompanyQuery masterCompanyQuery){
        return masterCompanyDao.query(masterCompanyQuery);
    }

    public Long total(MasterCompanyQuery masterCompanyQuery){
        return masterCompanyDao.total(masterCompanyQuery);
    }

    public Boolean save(MasterCompany masterCompany){
        return masterCompanyDao.save(masterCompany)>0;
    }

    public Boolean edit(MasterCompany masterCompany){
        return masterCompanyDao.edit(masterCompany)>0;
    }

    public Boolean delete(String id){
        return masterCompanyDao.delete(id)>0;
    }

    public MasterCompany queryByCompany(String company){
        return masterCompanyDao.queryByCompany(company);
    }

    public MasterCompany queryByCompanyAndId(String  company, String id){
        return masterCompanyDao.queryByCompanyAndId(company,id);
    }

    public MasterCompany queryById(String id){
        return masterCompanyDao.queryById(id);
    }

    public  List<Map<String, Object>> getCompany(MasterUser masterUser) {
        List<Map<String, Object>> items = new ArrayList<>();
        List<MasterCompany> list=masterCompanyDao.queryAll();
        if(ObjectUtil.isNotEmpty(list)){
            for(MasterCompany company:list){
                Map<String, Object> item = new HashMap<>();
                item.put("id",company.getId());
                item.put("company",company.getCompany());
                items.add(item);
            }
        }
        return items;
    }
}
