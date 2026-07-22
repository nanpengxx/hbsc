package com.ifacebox.web.admin.master.service;

import com.ifacebox.web.admin.master.dao.MasterUserAgentBindDao;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserAgentBind;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class MasterUserAgentBindService {

    @Resource
    private MasterUserAgentBindDao masterUserAgentBindDao;

    /**
     * 绑定操作
     * @param masterUserAgentBind
     * @return
     */
    public Boolean save(MasterUserAgentBind masterUserAgentBind){
        return masterUserAgentBindDao.save(masterUserAgentBind)>0;
    }

    /**
     * 解绑操作
     * @param masterUserAgentBind
     * @return
     */
    public Boolean unBindSave(MasterUserAgentBind masterUserAgentBind){
        return masterUserAgentBindDao.delete(masterUserAgentBind)>0;
    }

    /**
     * 查询是否绑定
     * @param masterUserAgentBind
     * @return
     */
    public Boolean isBind(MasterUserAgentBind masterUserAgentBind){
        return masterUserAgentBindDao.isBind(masterUserAgentBind)>0;
    }

    public List<MasterUser> queryByBindUserId(String userId){
        return masterUserAgentBindDao.queryByBindUserId(userId);
    }

}
