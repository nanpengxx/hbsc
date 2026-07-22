package com.ifacebox.web.admin.master.service;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.master.dao.MasterUserDepartmentDao;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserDepartment;
import com.ifacebox.web.admin.master.model.MasterUserDepartmentQuery;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MasterUserDepartmentService {

    @Resource
    private MasterUserDepartmentDao masterUserDepartmentDao;

    public List<MasterUserDepartment> query(MasterUserDepartmentQuery masterUserDepartmentQuery, MasterUser masterUser){
        return masterUserDepartmentDao.query(masterUserDepartmentQuery,masterUser);
    }

    public Long total(MasterUserDepartmentQuery masterUserDepartmentQuery, MasterUser masterUser){
        return masterUserDepartmentDao.total(masterUserDepartmentQuery,masterUser);
    }

    public Boolean save(MasterUserDepartment masterUserDepartment){
        return masterUserDepartmentDao.save(masterUserDepartment)>0;
    }

    public Boolean edit(MasterUserDepartment masterUserDepartment){
        return masterUserDepartmentDao.edit(masterUserDepartment)>0;
    }

    public Boolean  delete(Integer id){
        return masterUserDepartmentDao.delete(id)>0;
    }

    public MasterUserDepartment queryById(Integer id){
        return masterUserDepartmentDao.queryById(id);
    }
    public MasterUserDepartment queryByDepartment(String  department){
        return masterUserDepartmentDao.queryByDepartment(department);
    }
    public MasterUserDepartment queryByDepartmentAndId(String  department,Integer id){
        return masterUserDepartmentDao.queryByDepartmentAndId(department,id);
    }

    public Integer queryContByDepartmentId(Integer id){
        return masterUserDepartmentDao.queryContByDepartmentId(id);
    }

    public  List<Map<String, Object>> getDepartment(MasterUser masterUser) {
        List<Map<String, Object>> items = new ArrayList<>();
        List<MasterUserDepartment> list=masterUserDepartmentDao.queryDepartment(masterUser);
        if(ObjectUtil.isNotEmpty(list)){
            for(MasterUserDepartment department:list){
                Map<String, Object> item = new HashMap<>();
                item.put("id",department.getId());
                item.put("department",department.getDepartment());
                items.add(item);
            }
        }
        return items;
    }

}
