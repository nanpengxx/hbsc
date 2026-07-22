package com.ifacebox.web.admin.master.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserDepartment;
import com.ifacebox.web.admin.master.model.MasterUserDepartmentQuery;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MasterUserDepartmentDao {

    @Select({"<script>"
            ,"select * from master_user_department"
            ,"<where>"
            ,"<if test='masterUser.type==11'> and create_user=#{masterUser.username} </if>"
            ,"</where>"
            , "  order by create_user,create_time  LIMIT #{masterUserDepartmentQuery.offset}, #{masterUserDepartmentQuery.limit}"
            ,"</script>"})
    List<MasterUserDepartment> query(MasterUserDepartmentQuery masterUserDepartmentQuery,MasterUser masterUser);

    @Select({"<script>"
            ,"select * from master_user_department"
            ,"<where>"
            //销售副总看到自己创建的部门
            ,"<if test='type==11'> and create_user=#{username} </if>"
            //销售、渠道代理、一级代理只能看到自己部门
            ,"<if test='type==12||type==2||type==3'> and id=#{departmentId} </if>"
            ,"</where>"
            ,"</script>"})
    List<MasterUserDepartment> queryDepartment(MasterUser masterUser);


    @Select({"<script>"
            , "SELECT COUNT(*) FROM master_user_department"
            ,"<where>"
            ,"<if test='masterUser.type==11'> and create_user=#{masterUser.username} </if>"
            ,"</where>"
            , "</script>"})
    Long total(MasterUserDepartmentQuery masterUserDepartmentQuery, MasterUser masterUser);

    @Insert({"<script>"
            , "INSERT INTO master_user_department"
            , "( department, remarks, create_user, create_time)"
            , "VALUES ( #{department}, #{remarks}, #{createUser},now())"
            , "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer save(MasterUserDepartment masterUserDepartment);


    @Update({"<script>"
            , "update master_user_department"
            , "set department=#{department},remarks=#{remarks},update_time=now()"
            ," where id=#{id}"
            , "</script>"})
    Integer edit(MasterUserDepartment masterUserDepartment);

    @Delete({"<script>"
            , "DELETE FROM master_user_department WHERE id = #{id}"
            , "</script>"})
    Integer delete(Integer id);

    @Select({"<script>"
            ,"select * from master_user_department where id=#{id} limit 1"
            ,"</script>"})
    MasterUserDepartment queryById(Integer id);

    @Select({"<script>"
            ,"select * from master_user_department where department=#{department} limit 1"
            ,"</script>"})
    MasterUserDepartment queryByDepartment(String  department);

    @Select({"<script>"
            ,"select * from master_user_department where department=#{department} and id!=#{id} limit 1"
            ,"</script>"})
    MasterUserDepartment queryByDepartmentAndId(String  department,Integer id);

    @Select({"<script>"
            ," select count(1) from master_user where department_id=#{id}"
            ,"</script>"})
    Integer queryContByDepartmentId(Integer id);

}
