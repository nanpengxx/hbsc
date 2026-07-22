package com.ifacebox.web.modules.cms.dao;

import com.ifacebox.web.admin.master.model.MasterMenu;
import com.ifacebox.web.modules.cms.model.CmsModuleInfo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface CmsModuleInfoDao {

    @Select({"<script>"
            , "select * from cms_module_info where module_id=#{moduleId} and parent_id=#{parentId}"
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status} </if>"
            , "  order by order_id "
            , "</script>"
    })
    List<CmsModuleInfo> queryByModuleId(Integer moduleId, Integer parentId, String status);

    @Select({"<script>"
            , "select * from cms_module_info where parent_id=#{parentId}"
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status} </if>"
            , "  order by order_id  "
            , "</script>"
    })
    List<CmsModuleInfo> queryByParentIdAndStatus(Integer parentId, String status);

    @Select({"<script>"
            , "select * from cms_module_info where parent_id=0"
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status} </if>"
            , "  order by order_id limit #{index},1 "
            , "</script>"
    })
    CmsModuleInfo queryRowIndex(Integer index, String status);

    @Select({"<script>"
            , "select * from cms_module_info where parent_id=#{parentId}  "
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status} </if>"
            , " order by order_id"
            , "</script>"
    })
    List<CmsModuleInfo> queryByParentId(Integer parentId, String status);

    @Select({"<script>"
            , "select * from cms_module_info where parent_id=#{parentId} limit 1"
            , "</script>"
    })
    CmsModuleInfo selectOneByParentId(Integer parentId);

    @Select({"<script>"
            , "select * from cms_module_info where id=#{id} "
            , "</script>"
    })
    CmsModuleInfo selectOneById(Integer parentId);

    @Insert({"<script>"
            , "INSERT INTO cms_module_info"
            , "( parent_id, name,order_id,status)"
            , "VALUES ( #{parentId}, #{name},#{orderId},#{status})"
            , "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer save(CmsModuleInfo cmsModuleInfo);

    @Insert({"<script>"
            , "update cms_module_info"
            , "set parent_id=#{parentId}, name=#{name},"
            , "order_id=#{orderId},status=#{status}"
            , "where id=#{id}"
            , "</script>"})
    Integer edit(CmsModuleInfo cmsModuleInfo);

    @Insert({"<script>"
            , "delete from  cms_module_info "
            , " where id=#{id}"
            , "</script>"})
    Integer delete(Integer id);
}
