package com.ifacebox.web.modules.resource.adtype.dao;

import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface AdsTypeDao {

    @Select({"<script>"
            , "SELECT a.*,b.media_name FROM ads_type_info a left join media_info_list b on a.media_id = b.media_id WHERE a.parent_id = #{parentId} ORDER BY a.create_time"
            , "</script>"})
    List<AdsTypeInfo> queryByParentId(String parentId);

    @Select({"<script>"
            , "SELECT a.* FROM ads_type_info a where a.parent_id!=0"
            , "</script>"})
    List<AdsTypeInfo> queryAllAdslot();


    @Select({"<script>"
            , "SELECT * from ads_type_info where media_id = #{mediaId}"
            , "</script>"})
    List<AdsTypeInfo> queryByMedia(String mediaId);

    @Select({"<script>"
            , "SELECT * FROM ads_type_info WHERE title = #{title}"
            , "</script>"})
    AdsTypeInfo queryByName(String name);

    @Select({"<script>"
            , "SELECT * FROM ads_type_info WHERE id = #{id}"
            , "</script>"})
    AdsTypeInfo queryById(Object id);

    @Insert({"<script>"
            , "INSERT INTO ads_type_info"
            , "(id,media_id,attribute,parent_id,title,describes,create_user,show_number,show_time)"
            , "VALUES ( #{id},#{mediaId},#{attribute},#{parentId}, #{title}, #{describes}, #{createUser}, #{showNumber}, #{showTime})"
            , "</script>"})
    Integer save(AdsTypeInfo industryInfo);

    Integer saveAdsType(AdsTypeInfo industryInfo);
    @Update({"<script>"
            , "UPDATE ads_type_info SET"
            , " parent_id = #{parentId},media_id = #{mediaId},title = #{title}, describes = #{describes}, update_user = #{updateUser}, update_time = now(),show_number = #{showNumber},show_time = #{showTime}"
            , " WHERE id = #{id}"
            , "</script>"})
    Integer edit(AdsTypeInfo industryInfo);

    @Delete({"<script>"
            , "DELETE FROM ads_type_info WHERE id = #{id}"
            , "</script>"})
    Integer delete(String id);

    @Select({"<script>"
            , "SELECT * from ads_type_info where parent_id = #{adsType} and media_id = #{mediaId}"
            , "</script>"})
    AdsTypeInfo queryByTypeAndMedia(String adsType, String mediaId);
}