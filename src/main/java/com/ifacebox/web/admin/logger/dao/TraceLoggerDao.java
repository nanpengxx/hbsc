package com.ifacebox.web.admin.logger.dao;

import com.ifacebox.web.admin.logger.model.TraceLogger;
import com.ifacebox.web.admin.logger.model.TraceLoggerQuery;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author znn
 */
@Mapper
@Component
public interface TraceLoggerDao {

    @Select({"<script>"
            , "SELECT * FROM trace_logger"
            , "<where>"
            , "<if test='startTime != null and !startTime.isEmpty()'>AND create_time &gt;= #{startTime}</if>"
            , "<if test='endTime != null and !endTime.isEmpty()'>AND create_time &lt;= #{endTime}</if>"
            , "<if test='ip != null and !ip.isEmpty()'>AND ip like concat('%',#{ip},'%')</if>"
            , "<if test='os != null and !os.isEmpty()'>AND os like concat('%',#{os},'%') </if>"
            ,"<if test='message!=null and !message.isEmpty()'> AND message like concat('%',#{message},'%') </if>"
            , "</where>"
            , "ORDER BY create_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<TraceLogger> query(TraceLoggerQuery traceLoggerQuery);

    @Select({"<script>"
            , "SELECT COUNT(*) FROM trace_logger"
            , "<where>"
            , "<if test='startTime != null and !startTime.isEmpty()'>AND create_time &gt;= #{startTime}</if>"
            , "<if test='endTime != null and !endTime.isEmpty()'>AND create_time &lt;= #{endTime}</if>"
            , "<if test='ip != null and !ip.isEmpty()'>AND ip like concat('%',#{ip},'%')</if>"
            , "<if test='os != null and !os.isEmpty()'>AND os like concat('%',#{os},'%') </if>"
            ,"<if test='message!=null and !message.isEmpty()'> AND message like concat('%',#{message},'%') </if>"
            , "</where>"
            , "</script>"})
    Long total(TraceLoggerQuery traceLoggerQuery);

    @Insert({"<script>"
            , "INSERT INTO trace_logger"
            , "( user_id, ip,os, browser, user_agent, message, cost_millis )"
            , "VALUES ( #{userId}, #{ip}, #{os}, #{browser}, #{userAgent}, #{message}, #{costMillis} )"
            , "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer save(TraceLogger traceLogger);

    @Delete({"<script>"
            , "DELETE FROM trace_logger WHERE id = #{id}"
            , "</script>"})
    Integer delete(Integer id);
}
