package com.ifacebox.web.yitou.order.dao;

import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

@Mapper
@Component
public interface OrderDao {

    @Insert({"<script>"
            , "INSERT INTO order_info_list"
            , "(order_id,order_name,ads_type,start_time,end_time,material_id,create_user)"
            , "VALUES ( #{orderInfo.orderId},#{orderInfo.orderName}, #{orderInfo.adsTypeId},#{orderInfo.startTime},#{orderInfo.endTime},#{orderInfo.materialId},#{createUser})"
            , "</script>"})
    Integer addOrder(PoiPrice orderInfo,String createUser);

    @Insert({"<script>"
            , "INSERT INTO order_poi_list"
            , "(order_id,poi_id,ads_type_id)"
            , "VALUES ( #{orderInfo.orderId},#{poi},#{orderInfo.adsTypeId})"
            , "</script>"})
    Integer selectPoiSave(PoiPrice orderInfo,String poi);
}
