package com.ifacebox.web.modules.online.service;

import com.ifacebox.web.modules.online.mapper.PartnerInfoMapper;
import com.ifacebox.web.modules.online.model.PartnerInfo;
import com.ifacebox.web.modules.online.model.PartnerInfoQuery;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class PartnerInfoService {

    @Resource
    private PartnerInfoMapper partnerInfoMapper;

    public List<PartnerInfo> queryAll(PartnerInfoQuery partnerInfoQuery) {
        return partnerInfoMapper.queryAll(partnerInfoQuery);
    }

    public Long total(PartnerInfoQuery partnerInfoQuery) {
        return partnerInfoMapper.total(partnerInfoQuery);
    }

    public Integer save(PartnerInfo partnerInfo) {
        return partnerInfoMapper.save(partnerInfo);
    }

    public Integer edit(PartnerInfo partnerInfo) {
        return partnerInfoMapper.edit(partnerInfo);
    }

}
