package com.ifacebox.web.yitou.master.dao;

import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PoiMapDao {

    @Select({"<script>"
            , "select a.poi_id,b.parent_id,a.price,b.media_id,c.* from poi_adslot_price a join ads_type_info b on a.adslot_id =  b.id join poi_info_list c on a.poi_id = c.poi_id where c.poi_x is not null and c.poi_x!='' and c.poi_y is not null and c.poi_y!=''"
            , "<if test='province != null and !province.isEmpty()'> AND c.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND c.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND c.county = #{county}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'> AND c.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'> AND c.scene_id = #{sceneId}</if>"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'> AND b.parent_id = #{adsTypeId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND c.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "</script>"})
    List<PoiPrice> getPoiMap(PoiPrice poiQuery);
}
