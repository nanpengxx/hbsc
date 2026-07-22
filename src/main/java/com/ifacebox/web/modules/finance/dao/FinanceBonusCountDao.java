package com.ifacebox.web.modules.finance.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.finance.model.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FinanceBonusCountDao {

    @Select({"<script>"
            ,"select aa.*,obl.bonus,obl.channel_agent_user,obl.status as bonus_status,obl.commission_rate from (select a.*,mu.username,mu.type as userType from ("
            ,"select f.*,ol.order_name from finance_recharge_detail f left join order_info_list ol on f.order_id=ol.order_id"
            ,"<where>"
            ," pay_type=1 and f.order_id is not null and ol.order_status=1 "
            ,"<if test='financeConsumeQueryInfo.startTime!=null and !financeConsumeQueryInfo.startTime.isEmpty()'> and f.create_time &gt;= #{financeConsumeQueryInfo.startTime}</if>"
            ,"<if test='financeConsumeQueryInfo.endTime!=null and !financeConsumeQueryInfo.endTime.isEmpty()'> and f.create_time &lt;= #{financeConsumeQueryInfo.endTime}</if>"
            ,"</where>"
            ," ) a"
            ," left join master_user mu  on a.user_id=mu.id "
            ,"<where>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 and masterUser.type!=5'> and ( mu.id=#{masterUser.id} or find_in_set(mu.id,#{ids})) </if>"
            ,"<if test='financeConsumeQueryInfo.userName!=null and !financeConsumeQueryInfo.userName.isEmpty()'> and mu.username like concat('%',#{financeConsumeQueryInfo.userName},'%') </if>"
            ,"</where>"
            ,") aa left join order_bonus_list obl on aa.order_id=obl.order_id"
            , "<if test='financeConsumeQueryInfo.offset!=null and financeConsumeQueryInfo.limit!=null'> LIMIT #{financeConsumeQueryInfo.offset}, #{financeConsumeQueryInfo.limit}</if>"
            , "</script>"
    })
    public List<FinanceBonusCountInfo> queryAllBonus(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo,String ids);

    @Select({"<script>"
            ,"select count(1)  from ("
            ,"select aa.* from (select a.*,mu.username from ("
            ," select f.*,ol.order_name  from finance_recharge_detail f left join order_info_list ol on f.order_id=ol.order_id "
            ,"<where>"
            ," pay_type=1 and f.order_id is not null and ol.order_status=1 "
            ,"<if test='financeConsumeQueryInfo.startTime!=null and !financeConsumeQueryInfo.startTime.isEmpty()'> and f.create_time &gt;= #{financeConsumeQueryInfo.startTime}</if>"
            ,"<if test='financeConsumeQueryInfo.endTime!=null and !financeConsumeQueryInfo.endTime.isEmpty()'> and f.create_time &lt;= #{financeConsumeQueryInfo.endTime}</if>"
            ,"</where>"
            ," ) a"
            ," left join master_user mu  on a.user_id=mu.id "
            ,"<where>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 and masterUser.type!=5'> and ( mu.id=#{masterUser.id} or find_in_set(mu.id,#{ids})) </if>"
            ,"<if test='financeConsumeQueryInfo.userName!=null and !financeConsumeQueryInfo.userName.isEmpty()'> and mu.username like concat('%',#{financeConsumeQueryInfo.userName},'%')</if>"
            ,"</where>"
            ,") aa left join order_bonus_list obl on aa.order_id=obl.order_id) ac"
            , "</script>"
    })
    Long countAllBonus(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo,String ids);


    @Select({"<script>"
            ,"select distinct aa.* from (select a.*,mu.username,mu.type as userType from ("
            ,"select f.*,ol.order_name from finance_recharge_detail f left join order_info_list ol on f.order_id=ol.order_id where pay_type=1 and f.order_id is not null and ol.order_status=1 ) a"
            ," left join master_user mu  on a.user_id=mu.id"
            ,"<where>"
            ,"<if test='financeConsumeQueryInfo.startTime!=null and !financeConsumeQueryInfo.startTime.isEmpty()'> and a.create_time &gt;= #{financeConsumeQueryInfo.startTime}</if>"
            ,"<if test='financeConsumeQueryInfo.endTime!=null and !financeConsumeQueryInfo.endTime.isEmpty()'> and a.create_time &lt;= #{financeConsumeQueryInfo.endTime}</if>"
            ,"<if test='financeConsumeQueryInfo.userName!=null and !financeConsumeQueryInfo.userName.isEmpty()'> and mu.username like concat('%',#{financeConsumeQueryInfo.userName},'%')</if>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 and masterUser.type!=5'> and ( mu.id=#{masterUser.id} or find_in_set(mu.id,#{ids})) </if>"
            ,"</where>"
            ," ) aa left join order_bonus_list obl on aa.order_id=obl.order_id"
            , "</script>"
    })
    public List<FinanceBonusCountExcelInfo> queryAllBonusExcel(MasterUser masterUser,FinanceConsumeQueryInfo financeConsumeQueryInfo,String ids);


    @Select({"<script>"
            ," select o.*,b.* from ("
            ," select obl.bonus,obl.channel_agent_user,obl.bonus_time,obl.status as bonus_status from order_bonus_list obl where obl.order_id=#{orderId} "
            ," ) o "
            ,"left join (select  f.bank_no,f.bank_name,m.username from finance_info f,master_user m where f.user_id=m.id) b "
            ," on o.channel_agent_user=b.username"
            ,"</script>"})
    public List<FinanceBonusExcelInfo> queryByOrderId(String orderId);


    @Select({"<script>"
            ,"select * from  finance_info where user_id in (select id from master_user where username=#{username}) limit 1"
            ,"</script>"})
    public FinanceInfoManager queryByUserName(String username);
}
