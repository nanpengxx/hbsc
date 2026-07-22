package com.ifacebox.web.modules.cms.dao;

import com.ifacebox.web.modules.cms.model.CmsContentInfo;
import com.ifacebox.web.modules.finance.model.FinanceCountInfo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface CmsContentInfoDao {

    @Select({"<script>"
            , "select * from cms_content_info where id=#{id} limit 1"
            , "</script>"
    })
    CmsContentInfo queryById(Integer id);

    @Select({"<script>"
            , "select * from cms_content_info where moduleId=#{moduleId} limit 1"
            , "</script>"
    })
    CmsContentInfo queryByModuleId(Integer moduleId);

    @Insert("insert into cms_content_info(moduleId,content) values(#{moduleId},#{content}) ")
    Integer save(CmsContentInfo cmsContentInfo);

    @Insert("update  cms_content_info set content=#{content} where  moduleId=#{moduleId}")
    Integer edit(CmsContentInfo cmsContentInfo);

    @Delete("delete from cms_content_info where moduleId=#{id}")
    Integer delByModuleId(Integer id);

}
