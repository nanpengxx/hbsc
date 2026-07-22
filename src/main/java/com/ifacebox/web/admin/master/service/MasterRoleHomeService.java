package com.ifacebox.web.admin.master.service;

import com.ifacebox.web.admin.master.dao.MasterRoleHomeDao;
import com.ifacebox.web.admin.master.model.MasterMenu;
import com.ifacebox.web.admin.master.model.MasterRole;
import com.ifacebox.web.admin.master.model.MasterRoleHome;
import com.ifacebox.web.admin.master.model.MasterRoleMenu;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Service
public class MasterRoleHomeService {
    @Resource
    public MasterRoleHomeDao masterRoleHomeDao;

    @Transactional(rollbackFor = Exception.class)
    public boolean save(MasterRole masterRole) {
        masterRoleHomeDao.delete(masterRole.getId());
        MasterRoleHome roleHome = new MasterRoleHome();
        roleHome.setHomeId(masterRole.getHomeId());
        roleHome.setRoleId(masterRole.getId());
        masterRoleHomeDao.save(roleHome);
        return true;
    }

    public MasterMenu getHome(Integer userId) {
        return masterRoleHomeDao.getHome(userId);
    }
}
