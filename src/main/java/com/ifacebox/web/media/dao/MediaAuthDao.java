package com.ifacebox.web.media.dao;

import com.ifacebox.web.admin.master.model.MasterRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface MediaAuthDao {


    @Delete({"<script>"
            , "DELETE FROM user_media_list WHERE user_id = #{userId}"
            , "</script>"})
    Integer delete(Integer userId);

    @Insert({"<script>"
            , "INSERT INTO user_media_list (user_id,media_id) VALUES ( #{userId}, #{mediaId} )"
            , "</script>"})
    Integer save(Integer userId,String mediaId);


    @Select({"<script>"
            , "select * from user_media_list where user_id = #{userId}"
            , "</script>"})
    List<MasterRole> find(Integer userId);
}
