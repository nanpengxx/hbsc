package com.ifacebox.web.modules.transaction.order.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.tackle.model.TackleInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Mapper
@Component
public interface OrderInfoDao {

    @Insert({"<script>"
            , "INSERT INTO order_info_list"
            , "(order_id,order_name,ads_type,start_time,end_time,material_id,create_user,remarks)"
            , "VALUES ( #{orderId},#{orderName}, #{adsType},#{startTime},#{endTime},#{materialId},#{createUser},#{remarks})"
            , "</script>"})
    Integer save(OrderInfo orderInfo);

    @Update({"<script>"
            , "update order_info_list set order_name = #{orderName},ads_type = #{adsType},start_time = #{startTime},end_time = #{endTime},material_id = #{materialId},remarks = #{remarks},discount_status = 0,discount_msg='',examine_status=0,examine_msg='',schedule_status=0,schedule_msg='' where order_id = #{orderId}"
            , "</script>"})
    Integer edit(OrderInfo orderInfo);

    @Select({"<script>"
            , "select a.*,b.title as adsTypeName from (select a.*,b.material_url,b.material_type,b.material_name from order_info_list a left join material_info_list b on a.material_id = b.id where a.create_user = #{createUser} "
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='examineStatus != null '> AND a.examine_status =#{examineStatus}</if>"
            , "<if test='payStatus != null '> AND a.pay_status = #{payStatus}</if>"
            , ")a left join ads_type_info b on a.ads_type = b.id"
            , "ORDER BY a.create_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<OrderInfo> query(OrderInfo orderInfo);

    @Select({"<script>"
            , "select a.*,b.title as adsTypeName from (select a.*,b.material_url,b.material_type from order_info_list a left join material_info_list b on a.material_id = b.id where a.create_user = #{createUser} "
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='examineStatus != null '> AND a.examine_status =#{examineStatus}</if>"
            , "<if test='payStatus != null '> AND a.pay_status = #{payStatus}</if>"
            , ")a left join ads_type_info b on a.ads_type = b.id"
            , " ORDER BY a.create_time DESC "
            , "</script>"})
    List<OrderInfo> queryAll(OrderInfo orderInfo);

    @Select({"<script>"
            , "select a.*,b.title as adsTypeName,mc.company from (select a.*,b.material_url,b.material_type from order_info_list a left join material_info_list b on a.material_id = b.id where a.create_user in  "
            ,"<foreach collection='list' index='index' item='item' open = '(' separator=',' close = ')'  >"
            ,"<if test = 'index%999 == 998'> #{item.username}  ) or  a.create_user in ( </if>"
            ," #{item.username}"
            ,"</foreach>"
            , "<if test='orderInfo.orderName != null and !orderInfo.orderName.isEmpty()'> AND a.order_name like \"%\"#{orderInfo.orderName}\"%\"</if>"
            , "<if test='orderInfo.examineStatus != null '> AND a.examine_status =#{orderInfo.examineStatus}</if>"
            , "<if test='orderInfo.payStatus != null '> AND a.pay_status = #{orderInfo.payStatus}</if>"
            , ")a left join ads_type_info b on a.ads_type = b.id left join master_company mc on a.company_id=mc.id"
            ,"<where>"
            , "<if test='orderInfo.createUser != null and !orderInfo.createUser.isEmpty() '> and a.create_user like concat('%',#{orderInfo.createUser},'%')</if>"
            , "<if test='orderInfo.companyId != null and !orderInfo.companyId.isEmpty() '> and mc.id=#{orderInfo.companyId}</if>"
            , "<if test='orderInfo.companyStatus != null and !orderInfo.companyStatus.isEmpty() and orderInfo.companyStatus==1'> and  (a.company_id is null or a.company_id='')</if>"
            , "<if test='orderInfo.companyStatus != null and !orderInfo.companyStatus.isEmpty() and orderInfo.companyStatus==2'> and  (a.company_id is not  null and  a.company_id!='')</if>"
            ,"</where>"
            , "ORDER BY a.end_time DESC  LIMIT #{orderInfo.offset}, #{orderInfo.limit}"
            , "</script>"})
    List<OrderInfo> queryAll1(@Param("orderInfo") OrderInfo orderInfo,@Param("list") List<MasterUser> allUser);

    @Select({"<script>"
            , "select count(*) from (select a.*,b.material_url,b.material_type from order_info_list a left join material_info_list b on a.material_id = b.id where a.create_user in  "
            ,"<foreach collection='list' index='index' item='item' open = '(' separator=',' close = ')'  >"
            ,"<if test = 'index%999 == 998'> #{item.username}  ) or  a.create_user in ( </if>"
            ," #{item.username}"
            ,"</foreach>"
            , "<if test='orderInfo.orderName != null and !orderInfo.orderName.isEmpty()'> AND a.order_name like \"%\"#{orderInfo.orderName}\"%\"</if>"
            , "<if test='orderInfo.examineStatus != null '> AND a.examine_status =#{orderInfo.examineStatus}</if>"
            , "<if test='orderInfo.payStatus != null '> AND a.pay_status = #{orderInfo.payStatus}</if>"
            , ")a left join ads_type_info b on a.ads_type = b.id left join master_company mc on a.company_id=mc.id"
            ,"<where>"
            , "<if test='orderInfo.createUser != null and !orderInfo.createUser.isEmpty() '> and a.create_user like concat('%',#{orderInfo.createUser},'%')</if>"
            , "<if test='orderInfo.companyId != null and !orderInfo.companyId.isEmpty() '> and mc.id=#{orderInfo.companyId}</if>"
            , "<if test='orderInfo.companyStatus != null and !orderInfo.companyStatus.isEmpty() and orderInfo.companyStatus==1'> and  (a.company_id is null or a.company_id='')</if>"
            , "<if test='orderInfo.companyStatus != null and !orderInfo.companyStatus.isEmpty() and orderInfo.companyStatus==2'> and  (a.company_id is not  null and  a.company_id!='')</if>"
            ,"</where>"
            , "</script>"})
    Long  totalAll1(@Param("orderInfo") OrderInfo orderInfo,@Param("list") List<MasterUser> allUser);

    @Select({"<script>"
            , "SELECT COUNT(*) FROM order_info_list where create_user = #{createUser}"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='examineStatus != null '> AND examine_status =#{examineStatus}</if>"
            , "<if test='payStatus != null '> AND pay_status = #{payStatus}</if>"
            , "</script>"})
    Long total(OrderInfo orderInfo);

    @Select({"<script>"
            , "select * from order_info_list where order_id = #{orderId}"
            , "</script>"})
    OrderInfo getOrderById(String orderId);

    @Select({"<script>"
            , "select a.*,(select title from ads_type_info where id = (select parent_id from  ads_type_info where id = b.adslot_id)) as adsTypeName,(select parent_id from  ads_type_info where id = b.adslot_id) as adsTypeId,(select media_name from media_info_list where media_id = a.media_id ) as media_name,(select title from industry_scene_info where id = a.industry_id) as industry_name,(select title from industry_scene_info where id = a.scene_id) as scene_name,b.price from  poi_info_list a join (select a.* from poi_adslot_price a join ads_type_info b on a.adslot_id = b.id order by a.poi_id) b on a.poi_id = b.poi_id "
            , "<where>"
            , " and a.display = 1"
            , "<if test='adslotId != null and !adslotId.isEmpty()'> AND b.adslot_id in (${adslotId})</if>"
            , "<if test='province != null and !province.isEmpty()'> AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "<if test='poiStatus != null and !poiStatus.isEmpty()'>AND a.poi_status = #{poiStatus}</if>"
            , "</where>"
            , " LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<PoiPrice> getAllOrderPoi(PoiPrice p);

    @Select({"<script>"
            , "select count(*) from  poi_info_list a join (select a.* from poi_adslot_price a join ads_type_info b on a.adslot_id = b.id) b on a.poi_id = b.poi_id "
            , "<where>"
            , " and a.display = 1"
            , "<if test='adslotId != null and !adslotId.isEmpty()'> AND b.adslot_id in (${adslotId})</if>"
            , "<if test='province != null and !province.isEmpty()'> AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'> AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'> AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'> AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'> AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "<if test='poiStatus != null and !poiStatus.isEmpty()'>AND a.poi_status = #{poiStatus}</if>"
            , "</where>"
            , "</script>"})
    Long getAllPoiTotal(PoiPrice p);

    @Select({"<script>"
            , "select a.*,(select title from ads_type_info where id = (select parent_id from  ads_type_info where id = b.adslot_id)) as adsTypeName,(select parent_id from  ads_type_info where id = b.adslot_id) as adsTypeId,(select media_name from media_info_list where media_id = a.media_id ) as media_name,(select title from industry_scene_info where id = a.industry_id) as industry_name,(select title from industry_scene_info where id = a.scene_id) as scene_name,b.price from  poi_info_list a join (select a.* from poi_adslot_price a join ads_type_info b on a.adslot_id = b.id order by a.poi_id) b on a.poi_id = b.poi_id "
            , "<where>"
            , " and a.display = 1"
            , "<if test='adslotId != null and !adslotId.isEmpty()'> AND b.adslot_id in (${adslotId})</if>"
            , "<if test='province != null and !province.isEmpty()'> AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'> AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'> AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'> AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "<if test='poiStatus != null and !poiStatus.isEmpty()'>AND a.poi_status = #{poiStatus}</if>"
            , "</where>"
            , "</script>"})
    List<PoiPrice> getAllDownOrderPoi(PoiPrice p);

    @Select({"<script>"
            ,"select count(*) from poi_info_list a join order_poi_list b on a.poi_id = b.poi_id "
            , "<if test='province != null and !province.isEmpty()'> AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'> AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='orderId != null and !orderId.isEmpty()'> AND b.order_id = #{orderId}</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'> AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "</script>"})
    Long getManagePoiTotal(PoiPrice p);

    @Select({"<script>"
            ,"select a.*,(select title from ads_type_info where id = a.ads_type_id)as adsTypeName,(select media_name from media_info_list where media_id = a.media_id ) as media_name,(select title from industry_scene_info where id = a.industry_id) as industry_name,(select title from industry_scene_info where id = a.scene_id) as scene_name from (select a.*,b.price,b.adslot_id from (select a.ads_type_id,b.* from (select * from order_poi_list where order_id = #{orderId})a join poi_info_list b on a.poi_id = b.poi_id)a join poi_adslot_price b on a.poi_id = b.poi_id)a join ads_type_info b on a.adslot_id = b.id where b.parent_id = a.ads_type_id"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'> AND a.ads_type_id = #{adsTypeId}</if>"
            , "<if test='province != null and !province.isEmpty()'> AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'> AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'> AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<PoiPrice> getManagePoi(PoiPrice p);

    @Select({"<script>"
            ,"select a.*,(select title from ads_type_info where id = a.ads_type_id)as adsTypeName,(select media_name from media_info_list where media_id = a.media_id ) as media_name,(select title from industry_scene_info where id = a.industry_id) as industry_name,(select title from industry_scene_info where id = a.scene_id) as scene_name from (select a.*,b.price,b.adslot_id from (select a.ads_type_id,b.* from (select * from order_poi_list where order_id = #{orderId})a join poi_info_list b on a.poi_id = b.poi_id)a join poi_adslot_price b on a.poi_id = b.poi_id)a join ads_type_info b on a.adslot_id = b.id where b.parent_id = a.ads_type_id"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'> AND a.ads_type_id = #{adsTypeId}</if>"
            , "<if test='province != null and !province.isEmpty()'> AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'> AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "</script>"})
    List<PoiPrice> downManagePoi(PoiPrice p);

    @Insert({"<script>"
            , "INSERT INTO order_poi_list"
            , "(order_id,poi_id,ads_type_id)"
            , "VALUES (#{orderId},#{poiId},#{adsTypeId})"
            , "</script>"})
    Integer addPoi(String orderId, String poiId,String adsTypeId);

    @Select({"<script>"
            , "select * from order_poi_list where order_id = #{orderId} and poi_id = #{poiId} and ads_type_id = #{adsType}"
            , "</script>"})
    PoiPrice findOrderAndPoi(String orderId, String poiId,String adsType);

    @Delete({"<script>"
            , "DELETE FROM order_poi_list where order_id = #{orderId} and poi_id = #{poiId} and ads_type_id = #{adsTypeId}"
            , "</script>"})
    Integer delPoi(String orderId, String poiId,String adsTypeId);

    @Select({"<script>"
            , "select  sum(b.screen_num*c.price) as price from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id join poi_adslot_price c on c.poi_id = b.poi_id join ads_type_info d on c.adslot_id = d.id where a.ads_type_id = d.parent_id and a.order_id =  #{orderId}"
            , "</script>"})
    Double getTheoryMoney(OrderInfo orderInfo);

    @Update({"<script>"
            , "UPDATE order_info_list SET"
            , "theory_money = #{money},pay_money =#{money},consume_day = #{consumeDay},update_time = now()"
            , " WHERE order_id = #{orderId}"
            , "</script>"})
    Integer updateTheoryMoney(String orderId, String money,String consumeDay);

    @Select({"<script>"
            ,"select count(*) from order_poi_list where order_id = #{orderId}"
            , "</script>"})
    Long poiNumber(String orderID);


    @Delete({"<script>"
            , "DELETE FROM order_info_list WHERE order_id = #{orderId}"
            , "</script>"})
    Integer delete(String orderId);

    @Delete({"<script>"
            , "DELETE FROM order_poi_list WHERE order_id = #{orderId}"
            , "</script>"})
    Integer deletePoi(String orderId);

     @Select({"<script>"
            , "select a.poi_id,b.parent_id as adsTypeId from (select a.*,b.adslot_id from poi_info_list a join poi_adslot_price b on a.poi_id = b.poi_id where a.display = 1) a join ads_type_info b on a.adslot_id = b.id "
            , "<if test='province != null and !province.isEmpty()'> AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'> AND b.parent_id = #{adsTypeId}</if>"
            , "</script>"})
    List<PoiPrice> getBulkPoiList(PoiPrice p);

    @Select({"<script>"
            , "select b.* from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id  where a.order_id = #{orderId} group by b.media_id"
            , "</script>"})
    List<PoiInfo> getMediaByOrder(String orderId);
    @Update({"<script>"
            , "UPDATE order_info_list SET"
            , "examine_status = #{examineStatus},examine_msg = #{examineMsg}"
            , " WHERE order_id = #{orderId}"
            , "</script>"})
    Integer examine(OrderInfo updateInfo);

    @Select({"<script>"
            , "select a.*,b.material_url,b.material_type,mc.company from (select a.* from order_info_list a join master_user b on a.create_user = b.username "
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='examineStatus != null '> AND a.examine_status =#{examineStatus}</if>"
            , "<if test='payStatus != null '> AND a.pay_status = #{payStatus}</if>"
            , "<if test='scheduleStatus != null '> AND a.schedule_status =#{scheduleStatus}</if>"
            , "<if test='salespersonStatus != null '> AND a.salesperson_status =#{salespersonStatus}</if>"
            , "<if test='createUser != null and !createUser.isEmpty() '> AND a.create_user like concat('%',#{createUser},'%')</if>"
            , ") a join material_info_list b on a.material_id = b.id left join master_company mc on a.company_id=mc.id"
            ,"<where>"
            , "<if test='companyId != null and !companyId.isEmpty() '> and mc.id=#{companyId}</if>"
            , "<if test='companyStatus != null and !companyStatus.isEmpty() and companyStatus==1'> and  (a.company_id is null or a.company_id='')</if>"
            , "<if test='companyStatus != null and !companyStatus.isEmpty() and companyStatus==2'> and  (a.company_id is not  null and  a.company_id!='')</if>"
            ,"</where>"
            , "ORDER BY a.end_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<OrderInfo> queryExamineList(OrderInfo orderInfo);

    @Select({"<script>"
            , "select count(*) from (select a.* from order_info_list a join master_user b on a.create_user = b.username "
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='examineStatus != null '> AND a.examine_status =#{examineStatus}</if>"
            , "<if test='payStatus != null '> AND a.pay_status = #{payStatus}</if>"
            , "<if test='scheduleStatus != null '> AND a.schedule_status =#{scheduleStatus}</if>"
            , "<if test='salespersonStatus != null '> AND a.salesperson_status =#{salespersonStatus}</if>"
            , "<if test='createUser != null and !createUser.isEmpty() '> AND a.create_user like concat('%',#{createUser},'%')</if>"
            , ") a join material_info_list b on a.material_id = b.id left join master_company mc on a.company_id=mc.id"
            ,"<where>"
            , "<if test='companyId != null and !companyId.isEmpty() '> and mc.id=#{companyId}</if>"
            , "<if test='companyStatus != null and !companyStatus.isEmpty() and companyStatus==1'> and  (a.company_id is null or a.company_id='')</if>"
            , "<if test='companyStatus != null and !companyStatus.isEmpty() and companyStatus==2'> and  (a.company_id is not  null and  a.company_id!='')</if>"
            ,"</where>"
            , "</script>"})
    Long queryExamineTotal(OrderInfo orderInfo);

    @Select({"<script>"
            , "select * from order_info_list where pay_status = 2 and order_id = #{orderId} "
            , "</script>"})
    OrderInfo isPay(String orderId);

    @Update({"<script>"
            , "UPDATE order_info_list SET"
            , "pay_status = 2"
            , " WHERE order_id = #{orderId}"
            , "</script>"})
    Integer updatePayStatus(String orderId);

    @Select({"<script>"
            , "select count(*) from order_info_list where material_id = #{materialId} "
            , "</script>"})
    Long queryByMaterial(Integer materialId);

    @Select({"<script>"
            , "select master_user from master_user where username = #{userName} "
            , "</script>"})
    String getRootUser(String userName);

    @Insert({"<script>"
            , "INSERT INTO order_bonus_list"
            , "(order_id,root_user,channel_agent_user)"
            , "VALUES (#{orderId},#{userName},#{channelAgentUser})"
            , "</script>"})
    Integer insertBonus(String orderId, String userName,String channelAgentUser);

    @Select({"<script>"
            ,"select  sum(b.screen_num*c.price) as price from order_poi_list a join poi_info_list b on a.poi_id = b.poi_id join poi_adslot_price c on c.poi_id = b.poi_id join ads_type_info d on c.adslot_id = d.id where a.ads_type_id = d.parent_id and a.order_id = #{orderId} and b.media_id = #{mediaId}"
            , "</script>"})
    String getMediaMoney(String orderId, String mediaId);

    @Select({"<script>"
            , "SELECT COUNT(*) FROM order_media_list where order_id = #{orderId} and media_id = #{mediaId}"
            , "</script>"})
    Long mediaCount(String orderId, String mediaId);

    @Insert({"<script>"
            , "INSERT INTO order_media_list"
            , "(order_id,media_id,theory_money,pay_money,examine_status,examine_msg)"
            , "VALUES (#{orderId},#{mediaId},#{money},#{money},0,'')"
            , "</script>"})
    Integer insertMediaOrder(String orderId, String mediaId, BigDecimal money);

    @Update({"<script>"
            , "UPDATE order_media_list SET theory_money = #{money},pay_money =#{money},examine_status=0,examine_msg='' WHERE order_id = #{orderId} and media_id = #{mediaId} "
            , "</script>"})
    Integer updateMediaOrder(String orderId, String mediaId, BigDecimal money);

    @Select({"<script>"
            ,"select count(*) from poi_info_list a join order_poi_list b on a.poi_id = b.poi_id and a.media_id in (select media_id from user_media_list where user_id = #{userId})"
            , "<if test='province != null and !province.isEmpty()'> AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='orderId != null and !orderId.isEmpty()'> AND b.order_id = #{orderId}</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "</script>"})
    Long getMediaManagePoiTotal(PoiPrice p);

    @Select({"<script>"
            ,"select a.*,(select title from ads_type_info where id = a.ads_type_id)as adsTypeName,(select media_name from media_info_list where media_id = a.media_id) as media_name,(select title from industry_scene_info where id = a.industry_id) as industry_name,(select title from industry_scene_info where id = a.scene_id) as scene_name from (select a.*,b.price,b.adslot_id from (select a.ads_type_id,b.* from (select * from order_poi_list where order_id = #{orderId})a join poi_info_list b on a.poi_id = b.poi_id)a join poi_adslot_price b on a.poi_id = b.poi_id)a join ads_type_info b on a.adslot_id = b.id where b.parent_id = a.ads_type_id and a.media_id in (select media_id from user_media_list where user_id = #{userId})"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'> AND a.ads_type_id = #{adsTypeId}</if>"
            , "<if test='province != null and !province.isEmpty()'> AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<PoiPrice> getMediaManagePoi(PoiPrice p);


    @Select({"<script>"
            ,"select a.*,(select title from ads_type_info where id = a.ads_type_id)as adsTypeName,(select media_name from media_info_list where media_id = a.media_id ) as media_name,(select title from industry_scene_info where id = a.industry_id) as industry_name,(select title from industry_scene_info where id = a.scene_id) as scene_name from (select a.*,b.price,b.adslot_id from (select a.ads_type_id,b.* from (select * from order_poi_list where order_id = #{orderId})a join poi_info_list b on a.poi_id = b.poi_id)a join poi_adslot_price b on a.poi_id = b.poi_id)a join ads_type_info b on a.adslot_id = b.id where b.parent_id = a.ads_type_id and a.media_id in (select media_id from user_media_list where user_id = #{userId})"
            , "<if test='adsTypeId != null and !adsTypeId.isEmpty()'> AND a.ads_type_id = #{adsTypeId}</if>"
            , "<if test='province != null and !province.isEmpty()'> AND a.province = #{province}</if>"
            , "<if test='city != null and !city.isEmpty()'> AND a.city = #{city}</if>"
            , "<if test='county != null and !county.isEmpty()'> AND a.county = #{county}</if>"
            , "<if test='mediaId != null and !mediaId.isEmpty()'>AND a.media_id = #{mediaId}</if>"
            , "<if test='industryId != null and !industryId.isEmpty()'>AND a.industry_id = #{industryId}</if>"
            , "<if test='sceneId != null and !sceneId.isEmpty()'>AND a.scene_id = #{sceneId}</if>"
            , "<if test='poiName != null and !poiName.isEmpty()'> AND a.poi_name like \"%\"#{poiName}\"%\"</if>"
            , "<if test='poiLabel != null and !poiLabel.isEmpty()'>AND a.poi_label like \"%\"#{poiLabel}\"%\"</if>"
            , "</script>"})
    List<PoiPrice> downMediaManagePoi(PoiPrice p);

    @Update({"<script>"
            , "UPDATE order_info_list SET"
            , "schedule_status = #{scheduleStatus},schedule_msg = #{scheduleMsg}"
            , " WHERE order_id = #{orderId}"
            , "</script>"})
    Integer scheduleExamine(OrderInfo updateInfo);


    @Update({"<script>"
            , "UPDATE order_info_list SET"
            , "salesperson_status = #{salespersonStatus},salesperson_msg = #{salespersonMsg}"
            , " WHERE order_id = #{orderId}"
            , "</script>"})
    Integer salespersonExamine(OrderInfo updateInfo);

    @Select({"<script>"
            , "select * from order_info_list where pay_status = 2 and order_status = 1 and start_time <![CDATA[ <= ]]> #{time} and #{time} <![CDATA[ <= ]]> end_time"
            , "</script>"})
    List<OrderInfo> findPlayOrder(String time);


    @Insert({"<script>"
            , "INSERT INTO order_consume_list"
            , "(order_id,show_num,consume_money,consume_time)"
            , "VALUES (#{orderId},#{showNumber},#{money},#{time})"
            , "</script>"})
    Integer insertConsume(String orderId, Integer showNumber, BigDecimal money, String time);

    @Update({"<script>"
            , "UPDATE order_info_list SET"
            , "consume_money = #{money}"
            , " WHERE order_id = #{orderId}"
            , "</script>"})
    Integer updateConsume(String orderId,BigDecimal money);

    @Update({"<script>"
            ,"update order_info_list set "
            ,"company_id=#{companyId} where order_id in "
            ,"<foreach collection='list' item='item' open = '(' close = ')' separator = ','  >"
            ," #{item.orderId}"
            ,"</foreach>"
            ,"</script>"})
    Integer updateOrderCompanyId(@Param("list")  List<OrderInfo> orderInfos,@Param("companyId") String companyId);

    @Select({"<script>"
            ,"select count(*) from order_info_list where company_id=#{companyId}"
            ,"</script>"})
    Long queryByCompanyId(String companyId);

    @Select({"<script>"
            ,"select * from  order_info_list  where order_id in "
            ,"<foreach collection='list' index='index' item='item' open = '(' separator=',' close = ')'  >"
            ,"<if test = 'index%999 == 998'> '1') or  order_id in ( </if>"
            ," #{item.orderId} "
            ,"</foreach>"
            ,"</script>"})
    List<OrderInfo> queryTest(@Param("list")  List<OrderInfo> orderInfos);

    @Select({"<script>"
            ,"select * from  order_info_list where 1=1 "
            , "<if test='1==1'>AND 1=1</if>"
            , "<if test='2==2'>AND 2=2</if>"
            ,"</script>"})
    List<OrderInfo> queryTest1();
}
