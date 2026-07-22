package com.ifacebox.web.yitou.finance.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.common.model.Pagination;
import com.ifacebox.web.modules.finance.model.FinanceInfoManager;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface FinanceDao {
    @Insert({"<script>"
            , "INSERT INTO industry_apply_list"
            , "(user_id,apply_money,finance_company,bank_name,bank_no,examine_status,remarks)"
            , "VALUES (#{userId},#{applyMoney},#{financeCompany},#{bankName},#{bankNo},0,#{remarks})"
            , "</script>"})
    Integer saveApply(FinanceInfoManager applyInfo);

    @Insert({"<script>"
            , "INSERT INTO industry_apply_list"
            , "(user_id,apply_money,finance_company,bank_name,bank_no,salesperson_status,examine_status,remarks)"
            , "VALUES (#{userId},#{applyMoney},#{financeCompany},#{bankName},#{bankNo},1,0,#{remarks})"
            , "</script>"})
    Integer saveYiTouApply(FinanceInfoManager applyInfo);

    @Update({"<script>"
            , "update industry_apply_list set finance_company = #{financeCompany},bank_name = #{bankName},bank_no = #{bankNo},apply_money=#{applyMoney},remarks = #{remarks},examine_status=0 where id = #{id}"
            , "</script>"})
    Integer updateApply(FinanceInfoManager applyInfo);

    @Select({"<script>"
            ,"select * from (select bonus as totalIncome,bonus_time as create_time,1 as type,b.create_user from order_bonus_list a join order_info_list b on a.order_id = b.order_id where root_user = #{user.username} and status = 1 UNION select recharge_amount as totalIncome,create_time,2 as type,'到余额' as create_user from finance_recharge_detail where user_id =#{user.id}  and type = 4)a order by create_time desc "
            ,"LIMIT #{pagination.offset}, #{pagination.limit}"
            ,"</script>"})
    List<FinanceRechargeInfo>  incomeList(MasterUser user,Pagination pagination);

    @Insert({"<script>"
            , "INSERT INTO finance_recharge_detail"
            , "(type,user_id,recharge_amount,create_time)"
            , "VALUES (4,#{userId},#{money},now())"
            , "</script>"})
    Integer insertLog(Integer userId,String money);

    @Update({"<script>"
            , "update finance_recharge_info set total_balance = total_balance+#{money},total_income = total_income-#{money} where user_id = #{userId}"
            , "</script>"})
    Integer updateBalance(Integer userId,String money);

    @Select({"<script>"
            ,"select * from industry_apply_list where id = #{id}"
            ,"</script>"})
    FinanceInfoManager queryApplyById(Integer id);

    @Delete({"<script>"
             , "delete from industry_apply_list where id = #{id}"
             , "</script>"})
    Integer deleteApply(Integer id);
}
