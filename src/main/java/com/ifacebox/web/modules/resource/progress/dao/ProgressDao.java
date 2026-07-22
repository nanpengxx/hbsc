package com.ifacebox.web.modules.resource.progress.dao;

import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import com.ifacebox.web.modules.resource.progress.model.Progress;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface ProgressDao {



    @Select({"<script>"
            , "SELECT * FROM speed_progress_list WHERE job_id = #{id}"
            , "</script>"})
    Progress findById(String id);


    @Insert({"<script>"
            , "INSERT INTO speed_progress_list"
            , "(job_id, progress,status,msg)"
            , "VALUES ( #{jobId}, #{progress},#{status},#{msg})"
            , "</script>"})
    Integer insert(Progress progress);

    @Update({"<script>"
            , "UPDATE speed_progress_list SET"
            , "progress = #{progress},msg = #{msg},status = #{status},update_time = now()"
            , " WHERE job_id = #{jobId}"
            , "</script>"})
    Integer update(Progress progress);












   @Select({"<script>"
           , "SELECT * FROM media_info_list"
           , "ORDER BY create_time DESC LIMIT #{offset}, #{limit}"
           , "</script>"})
    List<MediaInfo> query(MediaInfo mediaInfo);

    @Select({"<script>"
            , "SELECT * FROM media_info_list"
            , "ORDER BY create_time DESC"
            , "</script>"})
    List<MediaInfo> queryNode();

   @Select({"<script>"
           , "SELECT COUNT(*) FROM media_info_list"
           , "</script>"})
    Long total(MediaInfo mediaInfo);


  @Select({"<script>"
          , "SELECT * FROM media_info_list WHERE media_name = #{mediaName}"
          , "</script>"})
  MediaInfo queryByMediaName(String mediaName);

  @Select({"<script>"
          , "SELECT * FROM media_info_list WHERE media_id = #{mediaId}"
          , "</script>"})
  MediaInfo queryByMediaId(String mediaId);





  @Delete({"<script>"
          , "DELETE FROM media_info_list WHERE media_id = #{mediaId}"
          , "</script>"})
  Integer delete(String mediaId);

}


