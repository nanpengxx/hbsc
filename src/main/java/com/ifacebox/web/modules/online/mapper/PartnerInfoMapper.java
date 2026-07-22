package com.ifacebox.web.modules.online.mapper;

import com.ifacebox.web.modules.online.model.PartnerInfo;
import com.ifacebox.web.modules.online.model.PartnerInfoQuery;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PartnerInfoMapper {

    @Select({"<script>"
            , "select * from online_partner_info "
            , "<where>"
            ,"<if test='name != null and !name.isEmpty()'> and name like concat('%',#{name},'%') </if>"
            ,"<if test='city != null and !city.isEmpty()'> and city like concat('%',#{city},'%') </if>"
            ,"<if test='startTime != null and !startTime.isEmpty()'> and createTime &gt;=#{startTime} </if>"
            ,"<if test='endTime != null and !endTime.isEmpty()'> and createTime &lt;=#{endTime} </if>"
            ,"<if test='status != null and !status.isEmpty()'> and status=#{status} </if>"
            , "</where>"
            ," order by createTime desc "
            , "LIMIT #{offset}, #{limit}"
            , "</script>"
    })
    List<PartnerInfo> queryAll(PartnerInfoQuery partnerInfoQuery);

    @Select({"<script>"
            , "select count(*) from online_partner_info"
            , "<where>"
            ,"<if test='name != null and !name.isEmpty()'> and name like concat('%',#{name},'%') </if>"
            ,"<if test='city != null and !city.isEmpty()'> and city like concat('%',#{city},'%') </if>"
            ,"<if test='startTime != null and !startTime.isEmpty()'> and createTime &gt;=#{startTime} </if>"
            ,"<if test='endTime != null and !endTime.isEmpty()'> and createTime &lt;=#{endTime} </if>"
            ,"<if test='status != null and !status.isEmpty()'> and status=#{status} </if>"
            , "</where>"
            , "</script>"})
    Long total(PartnerInfoQuery partnerInfoQuery);

    @Insert({"<script>"
            , "insert into  online_partner_info(name,company,telephone,detail,remarks,status,city,createTime)"
            ," values(#{name},#{company},#{telephone},#{detail},#{remarks},#{status},#{city},now())"
            , "</script>"})
    Integer save(PartnerInfo partnerInfo);

    @Insert({"<script>"
            , "update online_partner_info set status=#{status},remarks=#{remarks},updateTime=now() where id=#{id}"
            , "</script>"})
    Integer edit(PartnerInfo partnerInfo);

}
