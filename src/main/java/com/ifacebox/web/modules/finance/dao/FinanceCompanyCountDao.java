package com.ifacebox.web.modules.finance.dao;

import com.ifacebox.web.modules.finance.model.FinanceCountInfo;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfoQuery;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FinanceCompanyCountDao {

    @Select({"<script>"
            , "select t.*,m.username,mc.company from ("
            ,"  select company_id,user_id,sum(recharge_amount) as rechargeTotal from finance_recharge_detail"
            ,"  where user_id in (select id from master_user where type in (1)) and company_id is not null"
            , "<if test='startTime != null and !startTime.isEmpty()'> AND create_time &gt;= #{startTime}</if>"
            , "<if test='endTime != null and !endTime.isEmpty()'> AND create_time &lt;= #{endTime}</if>"
            ,"  group by company_id"
            ," )t  left join master_user m  on t.user_id=m.id join master_company mc on t.company_id=mc.id"
            , "</script>"
    })
    @Results({
            @Result(column="company", property="orderCompany")
    })
    List<FinanceCountInfo> queryGroupByOrderCompany(FinanceRechargeInfoQuery financeRechargeInfoQuery);

    @Select({"<script>"
            , "select count(*) from ("
            ,"  select company_id,user_id,sum(recharge_amount) as rechargeTotal from finance_recharge_detail"
            ,"  where user_id in (select id from master_user where type in (1)) and company_id is not null"
            , "<if test='startTime != null and !startTime.isEmpty()'> AND create_time &gt;= #{startTime}</if>"
            , "<if test='endTime != null and !endTime.isEmpty()'> AND create_time &lt;= #{endTime}</if>"
            ,"  group by company_id"
            ," )t  left join master_user m   on t.user_id=m.id join master_company mc on t.company_id=mc.id"
            , "</script>"
    })
    Long  countGroupByOrderCompany(FinanceRechargeInfoQuery financeRechargeInfoQuery);

    @Select({"<script>"
            , "select count(*) from ("
            ,"  select distinct order_id from finance_recharge_detail"
            ,"  where user_id in (select id from master_user where type in (1)) and company_id=#{companyId}"
            , "<if test='financeRechargeInfoQuery.startTime != null and !financeRechargeInfoQuery.startTime.isEmpty()'> AND create_time &gt;= #{financeRechargeInfoQuery.startTime}</if>"
            , "<if test='financeRechargeInfoQuery.endTime != null and !financeRechargeInfoQuery.endTime.isEmpty()'> AND create_time &lt;= #{financeRechargeInfoQuery.endTime}</if>"
            ," ) a"
            , "</script>"
    })
    Long countOrderNumberByCompanyId(FinanceRechargeInfoQuery financeRechargeInfoQuery,@Param("companyId") String companyId);

}
