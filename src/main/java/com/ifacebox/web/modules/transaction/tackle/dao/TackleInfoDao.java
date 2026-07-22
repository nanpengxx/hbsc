package com.ifacebox.web.modules.transaction.tackle.dao;

import com.ifacebox.web.modules.transaction.tackle.model.TackleInfo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface TackleInfoDao {
    @Insert({"<script>"
            , "INSERT INTO order_tackle_list"
            , "(order_id,tackle_type,old_material_id,new_material_id,tackle_remarks,tackle_time)"
            , "VALUES (#{orderId},#{tackleType},#{oldMaterialId},#{newMaterialId},#{tackleRemarks},now())"
            , "</script>"})
    Integer changeMaterialLog(TackleInfo tackleInfo);

    @Insert({"<script>"
            , "INSERT INTO order_tackle_list"
            , "(order_id,tackle_type,refund_money,tackle_remarks,tackle_time)"
            , "VALUES (#{orderId},#{tackleType},#{refundMoney},#{tackleRemarks},now())"
            , "</script>"})
    Integer refundMoneyLog(TackleInfo tackleInfo);

    @Select({"<script>"
            , "select count(*) from order_info_list a join order_tackle_list b on a.order_id = b.order_id"
            , "<if test='createUser != null and !createUser.isEmpty()'> AND a.create_user = #{createUser} </if>"
            , "<if test='orderId != null and !orderId.isEmpty()'> AND a.order_id = #{orderId} </if>"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='tackleType != null'> AND b.tackle_type = #{tackleType}</if>"
            , "</script>"})
    Long queryTotal(TackleInfo tackleInfo);

    @Select({"<script>"
            , "select a.*,b.* from order_info_list a join order_tackle_list b on a.order_id = b.order_id"
            , "<if test='createUser != null and !createUser.isEmpty()'> AND a.create_user = #{createUser} </if>"
            , "<if test='orderId != null and !orderId.isEmpty()'> AND a.order_id = #{orderId} </if>"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='tackleType != null'> AND b.tackle_type = #{tackleType}</if>"
            , "ORDER BY b.tackle_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<TackleInfo> queryList(TackleInfo tackleInfo);

    @Select({"<script>"
            , "select a.*,b.* from order_info_list a join order_tackle_list b on a.order_id = b.order_id where b.id = #{id}"
            , "</script>"})
    TackleInfo getById(Integer id);

    @Update({"<script>"
            , "update order_tackle_list set tackle_status = #{status} where id = #{id}"
            , "</script>"})
    Integer updateStatus(Integer id, int status);

    @Select({"<script>"
            , "select * from order_tackle_list where order_id = #{orderId} and tackle_type =  #{tackleType} and tackle_status = 1"
            , "</script>"})
    TackleInfo queryTackleByType(TackleInfo tackleInfo);

    @Select({"<script>"
            , "select count(*) from order_info_list a join order_tackle_list b on a.order_id = b.order_id join master_user c on a.create_user = c.username where c.create_user = #{userName}"
            , "<if test='tackleInfo.orderId != null and !tackleInfo.orderId.isEmpty()'> AND a.order_id = #{tackleInfo.orderId} </if>"
            , "<if test='tackleInfo.orderName != null and !tackleInfo.orderName.isEmpty()'> AND a.order_name like \"%\"#{tackleInfo.orderName}\"%\"</if>"
            , "<if test='tackleInfo.tackleType != null'> AND b.tackle_type = #{tackleInfo.tackleType}</if>"
            , "</script>"})
    Long querySalesTotal(TackleInfo tackleInfo, String userName);

    @Select({"<script>"
            , "select a.*,b.* from order_info_list a join order_tackle_list b on a.order_id = b.order_id join master_user c on a.create_user = c.username where c.create_user = #{userName}"
            , "<if test='tackleInfo.orderId != null and !tackleInfo.orderId.isEmpty()'> AND a.order_id = #{tackleInfo.orderId} </if>"
            , "<if test='tackleInfo.orderName != null and !tackleInfo.orderName.isEmpty()'> AND a.order_name like \"%\"#{tackleInfo.orderName}\"%\"</if>"
            , "<if test='tackleInfo.tackleType != null'> AND b.tackle_type = #{tackleInfo.tackleType}</if>"
            , "ORDER BY b.tackle_time DESC LIMIT #{tackleInfo.offset}, #{tackleInfo.limit}"
            , "</script>"})
    List<TackleInfo>  querySalesList(TackleInfo tackleInfo, String userName);


    @Select({"<script>"
            , "select count(*) from order_info_list a join order_tackle_list b on a.order_id = b.order_id where b.sales_examine = 1 and b.tackle_type = #{tackleType}"
            , "<if test='tackleInfo.orderId != null and !tackleInfo.orderId.isEmpty()'> AND a.order_id = #{tackleInfo.orderId} </if>"
            , "<if test='tackleInfo.orderName != null and !tackleInfo.orderName.isEmpty()'> AND a.order_name like \"%\"#{tackleInfo.orderName}\"%\"</if>"
            , "<if test='tackleInfo.tackleType != null'> AND b.tackle_type = #{tackleInfo.tackleType}</if>"
            , "</script>"})
    Long queryMarketTotal(TackleInfo tackleInfo,Integer tackleType);

    @Select({"<script>"
            , "select a.*,b.* from order_info_list a join order_tackle_list b on a.order_id = b.order_id where b.sales_examine = 1 and b.tackle_type = #{tackleType}"
            , "<if test='tackleInfo.orderId != null and !tackleInfo.orderId.isEmpty()'> AND a.order_id = #{tackleInfo.orderId} </if>"
            , "<if test='tackleInfo.orderName != null and !tackleInfo.orderName.isEmpty()'> AND a.order_name like \"%\"#{tackleInfo.orderName}\"%\"</if>"
            , "<if test='tackleInfo.tackleType != null'> AND b.tackle_type = #{tackleInfo.tackleType}</if>"
            , "ORDER BY b.tackle_time DESC LIMIT #{tackleInfo.offset}, #{tackleInfo.limit}"
            , "</script>"})
    List<TackleInfo> queryMarketList(TackleInfo tackleInfo,Integer tackleType);

    @Select({"<script>"
            , "select count(*) from order_info_list a join order_tackle_list b on a.order_id = b.order_id "
            , "<if test='orderId != null and !orderId.isEmpty()'> AND a.order_id = #{orderId} </if>"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='tackleType != null'> AND b.tackle_type = #{tackleType}</if>"
            , "</script>"})
    Long queryAllTotal(TackleInfo tackleInfo);

    @Select({"<script>"
            , "select a.*,b.* from order_info_list a join order_tackle_list b on a.order_id = b.order_id "
            , "<if test='orderId != null and !orderId.isEmpty()'> AND a.order_id = #{orderId} </if>"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='tackleType != null'> AND b.tackle_type = #{tackleType}</if>"
            , "ORDER BY b.tackle_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<TackleInfo> queryAllList(TackleInfo tackleInfo);

    @Select({"<script>"
            , "select count(*) from order_info_list a join order_tackle_list b on a.order_id = b.order_id where ((b.tackle_type = 1 and b.market_examine = 1) or (b.tackle_type = 2 and b.sales_examine = 1))"
            , "<if test='orderId != null and !orderId.isEmpty()'> AND a.order_id = #{orderId} </if>"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='tackleType != null'> AND b.tackle_type = #{tackleType}</if>"
            , "</script>"})
    Long queryScTotal(TackleInfo tackleInfo);

    @Select({"<script>"
            , "select a.*,b.* from order_info_list a join order_tackle_list b on a.order_id = b.order_id where ((b.tackle_type = 1 and b.market_examine = 1) or (b.tackle_type = 2 and b.sales_examine = 1))"
            , "<if test='orderId != null and !orderId.isEmpty()'> AND a.order_id = #{orderId} </if>"
            , "<if test='orderName != null and !orderName.isEmpty()'> AND a.order_name like \"%\"#{orderName}\"%\"</if>"
            , "<if test='tackleType != null'> AND b.tackle_type = #{tackleType}</if>"
            , "ORDER BY b.tackle_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<TackleInfo> queryScList(TackleInfo tackleInfo);

    @Update({"<script>"
            , "UPDATE order_tackle_list SET"
            , "sales_examine = #{examineStatus},sales_msg = #{examineMsg},sales_time = now() "
            , " WHERE id = #{id}"
            , "</script>"})
    Integer SalesExamine(TackleInfo tackleInfo);

    @Update({"<script>"
            , "UPDATE order_tackle_list SET"
            , "market_examine = #{examineStatus},market_msg = #{examineMsg},market_time = now() "
            , " WHERE id = #{id}"
            , "</script>"})
    Integer MasterExamine(TackleInfo tackleInfo);

    @Update({"<script>"
            , "UPDATE order_tackle_list SET"
            , "admin_examine = #{examineStatus},admin_msg = #{examineMsg},admin_time = now()"
            , " WHERE id = #{id}"
            , "</script>"})
    Integer AdminExamine(TackleInfo tackleInfo);

    @Update({"<script>"
            , "UPDATE order_info_list SET"
            , "material_id = #{newMaterialId} "
            , " WHERE order_id = #{orderId}"
            , "</script>"})
    Integer changeMaterial(TackleInfo tackleInfo);

    @Update({"<script>"
            , "UPDATE order_info_list SET"
            , "order_status = #{orderRefundStatus} "
            , " WHERE order_id = #{orderId}"
            , "</script>"})
    Integer updateOrderStatus(String orderId, Integer orderRefundStatus);
}
