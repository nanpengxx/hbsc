package com.ifacebox.web.modules.finance.dao;

import com.ifacebox.web.modules.finance.model.FinanceTimeSettingInfo;
import com.ifacebox.web.modules.finance.model.FinanceTimeSettingOrderInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * @Author : zyq
 * @Date: 2024-11-25
 */
@Mapper
public interface FinanceTimeSettingDao {

    @Update({
            "<script>",
            "<foreach collection='infos' item='info' separator=';'>",
            "update finance_recharge_detail SET create_time = #{info.createTime} WHERE id = #{info.id}",
            "</foreach>",
            "</script>"
    })
    Integer updateInfos(@Param("infos") List<FinanceTimeSettingInfo> infos);

    @Select({"<script>"
            , "select o.order_id,o.order_name,o.start_time,o.end_time,o.pay_money,o.pay_status,o.order_status,o.create_user,"
            , " f.id,f.create_time, m.material_url,m.material_type,f.content, "
            , " f.type,f.pay_type,f.recharge_amount,u.username,u.type as user_type "
            , " from order_info_list o join finance_recharge_detail f ON o.order_id = f.order_id "
            , " join material_info_list m on o.material_id =m.id "
            , " join master_user u on u.id=f.user_id "
            , "<where>"
            , "<if test='orderName!=null and !orderName.isEmpty()'>AND o.order_name like concat('%',#{orderName},'%') </if>"
            , "<if test='orderStatus!= null'> and o.order_status=#{orderStatus}</if>"
            , "<if test='createUser!= null and !createUser.isEmpty()'> and o.create_user like concat('%',#{createUser},'%')</if>"
            , "</where>"
            , "<if test='offset!=null and limit!=null'>"
            , " order by o.end_time desc LIMIT #{offset}, #{limit}"
            , "</if>"
            , "</script>"})
    List<FinanceTimeSettingOrderInfo> queryOrderInfo(FinanceTimeSettingOrderInfo orderInfo);


    @Select({"<script>"
            , "select count(*) from order_info_list o join finance_recharge_detail f ON o.order_id = f.order_id "
            , " join material_info_list m on o.material_id =m.id "
            , " join master_user u on u.id=f.user_id "
            , "<where>"
            , "<if test='orderName!=null and !orderName.isEmpty()'>AND o.order_name like concat('%',#{orderName},'%') </if>"
            , "<if test='orderStatus!= null'> and o.order_status=#{orderStatus}</if>"
            , "<if test='createUser!= null and !createUser.isEmpty()'> and o.create_user like concat('%',#{createUser},'%')</if>"
            , "</where>"
            , "</script>"})
    Long totalOrderInfo(FinanceTimeSettingOrderInfo orderInfo);
}
