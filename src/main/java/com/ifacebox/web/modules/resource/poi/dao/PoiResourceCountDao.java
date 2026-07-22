package com.ifacebox.web.modules.resource.poi.dao;

import com.ifacebox.web.modules.resource.poi.model.PoiCountInfo;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PoiResourceCountDao {

    @Select({"<script>"
            ,"select a.*,b.title as industryName from (select scene_id,count(*) as poiNum, sum(screen_num) as screenNum from poi_info_list where display = 1 group by scene_id) a join industry_scene_info b on a.scene_id = b.id order by a.screenNum desc"
            , "</script>"})
    List<PoiCountInfo> countAllByIndustry();

    @Select({"<script>"
            ,"select scene_id,count(1) as poiNum,sum(screen_num) as screen_num  from poi_info_list where display = 1 group by scene_id"
            , "</script>"})
    List<PoiCountInfo> countAllBySceneId();

    @Select({"<script>"
            ,"select media_id,count(1) as poiNum,sum(screen_num) as screen_num  from poi_info_list where display = 1 group by media_id"
            , "</script>"})
    List<PoiCountInfo> countAllByMediaId();

    @Select({"<script>"
            ,"select a.*,i.title as industryName from ("
            ,"select industry_id as industryId,count(1) as poiNum,sum(screen_num) as screenNum from poi_info_list where display = 1) a left join industry_scene_info i on a.industryId=i.id"
            , "</script>"})
    PoiCountInfo countAll();

    @Select({"<script>"
            ,"select province as province,count(*) as poiNum,sum(screen_num) as screenNum from poi_info_list where display = 1 group by province order by screenNum desc "
            , "</script>"})
    List<PoiCountInfo> countAllByProvince();



}
