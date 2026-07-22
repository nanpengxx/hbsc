package com.ifacebox.web.modules.cms.dao;


import com.ifacebox.web.modules.cms.model.CmsBannerInfo;
import com.ifacebox.web.modules.cms.model.CmsFileInfo;
import com.ifacebox.web.modules.cms.model.CmsFileInfoQuery;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface CmsBannerInfoDao {

    @Select({"<script>"
            , "select * from cms_banner_info "
            , "<where>"
            , "<if test='name!=null and !name.isEmpty()'> and name like concat('%',#{name},'%')</if>"
            , "<if test='moduleType!=null and !moduleType.isEmpty()'> and moduleType=#{moduleType} </if>"
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status} </if>"
            , "</where>"
            , " order by moduleType,orderId"
            , "<if test='offset!=null and limit!=null'> LIMIT #{offset}, #{limit} </if>"
            , "</script>"
    })
    List<CmsBannerInfo> queryAll(CmsFileInfoQuery cmsFileInfoQuery);

    @Select({"<script>"
            , "select count(*) from cms_banner_info"
            , "<where>"

            , "<if test='name!=null and !name.isEmpty()'> and name like concat('%',#{name},'%')</if>"
            , "<if test='moduleType!=null and !moduleType.isEmpty()'> and moduleType=#{moduleType} </if>"
            , "<if test='status!=null and !status.isEmpty()'> and status=#{status} </if>"
            , "</where>"
            , "</script>"})
    Long total(CmsFileInfoQuery cmsFileInfoQuery);

    @Insert({"<script>"
            , "insert into  cms_banner_info(name,fileUrl,orderId,moduleType,status,description,iconUrl) values(#{name},#{fileUrl},#{orderId},#{moduleType},#{status},#{description},#{iconUrl})"
            , "</script>"})
    Integer save(CmsBannerInfo cmsBannerInfo);

    @Insert({"<script>"
            , "update cms_banner_info set name=#{name},fileUrl=#{fileUrl},orderId=#{orderId},moduleType=#{moduleType},status=#{status},description=#{description},iconUrl=#{iconUrl} where id=#{id}"
            , "</script>"})
    Integer edit(CmsBannerInfo cmsBannerInfo);

    @Delete("delete from cms_banner_info where id=#{id}")
    Integer deleteById(Integer id);


}
