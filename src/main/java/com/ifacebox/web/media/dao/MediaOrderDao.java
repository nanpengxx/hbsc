package com.ifacebox.web.media.dao;

import com.ifacebox.web.media.model.MaterialList;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface MediaOrderDao {


    @Select({"<script>"
            , "select a.user_id,c.order_id,c.order_name,c.material_id,c.start_time,c.end_time,c.examine_status as sc_examine_status,c.examine_msg as sc_examine_msg,c.update_time,c.discount_status,c.pay_status,c.order_status,b.media_id,sum(b.theory_money)as theory_money,sum(b.pay_money) as pay_money,b.examine_status,b.examine_msg,d.material_url,d.material_type from user_media_list a join order_media_list b on a.media_id = b.media_id join order_info_list c on b.order_id = c.order_id join material_info_list d on c.material_id = d.id where a.user_id = #{userId}"
            , "<if test='orderInfo.orderName != null and !orderInfo.orderName.isEmpty()'> AND c.order_name like \"%\"#{orderInfo.orderName}\"%\"</if>"
            , "<if test='orderInfo.examineStatus != null '> AND b.examine_status =#{orderInfo.examineStatus}</if>"
            , "<if test='orderInfo.payStatus != null '> AND c.pay_status = #{orderInfo.payStatus}</if>"
            , " group by b.order_id ORDER BY c.create_time DESC LIMIT #{orderInfo.offset}, #{orderInfo.limit}"
            , "</script>"})
    List<OrderInfo> queryList(OrderInfo orderInfo,Integer userId);

    @Select({"<script>"
            ,"select count(*) from ("
            , "select a.user_id,c.order_id,c.order_name,c.material_id,c.start_time,c.end_time,c.examine_status as sc_examine_status,c.examine_msg as sc_examine_msg,c.update_time,b.media_id,sum(b.theory_money)as theory_money,sum(b.pay_money) as pay_money,b.examine_status,b.examine_msg,d.material_url,d.material_type from user_media_list a join order_media_list b on a.media_id = b.media_id join order_info_list c on b.order_id = c.order_id join material_info_list d on c.material_id = d.id  where a.user_id = #{userId}"
            , "<if test='orderInfo.orderName != null and !orderInfo.orderName.isEmpty()'> AND c.order_name like \"%\"#{orderInfo.orderName}\"%\"</if>"
            , "<if test='orderInfo.examineStatus != null '> AND b.examine_status =#{orderInfo.examineStatus}</if>"
            , "<if test='orderInfo.payStatus != null '> AND c.pay_status = #{orderInfo.payStatus}</if>"
            , " group by b.order_id "
            ,")a"
            , "</script>"})
    Long queryTotal(OrderInfo orderInfo,Integer userId);

    @Update({"<script>"
            , "UPDATE order_media_list SET"
            , "examine_status = #{orderInfo.examineStatus},examine_msg = #{orderInfo.examineMsg}"
            , " WHERE order_id = #{orderInfo.orderId} and media_id in (select media_id from user_media_list where user_id = #{userId})"
            , "</script>"})
    Integer examine(OrderInfo orderInfo, Integer userId);

    @Select({"<script>"
            , "select count(*) from order_media_list where order_id = #{orderId}"
            , "</script>"})
    Long queryExResultTotal(OrderInfo orderInfo);

    @Select({"<script>"
            , "select a.*,b.media_name from order_media_list a left join media_info_list b on a.media_id = b.media_id where a.order_id = #{orderId}"
            , "</script>"})
    List<OrderInfo> queryExResultList(OrderInfo orderInfo);

    @Select({"<script>"
            , "select count(*) from order_media_list where order_id = #{orderId} and examine_status!=1"
            , "</script>"})
    Long judge(OrderInfo orderInfo);

    @Select({"<script>"
            , "select  * from order_media_list where order_id = #{orderId}"
            , "</script>"})
    List<OrderInfo> queryMediaOrderById(String orderId);

    @Select({"<script>"
            , "select a.order_id,a.material_id,a.start_time,a.end_time,a.pay_status,c.material_type,c.material_size,c.material_md5,c.material_url from order_info_list a join order_poi_list b  on a.order_id = b.order_id join material_info_list c on a.material_id = c.id where a.pay_status = 2 and a.start_time <![CDATA[ <= ]]> now() and now() <![CDATA[ <= ]]> a.end_time  and b.ads_type_id = #{type} and b.poi_id = #{poiId} "
            , "</script>"})
    List<MaterialList> queryMediaOrderList(String poiId, String type);



    @Update({"<script>"
            , "UPDATE order_monitor_list SET"
            , "show_number = #{value},create_time = now(),update_time = now()"
            , " WHERE order_id = #{orderId} and poi_id = #{poiId} and ads_type_id = #{adType} and time = #{time}"
            , "</script>"})
    Integer updateNoticeLog(String orderId, String poiId, String adType, String time, int value);

    @Update({"<script>"
            , "insert into order_monitor_list (order_id,poi_id,ads_type_id,time,show_number,update_time) values (#{orderId},#{poiId},#{adType},#{time},#{value},now())"
            , "</script>"})
    Integer insertNoticeLog(String orderId, String poiId, String adType, String time, int value);
}
