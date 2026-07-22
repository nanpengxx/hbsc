package com.ifacebox.web.modules.resource.price.dao;

import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PriceRuleDao {

    @Select({"<script>"
            , "SELECT COUNT(*) FROM poi_price_rule"
            , "<where>"
            , "<if test='province != null and !province.isEmpty()'> AND province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND county = #{county}</if>"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'>AND ads_type_id = #{adsTypeId}</if>"
            , "<if test='adslotId != null and !adslotId.isEmpty()'>AND adslot_id = #{adslotId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND scene_id = #{sceneId}</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND poi_label = #{poiLabel}</if>"
            , "</where>"
            , "</script>"})
    Long total(PoiPrice poiPriceQuery);

    @Select({"<script>"
            , "SELECT *" +
            ",(select title from ads_type_info where id = ads_type_id) as adsTypeName" +
            ",(select title from ads_type_info where id = adslot_id) as adslotName" +
            ",(select title from industry_scene_info where id = industry_id) as industryName" +
            ",(select title from industry_scene_info where id = scene_id) as sceneName " +
            " from poi_price_rule "
            , "<where>"
            , "<if test='province != null and !province.isEmpty()'> AND province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND county = #{county}</if>"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'>AND ads_type_id = #{adsTypeId}</if>"
            , "<if test='adslotId != null and !adslotId.isEmpty()'>AND adslot_id = #{adslotId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND scene_id = #{sceneId}</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND poi_label = #{poiLabel}</if>"
            , "</where>"
            , " order by rule_index LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<PoiPrice> queryPrice(PoiPrice poiPriceQuery);


    @Select({"<script>"
            , "SELECT * from poi_price_rule order by rule_index"
            , "</script>"})
    List<PoiPrice> queryAllRule();

    @Insert({"<script>"
            , "INSERT INTO poi_price_rule"
            , "(ads_type_id,adslot_id,province,city,county,industry_id,scene_id,poi_label,rule_index,price,update_time)"
            , "VALUES ( #{adsTypeId},#{adslotId},#{province},#{city}, #{county}, #{industryId}, #{sceneId},#{poiLabel},#{ruleIndex},#{price},now())"
            , "</script>"})
    Integer saveRule(PoiPrice poiPrice);

    @Update({"<script>"
            , "UPDATE poi_price_rule SET"
            , " ads_type_id = #{adsTypeId},adslot_id = #{adslotId},province = #{province}, city = #{city}, county = #{county},industry_id = #{industryId},scene_id=#{sceneId}, poi_label = #{poiLabel},rule_index = #{ruleIndex},price = #{price},update_time = now()"
            , " WHERE id = #{id}"
            , "</script>"})
    Integer editRule(PoiPrice poiPrice);

    @Delete({"<script>"
            , "DELETE FROM poi_price_rule WHERE id = #{id}"
            , "</script>"})
    Integer delete(String id);
}
