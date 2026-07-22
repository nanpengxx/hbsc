package com.ifacebox.web.admin.master.dao;

import com.ifacebox.web.admin.master.model.MasterRoleMenu;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserAgentBind;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MasterUserAgentBindDao {

    @Insert({"<script>"
            , "INSERT INTO master_user_agent_bind ( user_id, bind_user_id ) VALUES ( #{userId}, #{bindUserId} )"
            , "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer save(MasterUserAgentBind masterUserAgentBind);

    @Delete({"<script>"
            ,"delete from master_user_agent_bind where user_id=#{userId} and bind_user_id=#{bindUserId}"
            ,"</script>"})
    Integer delete(MasterUserAgentBind masterUserAgentBind);

    @Select({"<script>"
            ,"select count(*) from master_user_agent_bind where user_id=#{userId} and bind_user_id=#{bindUserId}"
            ,"</script>"})
    Integer isBind(MasterUserAgentBind masterUserAgentBind);


    @Select({"<script>"
            ,"select * from master_user where id in (select  user_id from master_user_agent_bind where bind_user_id=#{userId})"
            ,"</script>"})
    List<MasterUser> queryByBindUserId(String userId);

    @Select({"<script>"
            ,"select * from master_user where id in (select  bind_user_id from master_user_agent_bind where user_id=#{userId})"
            ,"</script>"})
    List<MasterUser> queryByUserId(String userId);

}
