package com.ifacebox.web.modules.finance.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.finance.model.FinanceRechargeDetailInfo;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfoQuery;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface FinanceRechargeDetailInfoDao {

    @Select({"<script>"
            , "select f.id,f.type,f.pay_type,f.user_id,f.recharge_amount as recharge_amount ,f.order_id,f.create_time,m.username as userName,f.recharge_user,f.content,m.type as userType,company from finance_recharge_detail f left join master_user m on f.user_id=m.id"
            , "<where>"
            ,"<if test='masterUser.type==1'> and f.user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==3'> and f.user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==2'> and (m.create_user=#{masterUser.username} or f.user_id=#{masterUser.id})</if>"
            , "<if test='financeRechargeInfoQuery.userName != null and !financeRechargeInfoQuery.userName.isEmpty()'>AND m.username= #{financeRechargeInfoQuery.userName}</if>"
            , "<if test='financeRechargeInfoQuery.type != null and !financeRechargeInfoQuery.type.isEmpty()'>AND f.type= #{financeRechargeInfoQuery.type}</if>"
            , "<if test='financeRechargeInfoQuery.startTime != null and !financeRechargeInfoQuery.startTime.isEmpty()'>AND f.create_time &gt;= #{financeRechargeInfoQuery.startTime}</if>"
            , "<if test='financeRechargeInfoQuery.endTime != null and !financeRechargeInfoQuery.endTime.isEmpty()'>AND f.create_time &lt;= #{financeRechargeInfoQuery.endTime}</if>"
            , "</where>"
            ," order by f.create_time desc"
            ,"<if test='financeRechargeInfoQuery.offset!=null and financeRechargeInfoQuery.limit!=null'>"
              ,"LIMIT #{financeRechargeInfoQuery.offset}, #{financeRechargeInfoQuery.limit}"
            ,"</if>"
            , "</script>"})
    @Results({
            @Result(column = "create_time",property = "createTime"),
            @Result(column = "recharge_amount",property = "rechargeAmount")
    })
    List<FinanceRechargeDetailInfo> query(MasterUser masterUser, FinanceRechargeInfoQuery financeRechargeInfoQuery);

    @Select({"<script>"
            , "select count(*) from finance_recharge_detail f left join master_user m on f.user_id=m.id"
            , "<where>"
            ,"<if test='masterUser.type==1'> and f.user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==3'> and f.user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==2'> and (m.create_user=#{masterUser.username} or f.user_id=#{masterUser.id})</if>"
            , "<if test='financeRechargeInfoQuery.userName != null and !financeRechargeInfoQuery.userName.isEmpty()'>AND m.username= #{financeRechargeInfoQuery.userName}</if>"
            , "<if test='financeRechargeInfoQuery.type != null and !financeRechargeInfoQuery.type.isEmpty()'>AND f.type= #{financeRechargeInfoQuery.type}</if>"
            , "<if test='financeRechargeInfoQuery.startTime != null and !financeRechargeInfoQuery.startTime.isEmpty()'>AND f.create_time &gt;= #{financeRechargeInfoQuery.startTime}</if>"
            , "<if test='financeRechargeInfoQuery.endTime != null and !financeRechargeInfoQuery.endTime.isEmpty()'>AND f.create_time &lt;= #{financeRechargeInfoQuery.endTime}</if>"
            , "</where>"
            , "</script>"})
    Long total(MasterUser masterUser,FinanceRechargeInfoQuery financeRechargeInfoQuery);

    @Insert("insert into finance_recharge_detail(type,pay_type,user_id,recharge_amount,order_id,recharge_user,content,create_time) values(#{type},#{payType},#{userId},#{rechargeAmount},#{orderId},#{rechargeUser},#{content},now())")
    Integer add(FinanceRechargeDetailInfo detailInfo);


    @Select({"<script>"
            , "select *  from finance_recharge_detail where order_id=#{orderId} and type=#{type}"
           ,"</script>"})
    List<FinanceRechargeDetailInfo> queryByOrderId(String orderId,String type);


    @Select({"<script>"
            , "select *  from finance_recharge_detail where order_id=#{orderId} and type=#{type} and user_id=#{userId} limit 1"
            ,"</script>"})
    FinanceRechargeDetailInfo queryByOrderIdAndUserId(String orderId,String type,String userId);

    @Select({"<script>"
            , "select *  from finance_recharge_detail where order_id=#{orderId} and type=#{type} and user_id!=#{userId} limit 1"
            ,"</script>"})
    FinanceRechargeDetailInfo queryByOrderIdExcludeUserId(String orderId,String type,String userId);


    @Select({"<script>"
            , "select f.id,f.type,f.bill_type,f.pay_type,f.user_id,sum(f.recharge_amount) as recharge_amount ,f.order_id,f.create_time,m.username as userName,f.recharge_user,f.content,m.type as userType,company from finance_recharge_detail f left join master_user m on f.user_id=m.id"
            , "<where>"
            ," f.pay_type=1 and f.order_id  is not null"
            ,"<if test='masterUser.type==1'> and f.user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==3'> and f.user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==2'> and (m.username=#{masterUser.username} or f.user_id=#{masterUser.id})</if>"
            , "<if test='financeRechargeInfoQuery.userName != null and !financeRechargeInfoQuery.userName.isEmpty()'>AND m.username= #{financeRechargeInfoQuery.userName}</if>"
            , "<if test='financeRechargeInfoQuery.type != null and !financeRechargeInfoQuery.type.isEmpty()'>AND f.type= #{financeRechargeInfoQuery.type}</if>"
            , "<if test='financeRechargeInfoQuery.startTime != null and !financeRechargeInfoQuery.startTime.isEmpty()'>AND f.create_time &gt;= #{financeRechargeInfoQuery.startTime}</if>"
            , "<if test='financeRechargeInfoQuery.endTime != null and !financeRechargeInfoQuery.endTime.isEmpty()'>AND f.create_time &lt;= #{financeRechargeInfoQuery.endTime}</if>"
            , "</where>"
            ," group by order_id,user_id order by f.create_time desc"
            ,"<if test='financeRechargeInfoQuery.offset!=null and financeRechargeInfoQuery.limit!=null'>"
            ,"LIMIT #{financeRechargeInfoQuery.offset}, #{financeRechargeInfoQuery.limit}"
            ,"</if>"
            , "</script>"})
    @Results({
            @Result(column = "create_time",property = "createTime"),
            @Result(column = "recharge_amount",property = "rechargeAmount")
    })
    List<FinanceRechargeDetailInfo> queryRechargeBill(MasterUser masterUser, FinanceRechargeInfoQuery financeRechargeInfoQuery);

    @Select({"<script>"
            ,"select count(*) from ("
            , "select count(*) from finance_recharge_detail f left join master_user m on f.user_id=m.id"
            , "<where>"
            ," f.pay_type=1 and f.order_id is not null"
            ,"<if test='masterUser.type==1'> and f.user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==3'> and f.user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==2'> and (m.username=#{masterUser.username} or f.user_id=#{masterUser.id})</if>"
            , "<if test='financeRechargeInfoQuery.userName != null and !financeRechargeInfoQuery.userName.isEmpty()'>AND m.name= #{financeRechargeInfoQuery.userName}</if>"
            , "<if test='financeRechargeInfoQuery.type != null and !financeRechargeInfoQuery.type.isEmpty()'>AND f.type= #{financeRechargeInfoQuery.type}</if>"
            , "<if test='financeRechargeInfoQuery.startTime != null and !financeRechargeInfoQuery.startTime.isEmpty()'>AND f.create_time &gt;= #{financeRechargeInfoQuery.startTime}</if>"
            , "<if test='financeRechargeInfoQuery.endTime != null and !financeRechargeInfoQuery.endTime.isEmpty()'>AND f.create_time &lt;= #{financeRechargeInfoQuery.endTime}</if>"
            , "</where>"
            ," group by order_id,user_id) aa"
            , "</script>"})
    Long totalRechargeBill(MasterUser masterUser,FinanceRechargeInfoQuery financeRechargeInfoQuery);

    @Update({"<script>"
            ,"update finance_recharge_detail set bill_type=1 where order_id=#{orderId} and pay_type=1"
            ,"</script>"})
    Integer updateBillTypeByOrderId(String orderId);


    @Select({"<script>"
            ,"select distinct user_id from finance_recharge_detail where find_in_set(order_id,#{orderIds}) and pay_type=1"
            ,"</script>"})
     List<FinanceRechargeDetailInfo> queryByOrderIds(String orderIds);

    @Select({"<script>"
            ,"select * from finance_recharge_detail where order_id=#{orderId} and (company_id is not  null and  company_id!='') limit 1"
            ,"</script>"})
    FinanceRechargeDetailInfo queryCompanyIdByOrderId(String orderId);
    @Update({"<script>"
            ,"update  finance_recharge_detail set  company_id=#{companyId} where order_id in"
            ,"<foreach collection='list' item='item' open = '(' close = ')' separator = ','  >"
            ," #{item.orderId}"
            ,"</foreach>"
            ,"</script>"})
    Integer updateOrderCompanyByOrderId(@Param("list")  List<OrderInfo> orderInfos, @Param("companyId") String companyId);

    @Update({"<script>"
            ," update  finance_recharge_detail set  company_id=#{companyId} where order_id=#{orderId}"
            ,"</script>"})
    Integer updateCompanyByOrderId(String companyId,String orderId);

}
