package com.ifacebox.web.modules.transaction.contract.dao;

import com.ifacebox.web.modules.transaction.contract.model.ContractInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface ContractInfoDao {

    @Select({"<script>"
            , "select count(*) from (SELECT * FROM (select a.* from contract_info_list a left join contract_order_list b on a.id = b.contract_id left join order_info_list c on b.order_id = c.order_id"
            , "<where>"
            , "<if test='contractStatus != null '>AND a.contract_status = #{contractStatus}</if>"
            , "<if test='contractNo != null and !contractNo.isEmpty()'> AND a.contract_no = #{contractNo}</if>"
            , "<if test='contractTitle != null and !contractTitle.isEmpty() '>AND a.contract_title like \"%\"#{contractTitle}\"%\"</if>"
            , "<if test='orderName != null and !orderName.isEmpty() '>AND c.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='orderId != null and !orderId.isEmpty()'> AND c.order_id = #{orderId}</if>"
            , "</where>"
            ,")a group by a.id)b"
            , "</script>"})
    Long total(ContractInfo contractInfo);

    @Select({"<script>"
            , "select * from (SELECT a.* FROM contract_info_list a left join contract_order_list b on a.id = b.contract_id left join order_info_list c on b.order_id = c.order_id"
            , "<where>"
            , "<if test='contractStatus != null '>AND a.contract_status = #{contractStatus}</if>"
            , "<if test='contractNo != null and !contractNo.isEmpty()'> AND a.contract_no = #{contractNo}</if>"
            , "<if test='contractTitle != null and !contractTitle.isEmpty() '>AND a.contract_title like \"%\"#{contractTitle}\"%\"</if>"
            , "<if test='orderName != null and !orderName.isEmpty() '>AND c.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='orderId != null and !orderId.isEmpty()'> AND c.order_id = #{orderId}</if>"
            , "</where>"
            , ")a group by a.id ORDER BY a.update_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<ContractInfo> query(ContractInfo contractInfo);

    @Insert({"<script>"
            , "INSERT INTO contract_info_list"
            , "(contract_no,contract_title,contract_status,remarks,create_user,create_time,update_time)"
            , "VALUES ( #{contractNo},#{contractTitle},#{contractStatus},#{remarks},#{createUser},now(),now())"
            , "</script>"})
    Integer save(ContractInfo contractInfo);

    @Update({"<script>"
            , "Update contract_info_list set contract_no = #{contractNo},contract_title = #{contractTitle},contract_status = #{contractStatus},remarks = #{remarks}, update_time = now() where id = #{id}"
            , "</script>"})
    Integer edit(ContractInfo contractInfo);

    @Select({"<script>"
            , "SELECT * FROM contract_info_list where id = #{id}"
            , "</script>"})
    ContractInfo queryById(Integer id);

    @Delete({"<script>"
            , "DELETE FROM contract_info_list WHERE id = #{id}"
            , "</script>"})
    Integer delete(Integer id);

    @Select({"<script>"
            , "SELECT * FROM contract_order_list where order_id = #{orderId}"
            , "</script>"})
    ContractInfo queryBindByOrder(String orderId);

    @Insert({"<script>"
            , "INSERT INTO contract_order_list"
            , "(contract_id,order_id)"
            , "VALUES ( #{contractId},#{orderId})"
            , "</script>"})
    Integer bindSave(ContractInfo contractInfo);

    @Select({"<script>"
            , "select count(*) from order_info_list a left join material_info_list b on a.material_id = b.id left join contract_order_list c on a.order_id = c.order_id left join contract_info_list d on c.contract_id = d.id"
            ,"<where>"
            , "<if test='bindStatus != null and bindStatus == 0'> AND c.contract_id is null </if>"
            , "<if test='bindStatus != null and bindStatus == 1'> AND c.contract_id is not null </if>"
            , "<if test='orderId != null and !orderId.isEmpty()'> AND a.order_id = #{orderId}</if>"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='examineStatus != null '> AND a.examine_status =#{examineStatus}</if>"
            , "<if test='payStatus != null '> AND a.pay_status = #{payStatus}</if>"
            ,"</where>"
            , "</script>"})
    Long orderTotal(ContractInfo contractInfo);

    @Select({"<script>"
            , "select a.*,b.material_url,b.material_type,c.contract_id,d.* from order_info_list a left join material_info_list b on a.material_id = b.id left join contract_order_list c on a.order_id = c.order_id left join contract_info_list d on c.contract_id = d.id "
            ,"<where>"
            , "<if test='bindStatus != null and bindStatus == 0'> AND c.contract_id is null </if>"
            , "<if test='bindStatus != null and bindStatus == 1'> AND c.contract_id is not null </if>"
            , "<if test='orderId != null and !orderId.isEmpty()'> AND a.order_id = #{orderId}</if>"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='examineStatus != null '> AND a.examine_status =#{examineStatus}</if>"
            , "<if test='payStatus != null '> AND a.pay_status = #{payStatus}</if>"
            ,"</where>"
            , "ORDER BY a.end_time DESC  LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<ContractInfo> orderList(ContractInfo contractInfo);

    @Select({"<script>"
            , "select count(*) from order_info_list a join contract_order_list c on a.order_id = c.order_id where c.contract_id = #{id}"
            , "</script>"})
    Long orderTotalById(String id);

    @Select({"<script>"
            , "select a.*,b.material_url,b.material_type,c.contract_id from order_info_list a left join material_info_list b on a.material_id = b.id join contract_order_list c on a.order_id = c.order_id  "
            ,"<where>"
            , " AND c.contract_id = #{contractId} "
            ,"</where>"
            , "ORDER BY a.end_time DESC  LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<ContractInfo> orderListById(ContractInfo contractInfo);

    @Update({"<script>"
            , "Update contract_info_list set order_number = #{orderNumber} where id = #{id}"
            , "</script>"})
    Integer updateOrderNumber(Long orderNumber,String id);


    @Delete({"<script>"
            , "DELETE FROM contract_order_list WHERE contract_id = #{contractId} and order_id = #{orderId}"
            , "</script>"})
    Integer deleteBind(ContractInfo contractInfo);
}
