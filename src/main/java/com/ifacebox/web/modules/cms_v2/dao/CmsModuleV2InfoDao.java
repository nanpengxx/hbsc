package com.ifacebox.web.modules.cms_v2.dao;

import com.ifacebox.web.modules.cms.model.CmsModuleInfo;
import com.ifacebox.web.modules.cms_v2.model.CmsModuleV2Info;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface CmsModuleV2InfoDao {

    @Select({"<script>"
            , "select * from cms_module_v2_info where module_id=#{moduleId} and parent_id=#{parentId}"
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status} </if>"
            , "  order by order_id "
            , "</script>"
    })
    List<CmsModuleV2Info> queryByModuleId(Integer moduleId, Integer parentId, String status);

    @Select({"<script>"
            , "select * from cms_module_v2_info where module_id=#{moduleId} and parent_id!=0"
            , "  order by order_id "
            , "</script>"
    })
    List<CmsModuleV2Info> queryByModuleIdExParent(String moduleId);

    @Select({"<script>"
            , "select * from cms_module_v2_info where order_id=#{moduleId} and parent_id=0 and type=#{type}"
            , "  order by order_id limit 1"
            , "</script>"
    })
    CmsModuleV2Info queryByModuleIdInParent(String moduleId,String type);


    @Select({"<script>"
            , "select * from cms_module_v2_info where parent_id=#{parentId}"
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status} </if>"
            , "  order by order_id  "
            , "</script>"
    })
    List<CmsModuleV2Info> queryByParentIdAndStatus(Integer parentId, String status);

    @Select({"<script>"
            , "select * from cms_module_v2_info where parent_id=0"
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status} </if>"
            , "<if test='type!=null and !type.isEmpty()'> and type=#{type} </if>"
            , "  order by order_id limit #{index},1 "
            , "</script>"
    })
    CmsModuleInfo queryRowIndex(Integer index, String status,String type);

    @Select({"<script>"
            , "select * from cms_module_v2_info where parent_id=#{parentId}  "
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status} </if>"
            , "<if test='type!=null and !type.isEmpty()'> and type=#{type} </if>"
            , " order by order_id"
            , "</script>"
    })
    List<CmsModuleV2Info> queryByParentId(Integer parentId, String status,String type);

    @Select({"<script>"
            , "select * from cms_module_v2_info where parent_id=#{parentId} limit 1"
            , "</script>"
    })
    CmsModuleV2Info selectOneByParentId(Integer parentId);


    @Select({"<script>"
            , "select * from cms_module_v2_info where id=#{id} "
            , "</script>"
    })
    CmsModuleV2Info selectOneById(Integer parentId);

    @Insert({"<script>"
            , "INSERT INTO cms_module_v2_info"
            , "( parent_id, name,order_id,status,url,activeUrl,subTitle,linkUrl,type)"
            , "VALUES ( #{parentId}, #{name},#{orderId},#{status},#{url},#{activeUrl},#{subTitle},#{linkUrl},#{type})"
            , "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer save(CmsModuleV2Info cmsModuleInfo);

    @Insert({"<script>"
            , "update cms_module_v2_info"
            , "set parent_id=#{parentId}, name=#{name},"
            , "order_id=#{orderId},status=#{status},url=#{url},activeUrl=#{activeUrl},subTitle=#{subTitle},linkUrl=#{linkUrl}"
            , "where id=#{id}"
            , "</script>"})
    Integer edit(CmsModuleV2Info cmsModuleInfo);

    @Insert({"<script>"
            , "delete from  cms_module_v2_info "
            , " where id=#{id}"
            , "</script>"})
    Integer delete(Integer id);
}
