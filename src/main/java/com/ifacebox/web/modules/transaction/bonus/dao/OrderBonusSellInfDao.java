package com.ifacebox.web.modules.transaction.bonus.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.transaction.bonus.model.OrderBonusInfo;
import com.ifacebox.web.modules.transaction.bonus.model.OrderBonusInfoQuery;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface OrderBonusSellInfDao {

    @Insert({"<script>"
            , "insert into order_bonus_sell_list(order_id,bonus,status,root_user,next_user,channel_agent_user,bonus_time) values(#{orderId},#{bonus},#{status},#{rootUser},#{nextUser},#{channelAgentUser},now()) "
            , "</script>"})
    Integer add(OrderBonusInfo orderBonusInfo);

    @Select({"<script>"
            ,"select b.*,o.pay_money as pay_money,o.order_name,o.create_user from order_bonus_sell_list b left join order_info_list o on b.order_id=o.order_id"
            , "<where>"
            ,"<if test='masterUser.type==2 or masterUser.type==4 '> and b.root_user=#{masterUser.username}</if>"
            ,"<if test='masterUser.type==3'> and b.channel_agent_user=#{masterUser.username}</if>"
            , "<if test='orderBonusInfoQuery.orderId != null and !orderBonusInfoQuery.orderId.isEmpty()'>AND o.order_id= #{orderBonusInfoQuery.orderId}</if>"
            , "<if test='orderBonusInfoQuery.orderName != null and !orderBonusInfoQuery.orderName.isEmpty()'>AND o.order_name= #{orderBonusInfoQuery.orderName}</if>"
            , "<if test='orderBonusInfoQuery.rootUser != null and !orderBonusInfoQuery.rootUser.isEmpty()'>AND b.root_user= #{orderBonusInfoQuery.rootUser}</if>"
            , "</where>"
            ," order by o.order_id,b.bonus_time desc "
            ,"LIMIT #{orderBonusInfoQuery.offset}, #{orderBonusInfoQuery.limit}"
            ,"</script>"})
    List<OrderBonusInfo> query(OrderBonusInfoQuery orderBonusInfoQuery,MasterUser masterUser);

    @Select({"<script>"
            ,"select count(*) from order_bonus_sell_list b left join order_info_list o on b.order_id=o.order_id"
            , "<where>"
            ,"<if test='masterUser.type==2 or masterUser.type==4 '> and b.root_user=#{masterUser.username}</if>"
            ,"<if test='masterUser.type==3'> and b.channel_agent_user=#{masterUser.username}</if>"
            , "<if test='orderBonusInfoQuery.orderId != null and !orderBonusInfoQuery.orderId.isEmpty()'>AND o.order_id= #{orderBonusInfoQuery.orderId}</if>"
            , "<if test='orderBonusInfoQuery.orderName != null and !orderBonusInfoQuery.orderName.isEmpty()'>AND o.order_name= #{orderBonusInfoQuery.orderName}</if>"
            , "<if test='orderBonusInfoQuery.rootUser != null and !orderBonusInfoQuery.rootUser.isEmpty()'>AND b.root_user= #{orderBonusInfoQuery.rootUser}</if>"
            , "</where>"
            ,"</script>"})
    Long count(OrderBonusInfoQuery orderBonusInfoQuery,MasterUser masterUser);

    @Update({"<script>"
            , "update order_bonus_sell_list set bonus=#{bonus}-#{distributeBonus},distribute_bonus=#{distributeBonus},status=#{status} where id=#{id}"
            , "</script>"})
    Integer updateBonus(OrderBonusInfo orderBonusInfo);

    @Select({"<script>"
            , "select * from order_bonus_sell_list where order_id=#{orderId} limit 1"
            , "</script>"})
    OrderBonusInfo queryByOrderId(String orderId);

    @Select({"<script>"
            , "select * from order_bonus_sell_list where order_id=#{orderId} and channel_agent_user=#{channelAgentUser} limit 1"
            , "</script>"})
    OrderBonusInfo queryByOrderIdAndChannelAgentUser(String orderId,String channelAgentUser);

}
