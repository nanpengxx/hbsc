package com.ifacebox.web.modules.finance.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.modules.finance.dao.FinanceTimeSettingDao;
import com.ifacebox.web.modules.finance.model.FinanceTimeSettingInfo;
import com.ifacebox.web.modules.finance.model.FinanceTimeSettingOrderInfo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author : zyq
 * @Date: 2024-11-25
 */
@Service
public class FinanceTimeSettingService {

    @Resource
    private FinanceTimeSettingDao financeTimeSettingDao;

    public Boolean updateById(FinanceTimeSettingInfo info) {
        return updateInfos(parseUsers(info));
    }

    public Boolean updateInfos(@Param("infos") List<FinanceTimeSettingInfo> infos) {
        return financeTimeSettingDao.updateInfos(infos) > 0;
    }

    /**
     * 选择多行记录的时候，id格式为a,b,c
     * 需要把id根据逗号分割组成转成list
     *
     * @param timeSettingInfo
     * @return
     */
    private List<FinanceTimeSettingInfo> parseUsers(FinanceTimeSettingInfo timeSettingInfo) {
        List<FinanceTimeSettingInfo> infos = new ArrayList<FinanceTimeSettingInfo>();
        String[] ids = timeSettingInfo.getId().split(",");
        for (int i = 0; i < ids.length; i++) {
            FinanceTimeSettingInfo info = new FinanceTimeSettingInfo();
            info.setId(ids[i]);
            info.setCreateTime(timeSettingInfo.getCreateTime());
            infos.add(info);
        }
        return infos;
    }

    public List<FinanceTimeSettingOrderInfo> queryOrderInfo(FinanceTimeSettingOrderInfo orderInfo) {
        return formatterUserType(financeTimeSettingDao.queryOrderInfo(orderInfo));
    }

    public Long totalOrderInfo(FinanceTimeSettingOrderInfo orderInfo) {
        return financeTimeSettingDao.totalOrderInfo(orderInfo);
    }

    public List<FinanceTimeSettingOrderInfo> formatterUserType(List<FinanceTimeSettingOrderInfo> list) {
        if (ObjectUtil.isEmpty(list)) {
            return list;
        }
        for (FinanceTimeSettingOrderInfo settingOrderInfo : list) {
            if (StrUtil.isNotEmpty(settingOrderInfo.getUserType())) {
                settingOrderInfo.setUserTypeExplain(getTypeExplain(settingOrderInfo.getUserType()));
            }
        }
        return list;
    }

    private String getTypeExplain(String type) {
        for (MasterUserTypeEnum menuType : MasterUserTypeEnum.values()) {
            if (StrUtil.toString(menuType.getType()).equals(type)) {
                return menuType.getName();
            }
        }
        return "";
    }

}
