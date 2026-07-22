package com.ifacebox.web.modules.resource.poi.model;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class PoiAreaMap {
    public static Map<String,String> areaMap=new HashMap<>();
    static {
        areaMap.put("浙江省","浙江");
        areaMap.put("河北省","河北");
        areaMap.put("广东省","广东");
        areaMap.put("海南省","海南");
        areaMap.put("广西壮族自治区","广西");
        areaMap.put("山东省","山东");
        areaMap.put("北京市","北京");
        areaMap.put("四川省","四川");
        areaMap.put("湖北省","湖北");
        areaMap.put("陕西省","陕西");
        areaMap.put("山西省","山西");
        areaMap.put("江苏省","江苏");
        areaMap.put("贵州省","贵州");
        areaMap.put("江西省","江西");
        areaMap.put("河南省","河南");
        areaMap.put("湖南省","湖南");
        areaMap.put("福建省","福建");
        areaMap.put("黑龙江省","黑龙江");
        areaMap.put("安徽省","安徽");
        areaMap.put("辽宁省","辽宁");
        areaMap.put("云南省","云南");
        areaMap.put("重庆市","重庆");
        areaMap.put("上海市","上海");
        areaMap.put("吉林省","吉林");
        areaMap.put("内蒙古自治区","内蒙古");
        areaMap.put("甘肃省","甘肃");
        areaMap.put("天津市","天津");
        areaMap.put("新疆维吾尔自治区","新疆");
        areaMap.put("宁夏回族自治区","宁夏");
        areaMap.put("青海省","青海");
        areaMap.put("西藏自治区","西藏");
        areaMap.put("香港","香港");
    }

    public PoiAreaMap() {
    }
}
