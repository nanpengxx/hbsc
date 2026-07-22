package com.ifacebox.web.modules.transaction.bonus.dao;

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
public interface OrderBonusInfoDao {

    @Insert({"<script>"
            , "insert into order_bonus_list(order_id,bonus,lock,root_user,bonus_user,bonus_time) values(#{orderId},#{bonus},#{lock},#{rootUser},#{bonus_user},now()) "
            , "</script>"})
    Integer add(OrderBonusInfo orderBonusInfo);

    @Select({"<script>"
            ,"select b.*,o.pay_money as pay_money,o.order_name,o.create_user,o.order_status,o.end_time,o.start_time from order_bonus_list b left join order_info_list o on b.order_id=o.order_id"
            , "<where>"
            , "<if test='orderId != null and !orderId.isEmpty()'>AND o.order_id= #{orderId}</if>"
            , "<if test='orderName != null and !orderName.isEmpty()'>AND o.order_name= #{orderName}</if>"
            , "<if test='rootUser != null and !rootUser.isEmpty()'>AND b.root_user= #{rootUser}</if>"
            , "</where>"
            ," order by b.bonus_time desc "
            ,"LIMIT #{offset}, #{limit}"
            ,"</script>"})
    List<OrderBonusInfo> query(OrderBonusInfoQuery orderBonusInfoQuery);


    @Select({"<script>"
            ,"select b.*,o.pay_money as pay_money,o.order_name,o.create_user from order_bonus_list b left join order_info_list o on b.order_id=o.order_id where  b.root_user= #{rootUser} and status = 1 group by create_user"
            ,"</script>"})
    List<OrderBonusInfo> queryByRootUser(String rootUser);

    @Select({"<script>"
            ,"select count(*) from order_bonus_list b left join order_info_list o on b.order_id=o.order_id"
            , "<where>"
            , "<if test='orderId != null and !orderId.isEmpty()'>AND o.order_id= #{orderId}</if>"
            , "<if test='orderName != null and !orderName.isEmpty()'>AND o.order_name= #{orderName}</if>"
            , "<if test='rootUser != null and !rootUser.isEmpty()'>AND b.root_user= #{rootUser}</if>"
            , "</where>"
            ,"</script>"})
    Long count(OrderBonusInfoQuery orderBonusInfoQuery);

    @Update({"<script>"
            , "update order_bonus_list set bonus=#{bonus},status=#{status},bonus_time=now(),commission_rate=#{commissionRate} where id=#{id}"
            , "</script>"})
    Integer updateBonus(OrderBonusInfo orderBonusInfo);

    @Update({"<script>"
            , "update finance_recharge_info set total_income = total_income+#{bonus} where user_id=#{userId}"
            , "</script>"})
    Integer updateYitouIncome(Integer userId,Double bonus);
}
