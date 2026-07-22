package com.ifacebox.web.modules.finance.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.finance.model.FinanceAppBillExcel;
import com.ifacebox.web.modules.finance.model.FinanceApplyBill;
import com.ifacebox.web.modules.finance.model.FinanceApplyBillQuery;
import com.ifacebox.web.modules.finance.model.FinanceRechargeDetailInfoExcel;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FinanceApplyBillDao {

    @Select({"<script>"
            ,"select b.*,m.username from finance_apply_bill b left join master_user m on b.user_id=m.id"
            ,"<where>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4'> and ( b.user_id=#{masterUser.id} or find_in_set(b.user_id,#{ids})) </if>"
            , "<if test='financeApplyBillQuery.userName != null and !financeApplyBillQuery.userName.isEmpty()'>AND m.username= #{financeApplyBillQuery.userName}</if>"
            , "<if test='financeApplyBillQuery.startTime != null and !financeApplyBillQuery.startTime.isEmpty()'>AND b.create_time &gt;= #{financeApplyBillQuery.startTime}</if>"
            , "<if test='financeApplyBillQuery.endTime != null and !financeApplyBillQuery.endTime.isEmpty()'>AND b.create_time &lt;= #{financeApplyBillQuery.endTime}</if>"
            ,"</where>"
            ,"</script>"})
    public List<FinanceApplyBill> queryAll(MasterUser masterUser,FinanceApplyBillQuery financeApplyBillQuery,String ids);

    @Select({"<script>"
            ,"select count(*) from finance_apply_bill b left join master_user m on b.user_id=m.id"
            ,"<where>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4'> and ( b.user_id=#{masterUser.id} or find_in_set(b.user_id,#{ids})) </if>"
            , "<if test='financeApplyBillQuery.userName != null and !financeApplyBillQuery.userName.isEmpty()'>AND m.username= #{financeApplyBillQuery.userName}</if>"
            , "<if test='financeApplyBillQuery.startTime != null and !financeApplyBillQuery.startTime.isEmpty()'>AND b.create_time &gt;= #{financeApplyBillQuery.startTime}</if>"
            , "<if test='financeApplyBillQuery.endTime != null and !financeApplyBillQuery.endTime.isEmpty()'>AND b.create_time &lt;= #{financeApplyBillQuery.endTime}</if>"
            ,"</where>"
            ,"</script>"})
    public Long countAll(MasterUser masterUser,FinanceApplyBillQuery financeApplyBillQuery,String ids);

    @Insert({"<script>"
            ,"insert into finance_apply_bill(user_id,bill_amount,bill_bank_no,bill_bank_name,bill_type,bill_no,bill_rate,company,company_addr,contact,telephone,company_telephone,postal_code,postal_addr,create_time)"
            ,"values(#{userId},#{billAmount},#{billBankNo},#{billBankName},#{billType},#{billNo},#{billRate},#{company},#{companyAddr},#{contact},#{telephone},#{companyTelephone},#{postalCode},#{postalAddr},now())"
            ,"</script>"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    Integer save(FinanceApplyBill financeApplyBill);



    @Select({"<script>"
            ,"select b.*,m.username from finance_apply_bill b left join master_user m on b.user_id=m.id"
            ,"<where>"
            ,"<if test='masterUser.type==1'> and b.user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==3'> and b.user_id=#{masterUser.id}</if>"
            , "<if test='financeApplyBillQuery.userName != null and !financeApplyBillQuery.userName.isEmpty()'>AND m.username= #{financeApplyBillQuery.userName}</if>"
            , "<if test='financeApplyBillQuery.startTime != null and !financeApplyBillQuery.startTime.isEmpty()'>AND b.create_time &gt;= #{financeApplyBillQuery.startTime}</if>"
            , "<if test='financeApplyBillQuery.endTime != null and !financeApplyBillQuery.endTime.isEmpty()'>AND b.create_time &lt;= #{financeApplyBillQuery.endTime}</if>"
            ,"</where>"
            ,"</script>"})
    public List<FinanceAppBillExcel> queryAllExcel(MasterUser masterUser, FinanceApplyBillQuery financeApplyBillQuery);


    @Select({"<script>"
            ,"select bo.bill_id,rd.* from finance_bill_order bo left join finance_recharge_detail rd on bo.order_id=rd.order_id where rd.pay_type=1  and bo.bill_id=#{billId} "
            ,"</script>"})
    public List<FinanceRechargeDetailInfoExcel> queryFinanceDetailExcel(String billId);

    @Select({"<script>"
            ,"select bo.bill_id,rd.* from finance_bill_order bo left join finance_recharge_detail rd on bo.order_id=rd.order_id where rd.pay_type=1  and bo.bill_id=16"
            , "<if test='offset!=null and limit!=null'>  LIMIT #{offset}, #{limit}</if>"
            ,"</script>"})
    public List<FinanceRechargeDetailInfoExcel> queryFinanceDetail(FinanceApplyBillQuery financeApplyBillQuery);

    @Select({"<script>"
            ,"select count(*) from finance_bill_order bo left join finance_recharge_detail rd on bo.order_id=rd.order_id where rd.pay_type=1  and bo.bill_id=#{billId} "
            ,"</script>"})
    public Long countFinanceDetail(FinanceApplyBillQuery financeApplyBillQuery);
}
