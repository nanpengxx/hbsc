package com.ifacebox.web.modules.resource.media.dao;

import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface MediaResourceDao {

   @Select({"<script>"
           , "SELECT a.* FROM media_info_list a "
           ,"<where>"
           ,"<if test='mediaName!=null and !mediaName.isEmpty()'> and media_name like concat('%',#{mediaName},'%') </if>"
           ,"</where>"
           , "ORDER BY create_time DESC LIMIT #{offset}, #{limit}"
           , "</script>"})
    List<MediaInfo> query(MediaInfo mediaInfo);

    @Select({"<script>"
            , "SELECT COUNT(*) FROM media_info_list a "
            ,"<where>"
            ,"<if test='mediaName!=null and !mediaName.isEmpty()'> and media_name like concat('%',#{mediaName},'%') </if>"
            ,"</where>"
            , "</script>"})
    Long total(MediaInfo mediaInfo);

    @Select({"<script>"
            , "SELECT a.* FROM media_info_list a join user_media_list b on a.media_id = b.media_id"
            ,"<where>"
            ,"<if test='userId!=null and !userId.isEmpty()' > and b.user_id = #{userId} </if>"
            ,"<if test='mediaName!=null and !mediaName.isEmpty()'> and media_name like concat('%',#{mediaName},'%') </if>"
            ,"</where>"
            , "ORDER BY create_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<MediaInfo> queryByUser(MediaInfo mediaInfo);

    @Select({"<script>"
            , "SELECT COUNT(*) FROM media_info_list a join user_media_list b on a.media_id = b.media_id"
            ,"<where>"
            ,"<if test='userId!=null and !userId.isEmpty()' > and b.user_id = #{userId} </if>"
            ,"<if test='mediaName!=null and !mediaName.isEmpty()'> and media_name like concat('%',#{mediaName},'%') </if>"
            ,"</where>"
            , "</script>"})
    Long totalByUser(MediaInfo mediaInfo);

    @Select({"<script>"
            , "SELECT * FROM media_info_list"
            , "ORDER BY create_time DESC"
            , "</script>"})
    List<MediaInfo> queryNode();

  @Select({"<script>"
          , "SELECT * FROM media_info_list WHERE media_name = #{mediaName}"
          , "</script>"})
  MediaInfo queryByMediaName(String mediaName);

  @Select({"<script>"
          , "SELECT * FROM media_info_list WHERE media_id = #{mediaId}"
          , "</script>"})
  MediaInfo queryByMediaId(String mediaId);

  @Insert({"<script>"
          , "INSERT INTO media_info_list"
          , "(media_id, media_name,describes)"
          , "VALUES ( #{mediaId}, #{mediaName},#{describes})"
          , "</script>"})
  Integer save(MediaInfo mediaInfo);

  @Update({"<script>"
          , "UPDATE media_info_list SET"
          , "media_name = #{mediaName},describes = #{describes},update_time = now()"
          , " WHERE media_id = #{mediaId}"
          , "</script>"})
  Integer edit(MediaInfo mediaInfo);

  @Delete({"<script>"
          , "DELETE FROM media_info_list WHERE media_id = #{mediaId}"
          , "</script>"})
  Integer delete(String mediaId);

    @Select({"<script>"
            , "SELECT * FROM media_info_list a join user_media_list b on a.media_id = b.media_id where b.user_id = #{userId}"
            , "ORDER BY a.create_time DESC"
            , "</script>"})
    List<MediaInfo> queryBindNode(Integer userId);

}


