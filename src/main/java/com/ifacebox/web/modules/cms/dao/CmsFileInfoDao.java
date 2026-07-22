package com.ifacebox.web.modules.cms.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.advertiser.model.QualificationQuery;
import com.ifacebox.web.modules.cms.model.CmsFileInfo;
import com.ifacebox.web.modules.cms.model.CmsFileInfoQuery;
import com.ifacebox.web.modules.cms.model.CmsModuleInfo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface CmsFileInfoDao {

    @Select({"<script>"
            , "select * from cms_file_info "
            , "<where>"
            , "<if test='name!=null and !name.isEmpty()'> and name like concat('%',#{name},'%')</if>"
            , "</where>"
            , " order by create_time desc  LIMIT #{offset}, #{limit} "
            , "</script>"
    })
    List<CmsFileInfo> queryAll(CmsFileInfoQuery cmsFileInfoQuery);

    @Select({"<script>"
            , "select count(*) from cms_file_info"
            , "<where>"
            , "<if test='name!=null and !name.isEmpty()'> and name like concat('%',#{name},'%')</if>"
            , "</where>"
            , "</script>"})
    Long total(CmsFileInfoQuery cmsFileInfoQuery);


    @Insert({"<script>"
            , "insert into  cms_file_info(name,fileUrl,remarks,create_time) values(#{name},#{fileUrl},#{remarks},now())"
            , "</script>"})
    Integer save(CmsFileInfo cmsFileInfo);

    @Insert({"<script>"
            , "update cms_file_info set name=#{name},remarks=#{remarks},update_time=now() where id=#{id}"
            , "</script>"})
    Integer edit(CmsFileInfo cmsFileInfo);


    @Select({"<script>"
            , "select * from cms_file_info where id=#{id}"
            , "</script>"})
    CmsFileInfo queryById(Integer id);

    @Delete("delete from cms_file_info where id=#{id}")
    Integer deleteById(Integer id);


}
