package com.ifacebox.web.admin.master.model;

import com.ifacebox.web.admin.master.service.MasterUserService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author znn
 */
public enum MasterUserStatus {
    /**
     * 状态
     */
    UNKNOWN(0, "未知"),
    ENABLE(1, "启用"),
    DISABLE(2, "禁用");
    private Integer statusId;
    private String statusExplain;

    MasterUserStatus(Integer statusId, String statusExplain) {
        this.setStatusId(statusId);
        this.setStatusExplain(statusExplain);
    }

    public static List<Map<String, Object>> toArray(MasterUser masterUser) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (MasterUserStatus status : MasterUserStatus.values()) {
            Map<String, Object> item = new HashMap<>();
            if (masterUser.getUsername().equals(MasterUserService.ADMIN_NAME) ||
                    masterUser.getAttrId().equals(MasterUserAttr.ADMIN.getAttrId()) ||
                    masterUser.getType().equals(MasterUserTypeEnum.TYPE_SELL_AGENT.getType()) ||
                    masterUser.getType().equals(MasterUserTypeEnum.TYPE_SELL_CHIEF.getType()) ||
                    masterUser.getType().equals(MasterUserTypeEnum.TYPE_SELL_COMMON.getType())||
                    masterUser.getType().equals(MasterUserTypeEnum.TYPE_SALES_DIRECTOR.getType())||
                    masterUser.getType().equals(MasterUserTypeEnum.TYPE_SALES_VP.getType())||
                    masterUser.getType().equals(MasterUserTypeEnum.TYPE_SALES.getType()))
             {
                item.put("statusId", status.getStatusId());
                item.put("statusExplain", status.getStatusExplain());
                items.add(item);
            }else{
                //普通用户只显示授权的
                if(masterUser.getStatusId().equals(status.getStatusId())){
                    item.put("statusId", status.getStatusId());
                    item.put("statusExplain", status.getStatusExplain());
                    items.add(item);
                }
            }
        }
        return items;
    }

    public Integer getStatusId() {
        return statusId;
    }

    public void setStatusId(Integer statusId) {
        this.statusId = statusId;
    }

    public String getStatusExplain() {
        return statusExplain;
    }

    public void setStatusExplain(String statusExplain) {
        this.statusExplain = statusExplain;
    }
}
