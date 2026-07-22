package com.ifacebox.web.modules.cms_v2.dao;

import com.ifacebox.web.modules.cms_v2.model.CmsModelInfo;
import com.ifacebox.web.modules.cms_v2.model.CmsModelInfoQuery;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface ModelInfoDao {

    @Select({"<script>"
            , "select m.*,i.name as modelName,i.type from cms_model_info m left join cms_module_v2_info i on m.moduleId=i.Id "
            , "<where>"
            , "<if test='modelName!=null and !modelName.isEmpty()'> and i.name like concat('%',#{modelName},'%')</if>"
            , "<if test='type!=null and !type.isEmpty()'> and i.type=#{type}</if>"
            , "</where>"
            , " order by i.type,i.name"
            , "LIMIT #{offset}, #{limit}"
            , "</script>"
    })
    List<CmsModelInfo> queryAll(CmsModelInfoQuery cmsModelInfoQuery);


    @Select({"<script>"
            , "select * from cms_model_info where  moduleId in (select id from cms_module_v2_info where parent_id=0 and order_id=#{orderId} and type=#{type}) and status=1"
            , "</script>"
    })
    List<CmsModelInfo> queryAllByOrderId(String orderId,String type);

    @Select({"<script>"
            , "select * from cms_model_info where moduleId=#{moduleId} "
            , "</script>"
    })
    List<CmsModelInfo> queryByModuleId(String moduleId);

    @Select({"<script>"
            , "select count(1) from cms_model_info m left join cms_module_v2_info i on m.moduleId=i.Id"
            , "<where>"
            , "<if test='modelName!=null and !modelName.isEmpty()'> and i.name like concat('%',#{modelName},'%')</if>"
            , "<if test='type!=null and !type.isEmpty()'> and i.type=#{type}</if>"
            , "</where>"
            , "</script>"})
    Long total(CmsModelInfoQuery cmsModelInfoQuery);

    @Insert({"<script>"
            , "insert into  cms_model_info(modelName,bannerUrl,modelSort,imgType,status,moduleId) values(#{modelName},#{bannerUrl},#{modelSort},#{imgType},#{status},#{moduleId})"
            , "</script>"})
    Integer save(CmsModelInfo cmsModelInfo);

    @Insert({"<script>"
            , "update cms_model_info set modelName=#{modelName},bannerUrl=#{bannerUrl},modelSort=#{modelSort},imgType=#{imgType},status=#{status} where id=#{id}"
            , "</script>"})
    Integer edit(CmsModelInfo cmsModelInfo);

    @Delete("delete from cms_model_info where id=#{id}")
    Integer deleteById(Integer id);

    @Delete("delete from cms_model_info where moduleId=#{moduleId}")
    Integer deleteByModuleId(Integer moduleId);

    @Select({"<script>"
            , "select * from cms_model_info where  modelSort=#{index} limit 1"
            , "</script>"})
    CmsModelInfo queryByIndex(String index);

    @Select({"<script>"
            , "select * from cms_model_info where  id=#{id} limit 1"
            , "</script>"})
    CmsModelInfo queryById(String id);

    @Select({"<script>"
            , "select count(1) from cms_model_info where modelSort=#{index} and imgType=#{imgType}"
            , "</script>"})
    Integer queryByModelSortAndImgType(String index, String imgType);

}
