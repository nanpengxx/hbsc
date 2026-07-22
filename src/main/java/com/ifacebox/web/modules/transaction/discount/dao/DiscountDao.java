package com.ifacebox.web.modules.transaction.discount.dao;

import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface DiscountDao {

    @Select({"<script>"
            , "select a.*,b.title as adsTypeName from (select a.*,b.material_url,b.material_type from (select a.* from order_info_list a join master_user b on a.create_user = b.username where b.create_user = #{operateUser} and a.examine_status = 1 "
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='discountStatus != null '> AND a.discount_status =#{discountStatus}</if>"
            , "<if test='payStatus != null '> AND a.pay_status = #{payStatus}</if>"
            , ") a join material_info_list b on a.material_id = b.id)a left join ads_type_info b on a.ads_type = b.id"
            , "ORDER BY a.create_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<OrderInfo> query(OrderInfo orderInfo);

    @Select({"<script>"
            , "select count(*) from order_info_list a join master_user b on a.create_user = b.username where b.create_user = #{operateUser} and a.examine_status = 1 "
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='discountStatus != null '> AND a.discount_status =#{discountStatus}</if>"
            , "<if test='payStatus != null '> AND a.pay_status = #{payStatus}</if>"
            , "</script>"})
    Long total(OrderInfo orderInfo);

    @Select({"<script>"
            , "select a.*,b.title as adsTypeName from (select a.*,b.material_url,b.material_type from (select a.* from order_info_list a join master_user b on a.create_user = b.username where a.examine_status = 1 "
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='discountStatus != null'> AND a.discount_status =#{discountStatus}</if>"
            , "<if test='payStatus != null '> AND a.pay_status = #{payStatus}</if>"
            , ") a join material_info_list b on a.material_id = b.id)a left join ads_type_info b on a.ads_type = b.id"
            , "ORDER BY a.create_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<OrderInfo> queryExamineList(OrderInfo orderInfo);

    @Select({"<script>"
            , "select count(*) from order_info_list a join master_user b on a.create_user = b.username where a.examine_status = 1 "
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='discountStatus != null'> AND a.discount_status =#{discountStatus}</if>"
            , "<if test='payStatus != null'> AND a.pay_status = #{payStatus}</if>"
            , "</script>"})
    Long queryExamineTotal(OrderInfo orderInfo);


    @Update({"<script>"
            , "UPDATE order_info_list SET"
            , "pay_money = #{payMoney},discount_status = 0"
            , " WHERE order_id = #{orderId}"
            , "</script>"})
    Integer update(OrderInfo updateInfo);

    @Update({"<script>"
            , "UPDATE order_info_list SET"
            , "discount_status = #{discountStatus},discount_msg = #{discountMsg}"
            , " WHERE order_id = #{orderId}"
            , "</script>"})
    Integer examine(OrderInfo updateInfo);

    @Update({"<script>"
            , "UPDATE order_media_list SET"
            , "pay_money = #{payMoney}"
            , " WHERE id = #{id}"
            , "</script>"})
    Integer updateMediaPay(OrderInfo mediaOrder);
}
