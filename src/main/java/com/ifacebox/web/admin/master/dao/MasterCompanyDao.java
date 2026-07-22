package com.ifacebox.web.admin.master.dao;

import com.ifacebox.web.admin.master.model.MasterCompany;
import com.ifacebox.web.admin.master.model.MasterCompanyQuery;
import com.ifacebox.web.admin.master.model.MasterUserDepartment;
import org.apache.ibatis.annotations.*;

import java.util.List;


@Mapper
public interface MasterCompanyDao {

    @Select({"<script>"
            ,"select * from master_company"
            , "LIMIT #{offset}, #{limit}"
            ,"</script>"})
    List<MasterCompany> query(MasterCompanyQuery masterCompanyQuery);

    @Select({"<script>"
            ,"select * from master_company"
            ,"</script>"})
    List<MasterCompany> queryAll();

    @Select({"<script>"
            ,"select count(*) from master_company"
            ,"</script>"})
    Long total(MasterCompanyQuery masterCompanyQuery);

    @Insert({"<script>"
            ,"insert into master_company(company,remarks) values(#{company},#{remarks})"
            ,"</script>"})
    Integer save(MasterCompany masterCompany);

    @Update({"<script>"
            ,"update master_company set company=#{company},remarks=#{remarks} where id=#{id}"
            ,"</script>"})
    Integer edit(MasterCompany masterCompany);

    @Delete({"<script>"
            ,"delete from master_company where id=#{id}"
            ,"</script>"})
    Integer delete(String id);

    @Select({"<script>"
            ,"select * from master_company where company=#{company} limit 1"
            ,"</script>"})
    MasterCompany queryByCompany(String company);

    @Select({"<script>"
            ,"select * from master_company where id=#{id} limit 1"
            ,"</script>"})
    MasterCompany queryById(String id);

    @Select({"<script>"
            ,"select * from master_company where company=#{company} and id!=#{id} limit 1"
            ,"</script>"})
    MasterCompany queryByCompanyAndId(String  company, String id);
}
