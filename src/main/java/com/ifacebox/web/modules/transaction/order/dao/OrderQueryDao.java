package com.ifacebox.web.modules.transaction.order.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserQuery;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface OrderQueryDao {
    Long queryTotal(MasterUser masterUser, OrderInfo orderInfo);
    List<OrderInfo> queryList(MasterUser masterUser, OrderInfo orderInfo);

    @Select({"<script>"
            , "SELECT * FROM master_user where create_user=#{userName}"
            , "</script>"})
    List<MasterUser> queryUserList(String userName);

    @Select({"<script>"
            , "select (select username from master_user where id = a.user_id)as user_name from master_user_agent_bind a join master_user b on a.bind_user_id = b.id and b.username = #{userName}"
            , "</script>"})
    List<MasterUser> queryBindUserList(String username);
}
