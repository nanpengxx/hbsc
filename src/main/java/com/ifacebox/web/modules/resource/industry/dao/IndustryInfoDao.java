package com.ifacebox.web.modules.resource.industry.dao;

import com.ifacebox.web.admin.master.model.MasterMenu;
import com.ifacebox.web.modules.resource.industry.model.IndustryInfo;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface IndustryInfoDao {

    @Select({"<script>"
            , "SELECT * FROM industry_scene_info WHERE parent_id = #{parentId} ORDER BY create_time"
            , "</script>"})
    List<IndustryInfo> queryByParentId(Integer parentId);

    @Select({"<script>"
            , "SELECT * FROM industry_scene_info WHERE title = #{title}"
            , "</script>"})
    IndustryInfo queryByName(String name);

    @Select({"<script>"
            , "SELECT * FROM industry_scene_info WHERE id = #{id}"
            , "</script>"})
    IndustryInfo queryById(Integer id);

    @Insert({"<script>"
            , "INSERT INTO industry_scene_info"
            , "(parent_id,title,describes,create_user)"
            , "VALUES ( #{parentId}, #{title}, #{describes}, #{createUser})"
            , "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer save(IndustryInfo industryInfo);

    @Update({"<script>"
            , "UPDATE industry_scene_info SET"
            , " parent_id = #{parentId}, title = #{title}, describes = #{describes}, update_user = #{updateUser}, update_time = now()"
            , " WHERE id = #{id}"
            , "</script>"})
    Integer edit(IndustryInfo industryInfo);

    @Delete({"<script>"
            , "DELETE FROM industry_scene_info WHERE id = #{id}"
            , "</script>"})
    Integer delete(Integer id);

    @Select({"<script>"
            , "SELECT * FROM poi_info_list WHERE scene_id = #{id} or industry_id = #{id}"
            , "</script>"})
    List<PoiInfo> queryTerminal(Integer id);
}
