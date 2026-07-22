package com.ifacebox.web.modules.transaction.order.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PushOrderDao {

    @Insert({"<script>"
            , "INSERT INTO push_order_list"
            , "(order_id,order_name,start_time,end_time,pay_money,create_user,remarks,order_status,pay_status,create_time)"
            , "VALUES ( #{orderId},#{orderName},#{startTime},#{endTime},#{payMoney},#{createUser},#{remarks},'1','1',now())"
            , "</script>"})
    Integer save(OrderInfo orderInfo);

    @Select({"<script>"
            , "select * from  push_order_list where order_status != 3 "
            , "<if test='orderId != null and !orderId.isEmpty() '> AND order_id = #{orderId}</if>"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='payStatus != null '> AND pay_status = #{payStatus}</if>"
            , "<if test='createUser != null and !createUser.isEmpty() '> AND create_user = #{createUser}</if>"
            , "<if test='orderStatus != null '> AND order_status = #{orderStatus}</if>"
            , "<if test='companyId != null and !companyId.isEmpty() '> and company_id = #{companyId} </if>"
            , "<if test='companyStatus != null and !companyStatus.isEmpty() and companyStatus==1'> and company_id is null</if>"
            , "<if test='companyStatus != null and !companyStatus.isEmpty() and companyStatus==2'> and company_id is not null</if>"
            , "ORDER BY create_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<OrderInfo> queryAll(OrderInfo orderInfo);

    @Select({"<script>"
            , "select count(*) from  push_order_list where order_status != 3 "
            , "<if test='orderId != null and !orderId.isEmpty() '> AND order_id = #{orderId}</if>"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='payStatus != null '> AND pay_status = #{payStatus}</if>"
            , "<if test='createUser != null and !createUser.isEmpty() '> AND create_user = #{createUser}</if>"
            , "<if test='orderStatus != null '> AND order_status = #{orderStatus}</if>"
            , "<if test='companyId != null and !companyId.isEmpty() '> and company_id = #{companyId} </if>"
            , "<if test='companyStatus != null and !companyStatus.isEmpty() and companyStatus==1'> and  company_id is null</if>"
            , "<if test='companyStatus != null and !companyStatus.isEmpty() and companyStatus==2'> and  company_id is not  null</if>"
            , "</script>"})
    Long queryAllTotal(OrderInfo orderInfo);

    @Select({"<script>"
            , "select * from push_order_list where order_status != 3 and create_user in  "
            ,"<foreach collection='list' index='index' item='item' open = '(' close = ')' separator = ','  >"
           ,"<if test = 'index%999 == 998'> #{item.username} ) or  create_user in ( </if>"
            ," #{item.username}"
            ,"</foreach>"
            , "<if test='orderInfo.orderId != null and !orderInfo.orderId.isEmpty() '> AND order_id = #{orderInfo.orderId}</if>"
            , "<if test='orderInfo.orderName != null and !orderInfo.orderName.isEmpty()'> AND order_name like \"%\"#{orderInfo.orderName}\"%\"</if>"
            , "<if test='orderInfo.payStatus != null '> AND pay_status = #{orderInfo.payStatus}</if>"
            , "<if test='orderInfo.createUser != null and !orderInfo.createUser.isEmpty() '> AND create_user = #{orderInfo.createUser}</if>"
            , "<if test='orderInfo.orderStatus != null '> AND order_status = #{orderInfo.orderStatus}</if>"
            , "<if test='orderInfo.companyId != null and !orderInfo.companyId.isEmpty() '> and company_id = #{orderInfo.companyId} </if>"
            , "<if test='orderInfo.companyStatus != null and !orderInfo.companyStatus.isEmpty() and orderInfo.companyStatus==1'> and company_id is null</if>"
            , "<if test='orderInfo.companyStatus != null and !orderInfo.companyStatus.isEmpty() and orderInfo.companyStatus==2'> and company_id is not null</if>"
            , "ORDER BY create_time DESC LIMIT #{orderInfo.offset}, #{orderInfo.limit}"
            , "</script>"})
    List<OrderInfo> query(@Param("orderInfo") OrderInfo orderInfo, @Param("list") List<MasterUser> allUser);

    @Select({"<script>"
            , "select count(*) from push_order_list where order_status != 3 and create_user in  "
            ,"<foreach collection='list'  index='index' item='item' open = '(' close = ')' separator = ','  >"
            ,"<if test = 'index%999 == 998'> #{item.username}  ) or  create_user in ( </if>"
            ," #{item.username}"
            ,"</foreach>"
            , "<if test='orderInfo.orderId != null and !orderInfo.orderId.isEmpty() '> AND order_id = #{orderInfo.orderId}</if>"
            , "<if test='orderInfo.orderName != null and !orderInfo.orderName.isEmpty()'> AND order_name like \"%\"#{orderInfo.orderName}\"%\"</if>"
            , "<if test='orderInfo.payStatus != null '> AND pay_status = #{orderInfo.payStatus}</if>"
            , "<if test='orderInfo.createUser != null and !orderInfo.createUser.isEmpty() '> AND create_user = #{orderInfo.createUser}</if>"
            , "<if test='orderInfo.orderStatus != null '> AND order_status = #{orderInfo.orderStatus}</if>"
            , "<if test='orderInfo.companyId != null and !orderInfo.companyId.isEmpty() '> and company_id = #{orderInfo.companyId} </if>"
            , "<if test='orderInfo.companyStatus != null and !orderInfo.companyStatus.isEmpty() and orderInfo.companyStatus==1'> and company_id is null</if>"
            , "<if test='orderInfo.companyStatus != null and !orderInfo.companyStatus.isEmpty() and orderInfo.companyStatus==2'> and company_id is not null</if>"
            , "</script>"})
    Long  total(@Param("orderInfo") OrderInfo orderInfo,@Param("list") List<MasterUser> allUser);

    @Select({"<script>"
            , "select * from  push_order_list where order_status != 3 and order_id = #{orderId}"
            , "</script>"})
    OrderInfo getOrderById(String orderId);

    @Update({"<script>"
            , "UPDATE push_order_list SET order_name = #{orderName},start_time =#{startTime},end_time =#{endTime},remarks = #{remarks},pay_money = #{payMoney},create_user= #{createUser},create_time = now()  WHERE order_id = #{orderId} "
            , "</script>"})
    Integer edit(OrderInfo orderInfo);

    @Update({"<script>"
            , "UPDATE push_order_list SET order_status = 3 WHERE order_id = #{orderId} "
            , "</script>"})
    Integer delete(String orderId);

    @Update({"<script>"
            , "UPDATE push_order_list SET pay_status = 2 WHERE order_id = #{orderId} "
            , "</script>"})
    Integer updatePayStatus(String orderId);

    @Update({"<script>"
            , "UPDATE push_order_list SET order_status = 2 WHERE order_id = #{orderId} "
            , "</script>"})
    Integer updateOrderRefund(String orderId);

    @Update({"<script>"
            ,"update push_order_list set "
            ,"company_id= #{companyId} where order_id in "
            ,"<foreach collection='list' item='item' open = '(' close = ')' separator = ','  >"
            ," #{item.orderId}"
            ,"</foreach>"
            ,"</script>"})
    Integer setOrderCompany(@Param("list")  List<OrderInfo> orderInfos,@Param("companyId") String companyId);

    @Select({"<script>"
            , "select * from  push_order_list where order_id = #{orderId} limit 1"
            , "</script>"})
    OrderInfo queryByOrderId(String orderId);

    @Select({"<script>"
            ,"select count(*) from push_order_list where company_id=#{companyId}"
            ,"</script>"})
    Long queryByCompanyId(String companyId);
}