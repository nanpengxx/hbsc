package com.ifacebox.web.modules.finance.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.finance.model.FinanceWithdrawalApplication;
import com.ifacebox.web.modules.finance.model.FinanceWithdrawalApplicationQuery;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface FinanceWithdrawalApplicationMapper {

    @Insert({"<script>"
            ," insert into finance_withdrawal_application(user_id,bonus_amount,bank_no,bank_name,finance_company,apply_time,status,sell_username)"
            ," values(#{userId},#{bonusAmount},#{bankNo},#{bankName},#{financeCompany},now(),${status},#{sellUsername})"
            ,"</script>"})
    Integer insert(FinanceWithdrawalApplication financeWithdrawalApplication);

    @Select({"<script>"
            ,"select f.*,mu.username,mu.type,mu.company from finance_withdrawal_application  f left join master_user mu on f.user_id=mu.id"
            , "<where>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 and masterUser.type!=5 and masterUser.type!=10 and masterUser.type!=11 and masterUser.type!=12  '> and  find_in_set(mu.id,#{masterUser.id}) </if>"
            ,"<if test='masterUser.type==10 or masterUser.type==11 or  masterUser.type==12  '> and  find_in_set(f.sell_username,#{masterUser.username}) </if>"
            , "<if test='financeWithdrawalApplicationQuery.username != null and !financeWithdrawalApplicationQuery.username.isEmpty()'>AND mu.username like concat(#{financeWithdrawalApplicationQuery.username},'%')</if>"
            , "<if test='financeWithdrawalApplicationQuery.status != null and !financeWithdrawalApplicationQuery.status.isEmpty()'>AND f.status=#{financeWithdrawalApplicationQuery.status}</if>"
            , "<if test='financeWithdrawalApplicationQuery.payStatus != null and !financeWithdrawalApplicationQuery.payStatus.isEmpty()'>AND f.pay_status=#{financeWithdrawalApplicationQuery.payStatus}</if>"
            , "<if test='financeWithdrawalApplicationQuery.sellStatus != null and !financeWithdrawalApplicationQuery.sellStatus.isEmpty()'>AND f.sell_status=#{financeWithdrawalApplicationQuery.sellStatus}</if>"
            , "</where>"
            ," order by apply_time desc LIMIT #{financeWithdrawalApplicationQuery.offset}, #{financeWithdrawalApplicationQuery.limit}"
            , "</script>"})
    List<FinanceWithdrawalApplication> query(MasterUser masterUser, FinanceWithdrawalApplicationQuery financeWithdrawalApplicationQuery);

    @Select({"<script>"
            ,"select count(1) from finance_withdrawal_application  f left join master_user mu on f.user_id=mu.id"
            , "<where>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 and masterUser.type!=5 and masterUser.type!=10 and masterUser.type!=11 and masterUser.type!=12  '> and  find_in_set(mu.id,#{masterUser.id}) </if>"
            ,"<if test='masterUser.type==10 or masterUser.type==11 or  masterUser.type==12  '> and  find_in_set(f.sell_username,#{masterUser.username}) </if>"
            , "<if test='financeWithdrawalApplicationQuery.username != null and !financeWithdrawalApplicationQuery.username.isEmpty()'>AND mu.username like concat(#{financeWithdrawalApplicationQuery.username},'%')</if>"
            , "<if test='financeWithdrawalApplicationQuery.status != null and !financeWithdrawalApplicationQuery.status.isEmpty()'>AND f.status=#{financeWithdrawalApplicationQuery.status}</if>"
            , "<if test='financeWithdrawalApplicationQuery.payStatus != null and !financeWithdrawalApplicationQuery.payStatus.isEmpty()'>AND f.pay_status=#{financeWithdrawalApplicationQuery.payStatus}</if>"
            , "<if test='financeWithdrawalApplicationQuery.sellStatus != null and !financeWithdrawalApplicationQuery.sellStatus.isEmpty()'>AND f.sell_status=#{financeWithdrawalApplicationQuery.sellStatus}</if>"
            , "</where>"
            , "</script>"})
    Long total(MasterUser masterUser,FinanceWithdrawalApplicationQuery financeWithdrawalApplicationQuery);

    @Update({"<script>"
            ,"update finance_withdrawal_application set sell_status=#{sellStatus},sell_remarks=#{sellRemarks},bill_status=#{billStatus} where id=#{id}"
            ,"</script>"})
    Integer saveSellVerify(FinanceWithdrawalApplication financeWithdrawalApplication);

    @Update({"<script>"
            ,"update finance_withdrawal_application set pay_status=#{payStatus},pay_remarks=#{payRemarks} where id=#{id}"
            ,"</script>"})
    Integer savePayVerify(FinanceWithdrawalApplication financeWithdrawalApplication);

    @Select({"<script>"
            ,"select * from finance_withdrawal_application where id=#{id} limit 1"
            ,"</script>"})
    FinanceWithdrawalApplication queryById(String id);

    @Update({"<script>"
            ,"update finance_withdrawal_application set status=0 where id=#{id}"
            ,"</script>"})
    Integer cancelWithdrawalBonusAmount(String bonusAmount);

}
