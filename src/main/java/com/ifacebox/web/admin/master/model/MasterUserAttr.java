package com.ifacebox.web.admin.master.model;

import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.common.model.UserAgent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author znn
 */
public enum MasterUserAttr {
    /**
     * 属性
     */
    UNKNOWN(0, "未知"),
    ADMIN(1, "管理员"),
    USER(2, "用户");
    private Integer attrId;
    private String attrExplain;

    MasterUserAttr(Integer attrId, String attrExplain) {
        this.setAttrId(attrId);
        this.setAttrExplain(attrExplain);
    }

    public Integer getAttrId() {
        return attrId;
    }

    public void setAttrId(Integer attrId) {
        this.attrId = attrId;
    }

    public String getAttrExplain() {
        return attrExplain;
    }

    public void setAttrExplain(String attrExplain) {
        this.attrExplain = attrExplain;
    }

    public static List<Map<String, Object>> toArray(MasterUser masterUser) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (MasterUserAttr attr : MasterUserAttr.values()) {
            Map<String, Object> item = new HashMap<>();
            //管理员显示所有用户属性
            if(masterUser.getUsername().equals(MasterUserService.ADMIN_NAME)||
                    masterUser.getAttrId().equals(MasterUserAttr.ADMIN.getAttrId())
            ){
                item.put("attrId", attr.getAttrId());
                item.put("attrExplain", attr.getAttrExplain());
                items.add(item);
            }else{
                //普通用户只显示用户属性
                if(masterUser.getAttrId().equals(attr.getAttrId())){
                    item.put("attrId", attr.getAttrId());
                    item.put("attrExplain", attr.getAttrExplain());
                    items.add(item);
                }
            }
        }
        return items;
    }
}
