package com.ifacebox.web.modules.transaction.bulletin.dao;

import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.transaction.bulletin.model.AreaData;
import com.ifacebox.web.modules.transaction.bulletin.model.BulletinData;
import com.ifacebox.web.modules.transaction.bulletin.model.PoiInfoDown;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface BulletinDao {
    @Select({"<script>"
            ,"select province as areaName,count(*) as areaCount from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId} group by province"
            , "</script>"})
    List<AreaData> getProvinceAreaData(BulletinData bulletinArg);

    @Select({"<script>"
            ,"select city as areaName,count(*) as areaCount from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId} "
            , "<if test='province != null and !province.isEmpty()'> and b.province like \"%\"#{province}\"%\"</if>"
            , "group by city"
            , "</script>"})
    List<AreaData> getCityAreaData(BulletinData bulletinArg);

    @Select({"<script>"
            ,"select county as areaName,count(*) as areaCount from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId} "
            , "<if test='province != null and !province.isEmpty()'> and b.province like \"%\"#{province}\"%\"</if>"
            , "group by county"
            , "</script>"})
    List<AreaData> getCountyAreaData(BulletinData bulletinArg);

    @Select({"<script>"
            ,"select * from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId} "
            , "<if test='province != null and !province.isEmpty()'> and b.province like \"%\"#{province}\"%\"</if>"
            , " order by rand()  limit #{poiOffset},#{poiLimit}"
            , "</script>"})
    List<PoiInfo> getPoiList(BulletinData bulletinArg);

    @Select({"<script>"
            ,"select * from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId} "
            , "<if test='province != null and !province.isEmpty()'> and b.province like \"%\"#{province}\"%\"</if>"
            , "</script>"})
    List<PoiInfoDown> getPoiListAll(BulletinData bulletinArg);

    @Select({"<script>"
            ,"select count(*) from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId}"
            , "</script>"})
    Integer getPoiCount(BulletinData bulletinArg);

    @Select({"<script>"
            ,"select count(*) from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId}"
            , "<if test='province != null and !province.isEmpty()'> and b.province like \"%\"#{province}\"%\"</if>"
            , "</script>"})
    Integer getPoiCountByProvince(BulletinData bulletinArg);


    @Select({"<script>"
            ,"select city as areaName,count(*) as areaCount from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId} and province like \"%\"#{province}\"%\"  group by city"
            , "</script>"})
    List<AreaData> getCityMap(BulletinData bulletinArg);

    @Select({"<script>"
            ,"select county as areaName,count(*) as areaCount from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId} and province like \"%\"#{province}\"%\"  group by county"
            , "</script>"})
    List<AreaData> getCountyMap(BulletinData bulletinArg);

    @Select({"<script>"
            , "select a.*,b.title as adsTypeName from (select a.*,b.material_url,b.material_type,b.material_name from order_info_list a left join material_info_list b on a.material_id = b.id where a.pay_status = 2 and a.order_status = 1"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND (a.order_name like \"%\"#{orderName}\"%\" or a.order_id like \"%\"#{orderId}\"%\")</if>"
            , ")a left join ads_type_info b on a.ads_type = b.id"
            , "ORDER BY a.create_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<OrderInfo> getAllOrder(OrderInfo orderInfo);


    @Select({"<script>"
            , "select b.* from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId}"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND (b.poi_name like \"%\"#{poiName}\"%\" or b.device_id like \"%\"#{deviceId}\"%\")</if>"
            , "ORDER BY b.province,b.county DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<PoiInfo> getAllTerminal(PoiInfo poiInfo);

    @Insert({"<script>"
            , "INSERT INTO order_poi_photo"
            , "(id,order_id,poi_id,file_path,status,create_time)"
            , "VALUES ( #{id},#{orderId},#{poiId},#{filePath},0,now())"
            , "</script>"})
    Integer savePhoto(PoiInfo poiInfo);

    @Select({"<script>"
            , "select order_id,poi_id,status,file_path from order_poi_photo where id = #{id}"
            , "</script>"})
    PoiInfo queryPhotoById(String id);

    @Delete({"<script>"
            , "DELETE FROM order_poi_photo WHERE id = #{id}"
            , "</script>"})
    Integer deletePhoto(String id);

    @Select({"<script>"
            , "select * from order_poi_photo where order_id = #{orderId} and poi_id = #{poiId}"
            , "</script>"})
    List<PoiInfo> queryPhoto(PoiInfo poiInfo);

    @Update({"<script>"
            , "UPDATE order_poi_photo SET status = 1 where order_id = #{orderId} and poi_id = #{poiId} "
            , "</script>"})
    Integer photoStatus(PoiInfo poiInfo);

    @Select({"<script>"
            , "select b.poi_id,b.device_id,b.province,b.city,b.county,b.poi_name,b.poi_address,a.file_path,a.create_time from order_poi_photo a join poi_info_list b on a.poi_id = b.poi_id where a.order_id = #{orderId}"
            , "</script>"})
    List<PoiInfo> getPhotoListByOrderId(String orderId);
}
