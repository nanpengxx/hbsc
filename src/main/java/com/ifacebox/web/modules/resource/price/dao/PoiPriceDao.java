package com.ifacebox.web.modules.resource.price.dao;

import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PoiPriceDao {

  @Select({"<script>"
          , "SELECT * FROM media_info_list WHERE media_id = #{mediaId}"
          , "</script>"})
  MediaInfo queryByMediaId(String mediaId);

  @Select({"<script>"
          , "SELECT price FROM poi_adslot_price where poi_id = #{poiId} and adslot_id = #{adslotId}"
          , "</script>"})
  Double getPrice(String poiId, String adslotId);

    @Select({"<script>"
            , "SELECT * FROM poi_adslot_price where poi_id = #{poiId} and adslot_id = #{adslotId}"
            , "</script>"})
    PoiPrice queryById(String poiId, String adslotId);


    @Insert({"<script>"
            , "INSERT INTO poi_adslot_price"
            , "(poi_id, adslot_id,price,update_user)"
            , "VALUES ( #{poiId}, #{adslotId},#{price},#{updateUser})"
            , "</script>"})
    Integer insert(PoiPrice poiPrice);

    @Update({"<script>"
            , "UPDATE poi_adslot_price SET"
            , "price = #{price},update_user = #{updateUser}"
            , " WHERE poi_id = #{poiId} and adslot_id = #{adslotId}"
            , "</script>"})
    Integer update(PoiPrice poiPrice);
}


