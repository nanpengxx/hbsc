package com.ifacebox.web.modules.finance.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.finance.model.FinanceInfoManager;
import com.ifacebox.web.modules.finance.model.FinanceInfoQuery;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface FinanceInfoDao {

    @Select({"<script>"
            , "select f.*,m.name as userName,m.id as userId,m.type as userType from finance_info f left join master_user m on f.user_id=m.id"
            , "<where>"
            , "<if test='masterUser.type==1'> and m.id=#{masterUser.id}</if>"
            , "<if test='masterUser.type==2'> and m.create_user=#{masterUser.username} or m.id=#{masterUser.id}</if>"
            , "<if test='financeInfoQuery.bankNo != null and !financeInfoQuery.bankNo.isEmpty()'>AND bank_no= #{financeInfoQuery.bankNo}</if>"
            , "<if test='financeInfoQuery.bankName != null and !financeInfoQuery.bankName.isEmpty()'>AND bank_name= #{financeInfoQuery.bankName}</if>"
            , "<if test='financeInfoQuery.contact != null and !financeInfoQuery.contact.isEmpty()'>AND contact= #{financeInfoQuery.contact}</if>"
            , "<if test='financeInfoQuery.userName != null and !financeInfoQuery.userName.isEmpty()'>AND m.name like concat('%',#{financeInfoQuery.userName},'%')</if>"
            , "<if test='financeInfoQuery.company != null and !financeInfoQuery.company.isEmpty()'>AND f.finance_company like concat('%',#{financeInfoQuery.company},'%')</if>"
            , "<if test='financeInfoQuery.billNo != null and !financeInfoQuery.billNo.isEmpty()'>AND bill_no= #{financeInfoQuery.billNo}</if>"
            , "</where>"
            , " LIMIT #{financeInfoQuery.offset}, #{financeInfoQuery.limit}"
            , "</script>"})
    List<FinanceInfoManager> query(MasterUser masterUser, FinanceInfoQuery financeInfoQuery);

    @Select({"<script>"
            , "select count(*) from finance_info f left join master_user m on f.user_id=m.id"
            , "<where>"
            , "<if test='masterUser.type==1'> and m.id=#{masterUser.id}</if>"
            , "<if test='masterUser.type==2'> and m.create_user=#{masterUser.username} or m.id=#{masterUser.id}</if>"
            , "<if test='financeInfoQuery.bankNo != null and !financeInfoQuery.bankNo.isEmpty()'>AND bank_no= #{financeInfoQuery.bankNo}</if>"
            , "<if test='financeInfoQuery.bankName != null and !financeInfoQuery.bankName.isEmpty()'>AND bank_name= #{financeInfoQuery.bankName}</if>"
            , "<if test='financeInfoQuery.contact != null and !financeInfoQuery.contact.isEmpty()'>AND contact= #{financeInfoQuery.contact}</if>"
            , "<if test='financeInfoQuery.userName != null and !financeInfoQuery.userName.isEmpty()'>AND m.name like concat('%',#{financeInfoQuery.userName},'%')</if>"
            , "<if test='financeInfoQuery.company != null and !financeInfoQuery.company.isEmpty()'>AND f.finance_company like concat('%',#{financeInfoQuery.company},'%')</if>"
            , "<if test='financeInfoQuery.billNo != null and !financeInfoQuery.billNo.isEmpty()'>AND bill_no= #{financeInfoQuery.billNo}</if>"
            , "</where>"
            , "</script>"})
    Long total(MasterUser masterUser, FinanceInfoQuery financeInfoQuery);


    @Select({"<script>"
            , "select f.*,m.name as userName,m.id as userId from industry_apply_list f left join master_user m on f.user_id=m.id"
            , "<where>"
            , "<if test='financeInfoQuery.createUser != null and !financeInfoQuery.createUser.isEmpty()'>AND m.create_user= #{financeInfoQuery.createUser}</if>"
            , "<if test='financeInfoQuery.salespersonStatus != null'>AND f.salesperson_status= #{financeInfoQuery.salespersonStatus}</if>"
            , "<if test='financeInfoQuery.examineStatus != null'>AND f.examine_status= #{financeInfoQuery.examineStatus}</if>"
            , "<if test='financeInfoQuery.userId != null'>AND f.user_id= #{financeInfoQuery.userId}</if>"
            , "<if test='financeInfoQuery.bankNo != null and !financeInfoQuery.bankNo.isEmpty()'>AND f.bank_no= #{financeInfoQuery.bankNo}</if>"
            , "<if test='financeInfoQuery.bankName != null and !financeInfoQuery.bankName.isEmpty()'>AND f.bank_name= #{financeInfoQuery.bankName}</if>"
            , "<if test='financeInfoQuery.userName != null and !financeInfoQuery.userName.isEmpty()'>AND m.name= #{financeInfoQuery.userName}</if>"
            , "<if test='financeInfoQuery.company != null and !financeInfoQuery.company.isEmpty()'>AND f.finance_company= #{financeInfoQuery.company}</if>"
            , "</where>"
            , " LIMIT #{financeInfoQuery.offset}, #{financeInfoQuery.limit}"
            , "</script>"})
    List<FinanceInfoManager> applyQuery(MasterUser masterUser, FinanceInfoQuery financeInfoQuery);


    @Select({"<script>"
            , "select * from industry_apply_list where id =  #{id}"
            , "</script>"})
    FinanceInfoManager getApplyById(Integer id);

    @Select({"<script>"
            , "select count(*) from industry_apply_list f left join master_user m on f.user_id=m.id"
            , "<where>"
            , "<if test='financeInfoQuery.createUser != null and !financeInfoQuery.createUser.isEmpty()'>AND m.create_user= #{financeInfoQuery.createUser}</if>"
            , "<if test='financeInfoQuery.salespersonStatus != null'>AND f.salesperson_status= #{financeInfoQuery.salespersonStatus}</if>"
            , "<if test='financeInfoQuery.examineStatus != null'>AND f.examine_status= #{financeInfoQuery.examineStatus}</if>"
            , "<if test='financeInfoQuery.userId != null'>AND f.user_id= #{financeInfoQuery.userId}</if>"
            , "<if test='financeInfoQuery.bankNo != null and !financeInfoQuery.bankNo.isEmpty()'>AND f.bank_no= #{financeInfoQuery.bankNo}</if>"
            , "<if test='financeInfoQuery.bankName != null and !financeInfoQuery.bankName.isEmpty()'>AND f.bank_name= #{financeInfoQuery.bankName}</if>"
            , "<if test='financeInfoQuery.userName != null and !financeInfoQuery.userName.isEmpty()'>AND m.name= #{financeInfoQuery.userName}</if>"
            , "<if test='financeInfoQuery.company != null and !financeInfoQuery.company.isEmpty()'>AND f.finance_company= #{financeInfoQuery.company}</if>"
            , "</where>"
            , "</script>"})
    Long applyTotal(MasterUser masterUser, FinanceInfoQuery financeInfoQuery);

    @Update("update industry_apply_list set examine_status=#{examineStatus},examine_msg=#{examineMsg},examine_user=#{examineUser},examine_time=now() where id=#{id}")
    Integer updateExamine(FinanceInfoManager financeInfoManager);

    @Update("update industry_apply_list set salesperson_status=#{examineInfo.examineStatus},salesperson_msg=#{examineInfo.examineMsg},salesperson_user=#{examineInfoUser} where id=#{examineInfo.id}")
    Integer salespersonExamine(String examineInfoUser,FinanceInfoManager examineInfo);

    @Update("update finance_info set bank_no=#{bankNo},bank_name=#{bankName},finance_company=#{financeCompany} where id=#{id}")
    Integer editFinance(FinanceInfoManager financeInfoManager);

    @Update({"<script>"
            ,"update finance_info set bill_bank_no=#{billBankNo},bill_bank_name=#{billBankName},"
            ," bill_type=#{billType},bill_no=#{billNo},bill_rate=#{billRate} "
            ,",company=#{company},company_addr=#{companyAddr},company_telephone=#{companyTelephone}"
            ," where id=#{id}"
            ,"</script>"
    })
    Integer editBill(FinanceInfoManager financeInfoManager);

    @Update("update finance_info set contact=#{contact},telephone=#{telephone},postal_code=#{postalCode},postal_addr=#{postalAddr} where id=#{id}")
    Integer editPostal(FinanceInfoManager financeInfoManager);

    @Delete("delete from finance_info where id=#{id}")
    Integer delete(String userId);

    @Insert("insert into finance_info(user_id,bank_no,bank_name,finance_company,type) values(#{userId},#{bankNo},#{bankName},#{financeCompany},#{type})")
    Integer addFinance(FinanceInfoManager financeInfoManager);

    @Insert({"<script>"
            ,"insert into finance_info(user_id,bill_bank_no,bill_bank_name,bill_type,bill_no,bill_rate,company,company_addr,company_telephone)"
            ," values(#{userId},#{billBankNo},#{billBankName},#{billType},#{billNo},#{billRate},#{company},#{companyAddr},#{companyTelephone})"
            ,"</script>"
    })
    Integer addBill(FinanceInfoManager financeInfoManager);

    @Insert("insert into finance_info(user_id,contact,telephone,postal_code,postal_addr,type) values(#{userId},#{contact},#{telephone},#{postalCode},#{postalAddr},#{type})")
    Integer addPostal(FinanceInfoManager financeInfoManager);

    @Select("select count(1) from finance_info where user_id=#{userId} ")
    Integer countByUserId(String userId);
    @Select("select count(1) from finance_info where id=#{id} ")
    Integer countById(String id);


    @Select("select * from finance_info where type='sc' limit 1")
    FinanceInfoManager queryByType();

    @Select("select * from finance_info where user_id=#{userId} limit 1")
    FinanceInfoManager queryByUserId(String userId);


}