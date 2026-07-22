package com.ifacebox.web.modules.finance.dao;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FinanceBillOrderDao {

    @Insert({"<script>"
            ,"insert into finance_bill_order(bill_id,order_id) values(#{billId},#{orderId})"
            ,"</script>"})
    Integer insertBillOrder(String billId,String orderId);

    @Select({"<script>"
            ,"select count(*) from finance_bill_order where find_in_set(order_id,#{orderIds})"
            ,"</script>"})
    int queryByOrderId(String orderIds);

}
