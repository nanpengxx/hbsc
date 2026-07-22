package com.ifacebox.web.admin.master.dao;

import com.ifacebox.web.admin.master.model.MasterGroup;
import com.ifacebox.web.admin.master.model.MasterUser;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author znn
 */
@Mapper
@Component
public interface MasterGroupDao {

    @Select({"<script>"
            , "SELECT m.* FROM master_group m"
            , "<where>"
            , "<if test='type==1'> and m.id=1</if>"
            , "<if test='type==2'> and m.id in (3,16)</if>"
            , "<if test='type==3'> and m.id in (5,16)</if>"
            , "<if test='type==4'> and m.id in (4,12)</if>"
            , "<if test='type==5'> and m.id in (2)</if>"
            , "<if test='type==6'> and m.id in (1)</if>"
            , "<if test='type==10'> and m.id in (3,10,12,13,14,15,16)</if>"
            , "<if test='type==11'> and m.id in (3,13,14,15,16)</if>"
            , "<if test='type==12'> and m.id in (3,14,15,16)</if>"
            , "</where>"
            , "</script>"})
    List<MasterGroup> query(MasterUser masterUser);

    @Select({"<script>"
            , "SELECT COUNT(*) FROM master_group"
            , "</script>"})
    Long total();

    @Select({"<script>"
            , "SELECT * FROM master_group WHERE id = #{id}"
            , "</script>"})
    MasterGroup queryById(Integer id);

    @Select({"<script>"
            , "SELECT * FROM master_group WHERE group_name = #{groupName}"
            , "</script>"})
    MasterGroup queryByGroupName(String groupName);

    @Insert({"<script>"
            , "INSERT INTO master_group"
            , "( group_name, group_explain, status_id, create_user )"
            , "VALUES ( #{groupName}, #{groupExplain}, #{statusId}, #{createUser} )"
            , "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer save(MasterGroup masterGroup);

    @Update({"<script>"
            , "UPDATE master_group SET"
            , "group_name = #{groupName}, group_explain = #{groupExplain}, status_id = #{statusId}, update_user = #{updateUser}, update_time = now()"
            , " WHERE id = #{id}"
            , "</script>"})
    Integer edit(MasterGroup masterGroup);

    @Delete({"<script>"
            , "DELETE FROM master_group WHERE id = #{id}"
            , "</script>"})
    Integer delete(Integer id);
}
