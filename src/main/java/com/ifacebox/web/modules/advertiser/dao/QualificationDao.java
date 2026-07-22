package com.ifacebox.web.modules.advertiser.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.advertiser.model.Qualification;
import com.ifacebox.web.modules.advertiser.model.QualificationQuery;
import com.ifacebox.web.modules.finance.model.FinanceInfoManager;
import com.ifacebox.web.modules.finance.model.FinanceInfoQuery;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface QualificationDao {
    @Select({"<script>"
            , "select a.*,m.name as userName from ad_qualification a left join master_user m on a.user_id=m.id"
            ,"<where>"
            ,"<if test=' masterUser.type==2  or masterUser.type==3  or masterUser.type==1 '>  and  m.id=#{masterUser.id} or m.create_user=#{masterUser.username} </if>"
            ,"<if test='qualificationQuery.status!=null and !qualificationQuery.status.isEmpty()'> and a.status=#{qualificationQuery.status}</if>"
            ,"<if test='qualificationQuery.username!=null and !qualificationQuery.username.isEmpty()'> and m.username=#{qualificationQuery.username}</if>"
            ,"</where>"
            ," order by  a.create_time desc LIMIT #{qualificationQuery.offset}, #{qualificationQuery.limit} "
            , "</script>"})
    List<Qualification> query(QualificationQuery qualificationQuery,MasterUser masterUser);

    @Select({"<script>"
            , "select count(*) from ad_qualification a left join master_user m on a.user_id=m.id"
            ,"<where>"
            ,"<if test=' masterUser.type==2  or masterUser.type==3  or masterUser.type==1 '>  and  m.id=#{masterUser.id} or m.create_user=#{masterUser.username} </if>"
            ,"<if test='qualificationQuery.status!=null and !qualificationQuery.status.isEmpty()'> and a.status=#{qualificationQuery.status}</if>"
            ,"<if test='qualificationQuery.username!=null and !qualificationQuery.username.isEmpty()'> and m.username=#{qualificationQuery.username}</if>"
            ,"</where>"
            , "</script>"})
    Long total(QualificationQuery qualificationQuery,MasterUser masterUser);

    @Insert({"<script>"
            ,"insert into ad_qualification(user_id,short_name,company,type,status,business_license_url,create_time)"
            ," values(#{userId},#{shortName},#{company},#{type},#{status},#{businessLicenseUrl},now())"
            , "</script>"})
    Integer save(Qualification qualification);

    @Insert({"<script>"
            ,"update ad_qualification set short_name=#{shortName},company=#{company},type=#{type},business_license_url=#{businessLicenseUrl},status=#{status} where id=#{id} "
            , "</script>"})
    Integer edit(Qualification qualification);
    @Insert({"<script>"
            ,"update ad_qualification set short_name=#{shortName},company=#{company},type=#{type},status=#{status} where id=#{id} "
            , "</script>"})
    Integer editIfUrlIsNull(Qualification qualification);

    @Update("update ad_qualification set status=#{status},verify_reason=#{verifyReason} where id=#{id}")
    Integer verify(Qualification qualification);

    @Select("select count(*) from ad_qualification where user_id=#{userId}")
    Integer queryByUserId(String userId);

    @Select({"<script>"
            ,"select *  from ad_qualification where user_id=#{userId} "
            , "</script>"})
    Qualification queryQualificationByUserId(String userId);

    @Select({"<script>"
            ,"select *  from ad_qualification where id=#{id} "
            , "</script>"})
    Qualification queryQualificationById(Integer id);

    @Delete("delete from ad_qualification where id=#{id}")
    Integer deleteById(String id);


}
