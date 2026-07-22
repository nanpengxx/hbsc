package com.ifacebox.web.admin.master.model;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.support.odps.udf.CodecCheck;
import com.ifacebox.web.admin.master.service.MasterUserService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum MasterUserTypeEnum {

    TYPE_AD(1, "广告主"),
    TYPE_SELL_AGENT(2, "一级代理"),
    TYPE_SELL_COMMON(3, "渠道代理"),
    TYPE_SELL_CHIEF(4, "销售管理员"),
    TYPE_FINANCE(5, "财务"),
    TYPE_MARKET(6, "市场"),
    TYPE_NORMAL(7, "普通用户"),
    TYPE_YITOU(8,"易投用户"),
    TYPE_MEDIA(9,"媒体角色"),
    TYPE_SALES_DIRECTOR(10,"销售总监"),
    TYPE_SALES_VP(11,"销售副总"),
    TYPE_SALES(12,"销售");

    private Integer type;
    private String name;

    MasterUserTypeEnum(Integer type, String name) {
        this.type = type;
        this.name = name;
    }

    public static List<Map<String, Object>> toArray(MasterUser masterUser) {
        List<Map<String, Object>> items = new ArrayList<>();
        //admin账户和管理员账户，可以创建所有账户；其它的只可创自己类型的账户
        for (MasterUserTypeEnum status : MasterUserTypeEnum.values()) {
            Map<String, Object> item = new HashMap<>();
            if (masterUser.getUsername().equals(MasterUserService.ADMIN_NAME)
                    || masterUser.getAttrId().intValue()==1) {
                item.put("type", status.getType());
                item.put("typeExplain", status.getName());
                items.add(item);
            } else {
                //销售管理员
                if(masterUser.getType().intValue()==MasterUserTypeEnum.TYPE_SELL_CHIEF.getType()){
                    if (status.getType().intValue()==MasterUserTypeEnum.TYPE_SELL_CHIEF.getType().intValue()) {
                        item.put("type", status.getType());
                        item.put("typeExplain", status.getName());
                        items.add(item);
                    }
                    if (status.getType().intValue()==MasterUserTypeEnum.TYPE_SELL_COMMON.getType().intValue()) {
                        item.put("type", status.getType());
                        item.put("typeExplain", status.getName());
                        items.add(item);
                    }
                    getSellType(items, status, item);
                }
                //销售
                if(masterUser.getType().intValue()==MasterUserTypeEnum.TYPE_SELL_COMMON.getType().intValue()){
                    if (status.getType().intValue()==MasterUserTypeEnum.TYPE_SELL_COMMON.getType().intValue()) {
                        item.put("type", status.getType());
                        item.put("typeExplain", status.getName());
                        items.add(item);
                    }
                    getSellType(items, status, item);
                }
                //代理
                if(masterUser.getType().intValue()==MasterUserTypeEnum.TYPE_SELL_AGENT.getType().intValue()){
                    getSellType(items, status, item);
                }
            }
        }
        return items;
    }

    /**
     *
     * @param items
     * @param status 枚举变量 0,1,2,3
     * @param item
     */
    private static void getSellType(List<Map<String, Object>> items, MasterUserTypeEnum status, Map<String, Object> item) {
        if (status.getType().intValue()==MasterUserTypeEnum.TYPE_SELL_AGENT.getType().intValue()) {
            item.put("type", status.getType());
            item.put("typeExplain", status.getName());
            items.add(item);
        }
        if (status.getType().intValue()==MasterUserTypeEnum.TYPE_AD.getType().intValue()) {
            item.put("type", status.getType());
            item.put("typeExplain", status.getName());
            items.add(item);
        }
        if (status.getType().intValue()==MasterUserTypeEnum.TYPE_YITOU.getType().intValue()) {
            item.put("type", status.getType());
            item.put("typeExplain", status.getName());
            items.add(item);
        }
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static List<Map<String, Object>> toUserTypeArray(MasterUser masterUser) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (MasterUserTypeEnum status : MasterUserTypeEnum.values()) {
            Map<String, Object> item = new HashMap<>();
            if (masterUser.getUsername().equals(MasterUserService.ADMIN_NAME)
                    ||masterUser.getType().equals(MasterUserTypeEnum.TYPE_SELL_CHIEF.getType())){
                getType(items,status,item,
                        MasterUserTypeEnum.TYPE_SALES_DIRECTOR.getType(),
                        MasterUserTypeEnum.TYPE_SELL_CHIEF.getType(),
                        MasterUserTypeEnum.TYPE_SALES_VP.getType(),
                        MasterUserTypeEnum.TYPE_SALES.getType(),
                        MasterUserTypeEnum.TYPE_SELL_COMMON.getType(),
                        MasterUserTypeEnum.TYPE_SELL_AGENT.getType(),
                        MasterUserTypeEnum.TYPE_AD.getType());
            }else{
                //销售总监
                if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_SALES_DIRECTOR.getType())){
                    getType(items,status,item,
                            MasterUserTypeEnum.TYPE_SALES_DIRECTOR.getType(),
                            MasterUserTypeEnum.TYPE_SALES_VP.getType(),
                            MasterUserTypeEnum.TYPE_SALES.getType(),
                            MasterUserTypeEnum.TYPE_SELL_COMMON.getType(),
                            MasterUserTypeEnum.TYPE_SELL_AGENT.getType(),
                            MasterUserTypeEnum.TYPE_AD.getType());
                }
                //销售副总
                if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_SALES_VP.getType())){
                    getType(items,status,item,
                            MasterUserTypeEnum.TYPE_SALES_VP.getType(),
                            MasterUserTypeEnum.TYPE_SALES.getType(),
                            MasterUserTypeEnum.TYPE_SELL_COMMON.getType(),
                            MasterUserTypeEnum.TYPE_SELL_AGENT.getType(),
                            MasterUserTypeEnum.TYPE_AD.getType());
                }
                //销售
                if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_SALES.getType())){
                    getType(items,status,item,
                            MasterUserTypeEnum.TYPE_SALES.getType(),
                            MasterUserTypeEnum.TYPE_SELL_COMMON.getType(),
                            MasterUserTypeEnum.TYPE_SELL_AGENT.getType(),
                            MasterUserTypeEnum.TYPE_AD.getType());
                }
                //渠道代理
                if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_SELL_COMMON.getType())){
                    getType(items,status,item,
                            MasterUserTypeEnum.TYPE_SELL_COMMON.getType(),
                            MasterUserTypeEnum.TYPE_SELL_AGENT.getType(),
                            MasterUserTypeEnum.TYPE_AD.getType());
                }
                //一级代理
                if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_SELL_AGENT.getType())){
                    getType(items,status,item,MasterUserTypeEnum.TYPE_SELL_AGENT.getType(),MasterUserTypeEnum.TYPE_AD.getType());
                }
                //广告主
                if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_AD.getType())){
                    getType(items,status,item,MasterUserTypeEnum.TYPE_AD.getType());
                }
                if(masterUser.getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())){
                    getType(items,status,item,MasterUserTypeEnum.TYPE_SELL_AGENT.getType(),MasterUserTypeEnum.TYPE_AD.getType());
                }
            }

        }
        return items;
    }

    private static void getType(List<Map<String, Object>> items, MasterUserTypeEnum status, Map<String, Object> item,int... types){
        if(ObjectUtil.isNotEmpty(types)){
            for(Integer type:types){
                if (status.getType().equals(type)) {
                    item.put("type", status.getType());
                    item.put("typeExplain", status.getName());
                    items.add(item);
                }
            }
        }
    }

    public static List<Map<String, Object>> sysTypetoArray(MasterUser masterUser) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (MasterUserTypeEnum status : MasterUserTypeEnum.values()) {
            Map<String, Object> item = new HashMap<>();
            //admin账户和管理员账户，可以创建所有账户；其它的只可创自己类型的账户
            if (masterUser.getUsername().equals(MasterUserService.ADMIN_NAME)
                    || masterUser.getAttrId().intValue()==1) {
                //财务
                if(status.getType().equals(MasterUserTypeEnum.TYPE_FINANCE.getType())){
                    item.put("type", status.getType());
                    item.put("typeExplain", status.getName());
                    items.add(item);
                }
                //媒体角色
                if(status.getType().equals(MasterUserTypeEnum.TYPE_MEDIA.getType())){
                    item.put("type", status.getType());
                    item.put("typeExplain", status.getName());
                    items.add(item);
                }
                //市场角色
                if(status.getType().equals(MasterUserTypeEnum.TYPE_MARKET.getType())){
                    item.put("type", status.getType());
                    item.put("typeExplain", status.getName());
                    items.add(item);
                }
            }
        }
        return items;
    }
}
