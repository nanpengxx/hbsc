package com.ifacebox.web.modules.resource.industry.dao.count;

import com.ifacebox.web.modules.resource.industry.model.IndustryInfo;
import com.ifacebox.web.modules.resource.industry.model.count.PoiIndustryInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PoiIndustryInfoDao {
    @Select({"<script>"
            , "SELECT * FROM industry_scene_info WHERE parent_id = #{parentId} ORDER BY create_time"
            , "</script>"})
    List<PoiIndustryInfo> queryByParentId(Integer parentId);

    @Select({"<script>"
            , "SELECT * FROM industry_scene_info WHERE id = #{id}"
            , "</script>"})
    PoiIndustryInfo queryById(Integer id);
}
