package com.ifacebox.web.modules.resource.poi.dao;

import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PoiResourceDao {

    @Select({"<script>"
            , "SELECT COUNT(*) FROM poi_info_list "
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
            , "<if test='poiStatus != null and !poiStatus.isEmpty()'>AND poi_status = #{poiStatus}</if>"
            , "</where>"
            , "</script>"})
    Long total(PoiInfo poiQuery);
    @Select({"<script>"
            , "select a.*,(select media_name from media_info_list where media_id = a.media_id ) as media_name,(select title from industry_scene_info where id = a.industry_id) as industry_name,(select title from industry_scene_info where id = a.scene_id) as scene_name from poi_info_list a "
            , "<where>"
            , " and a.display = 1 "
            , "<if test='province != null and !province.isEmpty()'>AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'>AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'>AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'>AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "<if test='poiStatus != null and !poiStatus.isEmpty()'>AND a.poi_status = #{poiStatus}</if>"
            , "</where>"
            , "ORDER BY a.update_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<PoiInfo> query(PoiInfo poiQuery);

    @Select({"<script>"
            , "select a.*,(select media_name from media_info_list where media_id = a.media_id ) as media_name,(select title from industry_scene_info where id = a.industry_id) as industry_name,(select title from industry_scene_info where id = a.scene_id) as scene_name from poi_info_list a "
            , "<where>"
            , " and a.display = 1 "
            , "<if test='province != null and !province.isEmpty()'>AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'>AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'>AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'>AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "</where>"
            , "ORDER BY a.update_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<PoiPrice> queryPrice(PoiPrice poiQuery);

    @Select({"<script>"
            , "select a.* from poi_info_list a "
            , "<where>"
            , " and a.display = 1 "
            , "<if test='province != null and !province.isEmpty()'>AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'>AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'>AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "</where>"
            , "</script>"})
    List<PoiPrice> bulkPricingList(PoiPrice poiQuery);


    @Select({"<script>"
            , "select a.*,(select media_name from media_info_list where media_id = a.media_id ) as media_name,(select title from industry_scene_info where id = a.industry_id) as industry_name,(select title from industry_scene_info where id = a.scene_id) as scene_name from poi_info_list a "
            , "<where>"
            , " and a.display = 1 "
            , "<if test='province != null and !province.isEmpty()'>AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'>AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'>AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'>AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "<if test='poiStatus != null and !poiStatus.isEmpty()'>AND a.poi_status = #{poiStatus}</if>"
            , "</where>"
            , "ORDER BY a.update_time DESC"
            , "</script>"})
    List<PoiInfo> downData(PoiInfo poiQuery);

    @Select({"<script>"
            , "select a.*,(select media_name from media_info_list where media_id = a.media_id ) as media_name,(select title from industry_scene_info where id = a.industry_id) as industry_name,(select title from industry_scene_info where id = a.scene_id) as scene_name from poi_info_list a "
            , "<where>"
            , " and a.display = 1"
            , "<if test='province != null and !province.isEmpty()'>AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'>AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'>AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'>AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "<if test='poiStatus != null and !poiStatus.isEmpty()'>AND a.poi_status = #{poiStatus}</if>"
            , "</where>"
            , "ORDER BY a.update_time DESC"
            , "</script>"})
    List<PoiPrice> downPriceData(PoiPrice poiQuery);

    @Select({"<script>"
            , "SELECT * FROM poi_info_list"
            , "<where>"
            , "<if test='province != null and !province.isEmpty()'>AND province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'>AND city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'>AND county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'>AND poi_name = #{poiName}</if>"
            , "</where>"
            , "</script>"})
    PoiInfo queryExcel(PoiInfo poiQuery);

    @Update({"<script>"
            , "UPDATE poi_info_list SET"
            , " display = 1,device_id=#{deviceId},poi_name=#{poiName},poi_address = #{poiAddress}, media_id=#{mediaId},industry_id = #{industryId},scene_id = #{sceneId},province = #{province},city=#{city},county = #{county},poi_x = #{poiX}, poi_y = #{poiY}, screen_num = #{screenNum},poi_label = #{poiLabel},poi_status = #{poiStatus},update_time = now()"
            , " WHERE poi_id = #{poiId}"
            , "</script>"})
    Integer updateExcel(PoiInfo p);

    @Insert({"<script>"
            , "INSERT INTO poi_info_list"
            , "(display,device_id,poi_id,poi_name,poi_address,media_id,industry_id,scene_id,province,city,county,poi_x,poi_y,screen_num,poi_label,poi_status,create_time,update_time)"
            , "VALUES (1,#{deviceId},#{poiId}, #{poiName}, #{poiAddress}, #{mediaId}, #{industryId}, #{sceneId}, #{province}, #{city}, #{county}, #{poiX}, #{poiY}, #{screenNum},#{poiLabel},#{poiStatus},now(),now())"
            , "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer insertExcel(PoiInfo p);

    @Update({"<script>"
            , "UPDATE poi_info_list SET"
            , " media_id=#{mediaId},industry_id=#{industryId},scene_id=#{sceneId},poi_name=#{poiName},poi_address = #{poiAddress},province=#{province},city=#{city},county=#{county}, poi_x = #{poiX}, poi_y = #{poiY}, screen_num = #{screenNum}, poi_label = #{poiLabel},poi_status = #{poiStatus},remarks=#{remarks},update_time = now()"
            , " WHERE poi_id = #{poiId}"
            , "</script>"})
    Integer updatePoi(PoiInfo p);

    @Update({"<script>"
            , "UPDATE poi_info_list SET"
            , " file_path=#{filePath}"
            , " WHERE poi_id = #{poiId}"
            , "</script>"})
    Integer updatePoiPhoto(PoiInfo p);

    @Update({"<script>"
            , "UPDATE poi_info_list SET display = 0  WHERE id = #{id}"
            , "</script>"})
    Integer delete(Integer id);

    @Update({"<script>"
            , "UPDATE poi_info_list SET display = 0 "
            , "<where>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND scene_id = #{sceneId}</if>"
            , "</where>"
            , "</script>"})
    Integer plDelete(PoiInfo poiInfo);

    @Select({"<script>"
            , "select a.*,(select media_name from media_info_list where media_id = a.media_id ) as media_name,(select title from industry_scene_info where id = a.industry_id) as industry_name,(select title from industry_scene_info where id = a.scene_id) as scene_name from poi_info_list a where a.poi_id = #{poiId}"
            , "</script>"})
    PoiInfo queryByPoiId(String poiId);

    @Select({"<script>"
            , "select * from poi_info_list where device_id = #{deviceId} and media_id = #{mediaId} "
            , "</script>"})
    PoiInfo queryByDevice(String deviceId,String mediaId);

    @Select({"<script>"
            , "select * from poi_info_list where device_id = #{deviceId} and media_id = #{mediaId}"
            , "</script>"})
    PoiInfo queryByDeviceId(PoiInfo excelP);

    @Select({"<script>"
            , "select * from poi_info_list where poi_label is not null and display = 1 group by poi_label"
            , "</script>"})
    List<PoiInfo> getPoiLabel();

    @Delete({"<script>"
            , "DELETE FROM poi_label_list"
            , "</script>"})
    Integer delLabel();

    @Insert({"<script>"
            , "INSERT INTO poi_label_list"
            , "(parent_name,name)"
            , "VALUES (#{parentName},#{name})"
            , "</script>"})
    Integer insertLabel(String parentName,String name);

    @Select({"<script>"
            , "select parent_name as poi_label from poi_label_list group by parent_name"
            , "</script>"})
    List<PoiInfo> queryLabelRoot();

    @Select({"<script>"
            , "select name as poi_label from poi_label_list where parent_name = #{parentName}"
            , "</script>"})
    List<PoiInfo> queryByLabelList(String parentName);

    @Select({"<script>"
            , "select count(*) from poi_label_list where parent_name = #{parentName} and name = #{name}"
            , "</script>"})
    Integer haveLabel(String parentName, String name);

    
}
