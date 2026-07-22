package com.ifacebox.web.modules.cms.dao;

import com.ifacebox.web.modules.cms.model.CmsBannerInfo;
import com.ifacebox.web.modules.cms.model.CmsFileInfoQuery;
import com.ifacebox.web.modules.cms.model.FullScreenInfo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.List;

@Component
@Mapper
public interface FullScreenInfoDao {

    @Select({"<script>"
            , "select * from cms_screen_info  "
            , "<where>"
            , "<if test='name!=null and !name.isEmpty()'> and name=#{name}</if>"
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status}</if>"
            , "</where>"
            , " order by orderId"
            , "<if test='offset!=null and limit!=null'> LIMIT #{offset}, #{limit} </if>"
            , "</script>"})
    List<FullScreenInfo> queryAll(CmsFileInfoQuery cmsFileInfoQuery);

    @Select({"<script>"
            , "select count(*) from cms_screen_info"
            , "<where>"
            , "<if test='name!=null and !name.isEmpty()'> and name=#{name}</if>"
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status}</if>"
            , "</where>"
            , "</script>"})
    Long total(CmsFileInfoQuery cmsFileInfoQuery);


    @Insert({"<script>"
            , "insert into  cms_screen_info(name,description,iconUrl,fileUrl,orderId,status) "
            , " values(#{name},#{description},#{iconUrl},#{fileUrl},#{orderId},#{status})"
            , "</script>"})
    Integer save(FullScreenInfo fullScreenInfo);

    @Insert({"<script>"
            , "update cms_screen_info set name=#{name},description=#{description},orderId=#{orderId},iconUrl=#{iconUrl},fileUrl=#{fileUrl},status=#{status}"
            , " where id=#{id}"
            , "</script>"})
    Integer edit(FullScreenInfo fullScreenInfo);

    @Delete("delete from cms_screen_info where id=#{id}")
    Integer deleteById(Integer id);
}
