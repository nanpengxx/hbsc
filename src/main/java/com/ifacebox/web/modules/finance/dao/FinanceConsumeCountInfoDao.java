package com.ifacebox.web.modules.finance.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.finance.model.FinanceConsumeCountInfo;
import com.ifacebox.web.modules.finance.model.FinanceConsumeQueryInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FinanceConsumeCountInfoDao {
    @Select({"<script>"
            , "select a.id,a.type,a.pay_type,a.user_id,sum(a.recharge_amount) as recharge_amount,a.order_id,a.create_time,a.bill_type,a.order_name,mu.username,mu.type AS user_type from ("
            , "select f.*,ol.order_name from finance_recharge_detail f left join order_info_list ol on f.order_id=ol.order_id "
            , "<where>"
            , " and  pay_type = 1 and f.order_id is not null "
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 and masterUser.type!=5'> and ( f.user_id=#{masterUser.id} or find_in_set(f.user_id,#{ids})) </if>"
            , "<if test='financeConsumeQueryInfo.startTime!=null and !financeConsumeQueryInfo.startTime.isEmpty()'> and f.create_time &gt;= #{financeConsumeQueryInfo.startTime}</if>"
            , "<if test='financeConsumeQueryInfo.endTime!=null and !financeConsumeQueryInfo.endTime.isEmpty()'> and f.create_time &lt;= #{financeConsumeQueryInfo.endTime}</if>"
            , "</where>"
            , ") a"
            , " left join master_user mu  on a.user_id=mu.id "
            ," group by a.order_id,a.user_id  "
            , "<if test='financeConsumeQueryInfo.userName!=null and !financeConsumeQueryInfo.userName.isEmpty()'> having mu.username=#{financeConsumeQueryInfo.userName}</if>"
            , "<if test='financeConsumeQueryInfo.offset!=null and financeConsumeQueryInfo.limit!=null'> LIMIT #{financeConsumeQueryInfo.offset}, #{financeConsumeQueryInfo.limit}</if>"
            , "</script>"
    })
    public List<FinanceConsumeCountInfo> queryAllConsume(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo,String ids);


    @Select({"<script>"
            ,"select count(1) from ("
            , "select mu.username from ("
            , "select f.*,ol.order_name  from finance_recharge_detail f left join order_info_list ol on f.order_id=ol.order_id "
            , "<where>"
            , " and  pay_type = 1 and f.order_id is not null "
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 and masterUser.type!=5'> and ( f.user_id=#{masterUser.id} or find_in_set(f.user_id,#{ids})) </if>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 and masterUser.type!=5'> and ( f.user_id=#{masterUser.id} or find_in_set(f.user_id,#{ids})) </if>"
            , "<if test='financeConsumeQueryInfo.startTime!=null and !financeConsumeQueryInfo.startTime.isEmpty()'> and f.create_time &gt;= #{financeConsumeQueryInfo.startTime}</if>"
            , "<if test='financeConsumeQueryInfo.endTime!=null and !financeConsumeQueryInfo.endTime.isEmpty()'> and f.create_time &lt;= #{financeConsumeQueryInfo.endTime}</if>"
            , "</where>"
            , ") a"
            , " left join master_user mu  on a.user_id=mu.id "
            ," group by a.order_id,a.user_id"
            , "<if test='financeConsumeQueryInfo.userName!=null and !financeConsumeQueryInfo.userName.isEmpty()'> having username=#{financeConsumeQueryInfo.userName}</if>"
            ," ) aa"
            , "</script>"
    })
    Long countAllConsume(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo,String ids);


    @Select({"<script>"
            , "select a.*,mu.username,mu.type as user_type from ("
            , "select user_id,sum(recharge_amount) as recharge_amount,min(f.create_time),max(f.create_time),count(distinct f.order_id) as order_number  from finance_recharge_detail f left join order_info_list ol on f.order_id=ol.order_id "
            , "<where>"
            , " and  pay_type=1 and f.order_id is not null "
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 and masterUser.type!=5'> and ( f.user_id=#{masterUser.id} or find_in_set(f.user_id,#{ids})) </if>"
            , "<if test='financeConsumeQueryInfo.startTime!=null and !financeConsumeQueryInfo.startTime.isEmpty()'> and f.create_time &gt;= #{financeConsumeQueryInfo.startTime}</if>"
            , "<if test='financeConsumeQueryInfo.endTime!=null and !financeConsumeQueryInfo.endTime.isEmpty()'> and f.create_time &lt;= #{financeConsumeQueryInfo.endTime}</if>"
            , "</where>"
            , " group by f.user_id) a"
            , " left join master_user mu  on a.user_id=mu.id "
            , "<if test='financeConsumeQueryInfo.userName!=null and !financeConsumeQueryInfo.userName.isEmpty()'> where mu.username=#{financeConsumeQueryInfo.userName}</if>"
            , "<if test='financeConsumeQueryInfo.offset!=null and financeConsumeQueryInfo.limit!=null'> LIMIT #{financeConsumeQueryInfo.offset}, #{financeConsumeQueryInfo.limit}</if>"
            , "</script>"
    })
    public List<FinanceConsumeCountInfo> queryAllConsumeCount(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo,String ids);


    @Select({"<script>"
            , "select count(1)  from ("
            , "select user_id,sum(recharge_amount) as recharge_amount,min(f.create_time),max(f.create_time)  from finance_recharge_detail f left join order_info_list ol on f.order_id=ol.order_id "
            , "<where>"
            , " and  pay_type=1 and f.order_id is not null "
            , "<if test='masterUser.attrId!=1 and masterUser.type!=4 and masterUser.type!=5'> and ( f.user_id=#{masterUser.id} or find_in_set(f.user_id,#{ids})) </if>"
            , "<if test='financeConsumeQueryInfo.startTime!=null and !financeConsumeQueryInfo.startTime.isEmpty()'> and f.create_time &gt;= #{financeConsumeQueryInfo.startTime}</if>"
            , "<if test='financeConsumeQueryInfo.endTime!=null and !financeConsumeQueryInfo.endTime.isEmpty()'> and f.create_time &lt;= #{financeConsumeQueryInfo.endTime}</if>"
            , "</where>"
            , " group by f.user_id) a"
            , " left join master_user mu  on a.user_id=mu.id "
            , "<where>"
            , "<if test='financeConsumeQueryInfo.userName!=null and !financeConsumeQueryInfo.userName.isEmpty()'> and username=#{financeConsumeQueryInfo.userName}</if>"
            , "</where>"
            , "</script>"
    })
    Long countAllConsumeCount(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo,String ids);

}
