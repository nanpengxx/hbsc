package com.ifacebox.web.yitou.master.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.wexinpay.model.WxUserInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

@Mapper
@Component
    public interface MasterDao {
    @Insert({"<script>"
            , "INSERT INTO master_user"
            , "(name, username, password, mobile, email, attr_id, status_id, create_user,type,company)"
            , "VALUES ( #{username}, #{username}, #{password}, #{mobile}, #{email}, #{attrId}, #{statusId}, #{createUser},#{type},#{company})"
            , "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer save(MasterUser masterUser);

    @Select({"<script>"
            , "select * from master_recommend where recommend_code = #{code}"
            , "</script>"})
    MasterUser getRecommendModel(String code);

    @Select({"<script>"
            , "select * from master_recommend where username = #{userName}"
            , "</script>"})
    MasterUser getRecommendModelByName(String userName);

    @Insert({"<script>"
            , "INSERT INTO master_recommend"
            , "(recommend_code, username)"
            , "VALUES ( #{recommend}, #{username})"
            , "</script>"})
    Integer addRecommendCode(String recommend,String username);


    @Insert({"<script>"
            , "INSERT INTO weixin_bind_list"
            , "(user_id, openid,nickname,sex,province,city,country,headimgurl,create_time)"
            , "VALUES ( #{userId},#{openid},#{nickname},#{sex},#{province},#{city},#{country},#{headimgurl},now())"
            , "</script>"})
    Integer bindWx(WxUserInfo wxUserInfo);

    @Select({"<script>"
            , "select * from weixin_bind_list where user_id = #{user_id} limit 0,1"
            , "</script>"})
    WxUserInfo getWxBindUser(Integer user_id);

    @Delete({"<script>"
            , "delete from  weixin_bind_list where user_id = #{user_id}"
            , "</script>"})
    Integer delBind(Integer userId);

    @Select({"<script>"
            , "select * from weixin_bind_list where openid = #{openId} limit 0,1"
            , "</script>"})
    WxUserInfo getBindInfoByOppeId(String openId);
}
