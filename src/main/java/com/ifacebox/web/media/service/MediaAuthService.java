package com.ifacebox.web.media.service;

import com.ifacebox.web.admin.master.model.MasterRole;
import com.ifacebox.web.media.dao.MediaAuthDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class MediaAuthService {
    @Resource
    public MediaAuthDao mediaAuthDao;

    @Transactional(rollbackFor = Exception.class)
    public boolean save(MasterRole masterRole) {
        mediaAuthDao.delete(masterRole.getId());
        for (String mediaId : masterRole.getMediaIds()) {
            mediaAuthDao.save(masterRole.getId(),mediaId);
        }
        return true;
    }

    public List<MasterRole> find(Integer id) {
        return mediaAuthDao.find(id);
    }
}
