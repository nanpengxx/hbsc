package com.ifacebox.web.modules.transaction.order.dao;

import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.transaction.order.model.OrderMonitor;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface OrderMonitorDao {

    @Select({"<script>"
            ,"select b.*,a.order_id,a.ads_type_id,a.adsTypeName from (select a.*, b.title as adsTypeName from (select * from order_poi_list where order_id = #{orderId})a join ads_type_info b on a.ads_type_id = b.id)a join poi_info_list b on a.poi_id = b.poi_id"
            , "</script>"})
    List<PoiPrice> getPoiList(String orderId);

    @Select({"<script>"
            , "SELECT * FROM order_monitor_list where order_id = #{orderId} and poi_id = #{poiId} and time = #{time} and ads_type_id = #{adsTypeId}"
            , "</script>"})
    OrderMonitor queryMonitor(OrderMonitor monitor);

    @Select({"<script>"
            , "SELECT * FROM order_poi_list where order_id = #{orderId} and poi_id = #{poiId} and ads_type_id = #{adsTypeId} "
            , "</script>"})
    OrderMonitor queryOrderPoi(OrderMonitor monitor);

    @Update({"<script>"
            , "UPDATE order_monitor_list SET"
            , " show_number = #{showNumber}, touch_number = #{touchNumber}, url = #{url},update_time = now()"
            , " where order_id = #{orderId} and poi_id = #{poiId} and time = #{time} and ads_type_id = #{adsTypeId}"
            , "</script>"})
    Integer updateExcel(OrderMonitor monitor);

    @Insert({"<script>"
            , "INSERT INTO order_monitor_list"
            , "(order_id,poi_id,ads_type_id,show_number,touch_number,url,time,create_time)"
            , "VALUES (#{orderId},#{poiId},#{adsTypeId},#{showNumber},#{touchNumber},#{url}, #{time},now())"
            , "</script>"})
    Integer insertExcel(OrderMonitor monitor);

    @Select({"<script>"
            ,"select a.*,b.*,(select title from ads_type_info where id = a.ads_type_id ) as adsTypeName,(select media_name from media_info_list where media_id = b.media_id ) as media_name,(select title from industry_scene_info where id = b.industry_id) as industry_name,(select title from industry_scene_info where id = b.scene_id) as scene_name from (select * from order_monitor_list where order_id = #{orderId})a join poi_info_list b on a.poi_id = b.poi_id "
            , "<where>"
            , "<if test='userId != null and !userId.isEmpty()'>AND b.media_id in (select media_id from user_media_list where user_id = #{userId})</if>"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'>AND b.ads_type_id = #{adsTypeId}</if>"
            , "<if test='province != null and !province.isEmpty()'>AND b.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'>AND b.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'>AND b.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND b.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND b.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND b.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'>AND b.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='startTime != null and !startTime.isEmpty()'>AND a.time <![CDATA[ >= ]]> #{startTime}</if>"
            , "<if test='endTime != null and !endTime.isEmpty()'>AND a.time <![CDATA[ <= ]]> #{endTime}</if>"
            , "</where>"
            , "ORDER BY a.time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<OrderMonitor> query(PoiPrice poiQuery);

    @Select({"<script>"
            ,"select count(*) from (select * from order_monitor_list where order_id = #{orderId})a join poi_info_list b on a.poi_id = b.poi_id "
            , "<where>"
            , "<if test='userId != null and !userId.isEmpty()'>AND b.media_id in (select media_id from user_media_list where user_id = #{userId})</if>"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'>AND b.ads_type_id = #{adsTypeId}</if>"
            , "<if test='province != null and !province.isEmpty()'>AND b.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'>AND b.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'>AND b.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND b.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND b.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND b.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'>AND b.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='startTime != null and !startTime.isEmpty()'>AND a.time <![CDATA[ >= ]]> #{startTime}</if>"
            , "<if test='endTime != null and !endTime.isEmpty()'>AND a.time <![CDATA[ <= ]]> #{endTime}</if>"
            , "</where>"
            , "</script>"})
    Long total(PoiPrice poiQuery);

    @Select({"<script>"
            ,"select a.*,b.*,(select title from ads_type_info where id = a.ads_type_id ) as adsTypeName,(select media_name from media_info_list where media_id = b.media_id ) as media_name,(select title from industry_scene_info where id = b.industry_id) as industry_name,(select title from industry_scene_info where id = b.scene_id) as scene_name from (select * from order_monitor_list where order_id = #{orderId})a join poi_info_list b on a.poi_id = b.poi_id "
            , "<where>"
            , "<if test='userId != null and !userId.isEmpty()'>AND b.media_id in (select media_id from user_media_list where user_id = #{userId})</if>"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'>AND b.ads_type_id = #{adsTypeId}</if>"
            , "<if test='province != null and !province.isEmpty()'>AND b.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'>AND b.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'>AND b.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND b.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND b.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND b.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'>AND b.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='startTime != null and !startTime.isEmpty()'>AND a.time <![CDATA[ >= ]]> #{startTime}</if>"
            , "<if test='endTime != null and !endTime.isEmpty()'>AND a.time <![CDATA[ <= ]]> #{endTime}</if>"
            , "</where>"
            , "ORDER BY a.time DESC"
            , "</script>"})
    List<OrderMonitor> getMonitor(PoiPrice poiQuery);

    @Select({"<script>"
            ," select count(*) as poiCount,sum(screen_num) as screenCount from (select b.* from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId} group by b.poi_id)a "
            , "<where>"
            , "<if test='userId != null and !userId.isEmpty()'>AND a.media_id in (select media_id from user_media_list where user_id = #{userId})</if>"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'>AND a.ads_type_id = #{adsTypeId}</if>"
            , "<if test='province != null and !province.isEmpty()'>AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'>AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'>AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'>AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "</where>"
            , "</script>"})
    OrderMonitor monitorPoiCount(PoiPrice poiQuery);

    @Select({"<script>"
            ,"select sum(a.show_number) as showNumber,sum(a.touch_number) as touchNumber from (select * from order_monitor_list where order_id = #{orderId})a join poi_info_list b on a.poi_id = b.poi_id "
            , "<where>"
            , "<if test='userId != null and !userId.isEmpty()'>AND b.media_id in (select media_id from user_media_list where user_id = #{userId})</if>"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'>AND b.ads_type_id = #{adsTypeId}</if>"
            , "<if test='province != null and !province.isEmpty()'>AND b.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'>AND b.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'>AND b.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND b.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND b.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND b.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'>AND b.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='startTime != null and !startTime.isEmpty()'>AND a.time <![CDATA[ >= ]]> #{startTime}</if>"
            , "<if test='endTime != null and !endTime.isEmpty()'>AND a.time <![CDATA[ <= ]]> #{endTime}</if>"
            , "</where>"
            , "ORDER BY a.time DESC"
            , "</script>"})
    OrderMonitor monitorPlayCount(PoiPrice poiQuery);

    @Select({"<script>"
            ,"select sum(show_number) as showNumber from order_monitor_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId}"
            , "</script>"})
    OrderMonitor queryShowProgress(String orderId);

    @Select({"<script>"
            ,"select sum(show_number) as showNumber from order_monitor_list where order_id = #{orderId} and time =  #{time}"
            , "</script>"})
    OrderMonitor queryShowByTime(String orderId,String time);

    @Select({"<script>"
            ,"    select count(*) as poiCount,sum(screen_num) as screenCount from (select b.* from order_monitor_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId} group by a.poi_id)a"
            , "</script>"})
    OrderMonitor queryPoiProgress(String orderId);

    @Update({"<script>"
            , "UPDATE order_consume_list SET"
            , "show_num = (select sum(show_number) from order_monitor_list where order_id = #{orderId}  and time = #{time}) "
            , " where order_id = #{orderId} and consume_time = #{time}"
            , "</script>"})
    Integer updateShow(OrderMonitor monitor);

    @Insert({"<script>"
            , "INSERT INTO order_monitor_list"
            , "(order_id,poi_id,ads_type_id,show_number,time,create_time)"
            , "select a.order_id,b.poi_id,a.ads_type_id,(select show_number from ads_type_info where parent_id = a.ads_type_id and media_id = b.media_id) as show_number,#{time},now() from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where order_id = #{orderId}"
            , "</script>"})
    Integer SysNoticeInsert(String orderId, String time);

    @Delete({"<script>"
            , "DELETE FROM order_monitor_list where order_id = #{orderId} and time = #{time}"
            , "</script>"})
    Integer deleteMonitor(String orderId, String time);
}