package com.ifacebox.web.admin.master.dao;

import com.ifacebox.web.admin.master.model.MasterMenu;
import com.ifacebox.web.admin.master.model.MasterRoleHome;
import com.ifacebox.web.admin.master.model.MasterRoleMenu;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

@Mapper
@Component
public interface MasterRoleHomeDao {

    @Select({"<script>"
            , "SELECT * FROM master_role_home WHERE role_id = #{roleId}"
            , "</script>"})
    MasterRoleHome queryByRoleId(Integer roleId);

    @Delete({"<script>"
            , "DELETE FROM master_role_home WHERE role_id = #{roleId}"
            , "</script>"})
    Integer delete(Integer roleId);

    @Insert({"<script>"
            , "INSERT INTO master_role_home ( role_id, home_id ) VALUES ( #{roleId}, #{homeId} )"
            , "</script>"})
    Integer save(MasterRoleHome masterRoleHome);

    @Select({"<script>"
            , "select a.user_id,b.role_id,c.home_id,c.create_time,d.address from master_user_group a join master_group_role b on a.group_id = b.group_id join master_role_home c on b.role_id = c.role_id join master_menu d on c.home_id = d.id where a.user_id = #{userId} order by c.create_time desc limit 0,1 "
            , "</script>"})
    MasterMenu getHome(Integer userId);
}
