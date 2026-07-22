package com.ifacebox.web.modules.transaction.order.dao;

import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;
@Mapper
@Component
public interface OrderConsumeDao {

    @Select({"<script>"
            ,"select sum(a.consume_money) as consume_money from order_consume_list a join order_info_list b on a.order_id = b.order_id "
            , "<where>"
            , "<if test='orderId!=null and !orderId.isEmpty()'> and a.order_id = #{orderId}</if>"
            , "<if test='createUser!=null and !createUser.isEmpty()'> and b.create_user = #{createUser}</if>"
            , "<if test='startTime!=null and !startTime.isEmpty()'> and a.consume_time <![CDATA[ >= ]]> #{startTime}</if>"
            , "<if test='endTime!=null and !endTime.isEmpty()'> and a.consume_time <![CDATA[ <= ]]> #{endTime}</if>"
            , "</where>"
            , "</script>"})
    List<OrderInfo> findConsumeCard(OrderInfo orderInfo);


    @Select({"<script>"
            ,"select sum(a.consume_money) as consume_money,consume_time,count(*) as orderNum,sum(show_num) as show_num from order_consume_list a join order_info_list b on a.order_id = b.order_id where b.create_user = #{userName} and a.consume_time = #{time} "
            , "<if test='orderId!=null and !orderId.isEmpty()'> and a.order_id = #{orderId}</if>"
            , "</script>"})
    OrderInfo queryByTime(String orderId,String userName, String time);

    @Select({"<script>"
            ,"select sum(a.consume_money) as consume_money,count(*) as orderNum from order_consume_list a join order_info_list b on a.order_id = b.order_id "
            , "<where>"
            , "<if test='orderId!=null and !orderId.isEmpty()'> and a.order_id = #{orderId}</if>"
            , "<if test='createUser!=null and !createUser.isEmpty()'> and b.create_user = #{createUser}</if>"
            , "<if test='startTime!=null and !startTime.isEmpty()'> and a.consume_time <![CDATA[ >= ]]> #{startTime}</if>"
            , "<if test='endTime!=null and !endTime.isEmpty()'> and a.consume_time <![CDATA[ <= ]]> #{endTime}</if>"
            , "</where>"
            , " group by a.consume_time  LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<OrderInfo> queryList(OrderInfo orderInfo);

    @Select({"<script>"
            ,"select a.*,b.* from order_consume_list a join order_info_list b on a.order_id = b.order_id "
            , "<where>"
            , "<if test='orderId!=null and !orderId.isEmpty()'> and a.order_id = #{orderId}</if>"
            , "<if test='createUser!=null and !createUser.isEmpty()'> and b.create_user = #{createUser}</if>"
            , "<if test='consumeTime!=null and !consumeTime.isEmpty()'> and a.consume_time = #{consumeTime}</if>"
            , "</where>"
            , "</script>"})
    List<OrderInfo> findOrderInfo(String orderId,String createUser, String consumeTime);
}
