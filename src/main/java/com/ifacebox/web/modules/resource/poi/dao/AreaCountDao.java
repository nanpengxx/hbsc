package com.ifacebox.web.modules.resource.poi.dao;

import com.ifacebox.web.modules.resource.industry.model.count.PoiIndustryInfo;
import com.ifacebox.web.modules.resource.industry.model.count.PoiIndustryInfoTree;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface AreaCountDao {

    @Select({"<script>"
            , "SELECT COUNT(*) as poiNum,sum(screen_num) as screenNum,province as cityName,'省份' as cityLevel FROM poi_info_list "
            , "<where>"
            , " and display = 1 "
            , "<if test='province != null and !province.isEmpty()'> AND province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "</where>"
            , "group by province"
            , "</script>"})
    List<PoiIndustryInfoTree> getProvinceCount(PoiInfo poiQuery);

    @Select({"<script>"
            , "SELECT COUNT(*) as poiNum,sum(screen_num) as screenNum,city as cityName,'城市' as cityLevel FROM poi_info_list "
            , "<where>"
            , " and display = 1 and province = #{province}"
            , "<if test='poiQuery.province != null and !poiQuery.province.isEmpty()'> AND province = #{poiQuery.province}</if>"
            , "<if test='poiQuery.city != null and !poiQuery.city.isEmpty()'> AND city = #{poiQuery.city}</if>"
            , "<if test='poiQuery.county != null and !poiQuery.county.isEmpty()'> AND county = #{poiQuery.county}</if>"
            , "<if test='poiQuery.mediaId != null and !poiQuery.mediaId.isEmpty()'>AND media_id = #{poiQuery.mediaId}</if>"
            , "<if test='poiQuery.industryId != null and !poiQuery.industryId.isEmpty()'>AND industry_id = #{poiQuery.industryId}</if>"
            , "<if test='poiQuery.sceneId != null and !poiQuery.sceneId.isEmpty()'>AND scene_id = #{poiQuery.sceneId}</if>"
            , "<if test='poiQuery.poiName != null and !poiQuery.poiName.isEmpty()'> AND poi_name like \"%\"#{poiQuery.poiName}\"%\"</if>"
            , "<if test='poiQuery.poiLabel != null and !poiQuery.poiLabel.isEmpty()'>AND poi_label like \"%\"#{poiQuery.poiLabel}\"%\"</if>"
            , "</where>"
            , "group by city"
            , "</script>"})
    List<PoiIndustryInfoTree> getCityCount(PoiInfo poiQuery,String province);

    @Select({"<script>"
            , "SELECT COUNT(*) as poiNum,sum(screen_num) as screenNum,county as cityName,'地区' as cityLevel FROM poi_info_list "
            , "<where>"
            , " and display = 1 and province = #{province} and city = #{city} "
            , "<if test='poiQuery.province != null and !poiQuery.province.isEmpty()'> AND province = #{poiQuery.province}</if>"
            , "<if test='poiQuery.city != null and !poiQuery.city.isEmpty()'> AND city = #{poiQuery.city}</if>"
            , "<if test='poiQuery.county != null and !poiQuery.county.isEmpty()'> AND county = #{poiQuery.county}</if>"
            , "<if test='poiQuery.mediaId != null and !poiQuery.mediaId.isEmpty()'>AND media_id = #{poiQuery.mediaId}</if>"
            , "<if test='poiQuery.industryId != null and !poiQuery.industryId.isEmpty()'>AND industry_id = #{poiQuery.industryId}</if>"
            , "<if test='poiQuery.sceneId != null and !poiQuery.sceneId.isEmpty()'>AND scene_id = #{poiQuery.sceneId}</if>"
            , "<if test='poiQuery.poiName != null and !poiQuery.poiName.isEmpty()'> AND poi_name like \"%\"#{poiQuery.poiName}\"%\"</if>"
            , "<if test='poiQuery.poiLabel != null and !poiQuery.poiLabel.isEmpty()'>AND poi_label like \"%\"#{poiQuery.poiLabel}\"%\"</if>"
            , "</where>"
            , "group by county"
            , "</script>"})
    List<PoiIndustryInfoTree> getCountyCount(PoiInfo poiQuery,String province,String city);

}
