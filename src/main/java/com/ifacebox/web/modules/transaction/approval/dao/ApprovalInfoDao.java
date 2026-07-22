package com.ifacebox.web.modules.transaction.approval.dao;

import com.ifacebox.web.modules.transaction.approval.model.ApprovalInfo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface ApprovalInfoDao {

    @Insert({"<script>"
            , "INSERT INTO approval_info_list"
            , "(approval_id,approval_title,approval_type,approval_content,annex_path,order_id,order_name,create_user,create_time,cc_personnel_str,ex_personnel_str,afoot_user)"
            , "VALUES ( #{approvalId},#{approvalTitle}, #{approvalType},#{approvalContent},#{annexPath},#{orderId},#{orderName},#{createUser},now(),#{ccPersonnelStr},#{exPersonnelStr},#{afootUser})"
            , "</script>"})
    Integer save(ApprovalInfo approvalInfo);

    @Select({"<script>"
            , "SELECT * FROM approval_info_list "
            , "<where>"
            , "<if test='createUser != null and !createUser.isEmpty() '>AND create_user = #{createUser}</if>"
            , "<if test='ccPersonnelStr != null and !ccPersonnelStr.isEmpty()'>AND cc_personnel_str like \"%\"#{ccPersonnelStr}\"%\"</if>"
            , "<if test='afootUser != null and !afootUser.isEmpty()'>AND afoot_user like \"%\"#{afootUser}\"%\"</if>"
            , "<if test='involvedUser != null and !involvedUser.isEmpty()'>AND (adopt_user like \"%\"#{involvedUser}\"%\" or reject_user = #{involvedUser})</if>"
            , "<if test='approvalTitle != null and !approvalTitle.isEmpty()'>AND approval_title like \"%\"#{approvalTitle}\"%\"</if>"
            , "<if test='approvalType != null and !approvalType.isEmpty()'>AND approval_type = #{approvalType}</if>"
            , "<if test='approvalStatus != null '>AND approval_status = #{approvalStatus}</if>"
            , "</where>"
            , "ORDER BY create_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<ApprovalInfo> query(ApprovalInfo approvalInfo);

    @Select({"<script>"
            , "SELECT COUNT(*) FROM approval_info_list"
            , "<where>"
            , "<if test='createUser != null and !createUser.isEmpty() '>AND create_user = #{createUser}</if>"
            , "<if test='ccPersonnelStr != null and !ccPersonnelStr.isEmpty()'>AND cc_personnel_str like \"%\"#{ccPersonnelStr}\"%\"</if>"
            , "<if test='afootUser != null and !afootUser.isEmpty()'>AND afoot_user like \"%\"#{afootUser}\"%\"</if>"
            , "<if test='involvedUser != null and !involvedUser.isEmpty()'>AND (adopt_user like \"%\"#{involvedUser}\"%\" or reject_user = #{involvedUser})</if>"
            , "<if test='approvalType != null and !approvalType.isEmpty()'>AND approval_type = #{approvalType}</if>"
            , "<if test='approvalTitle != null and !approvalTitle.isEmpty()'>AND approval_title like \"%\"#{approvalTitle}\"%\"</if>"
            , "<if test='approvalStatus != null '>AND approval_status = #{approvalStatus}</if>"
            , "</where>"
            , "</script>"})
    Long total(ApprovalInfo approvalInfo);

    @Select({"<script>"
            , "SELECT * FROM approval_info_list where approval_id = #{approvalId}"
            , "</script>"})
    ApprovalInfo queryById(String approvalId);


    @Update({"<script>"
            , "UPDATE approval_info_list SET"
            , "approval_status = #{approvalStatus}"
            , " WHERE approval_id = #{approvalId}"
            , "</script>"})
    Integer updateStatus(String approvalId,Integer approvalStatus);

    @Update({"<script>"
            , "UPDATE approval_info_list SET"
            , "adopt_user = #{adoptUser},adopt_msg = #{adoptMsg},adopt_time = #{adoptTime},ex_personnel_str = #{exPersonnelStr},afoot_user = #{afootUser}"
            , " WHERE approval_id = #{approvalId}"
            , "</script>"})
    Integer updateAdopt(ApprovalInfo approvalInfo);

    @Update({"<script>"
            , "UPDATE approval_info_list SET"
            , "reject_user = #{rejectUser},reject_msg = #{rejectMsg},reject_time = #{rejectTime},afoot_user = #{afootUser}"
            , " WHERE approval_id = #{approvalId}"
            , "</script>"})
    Integer updateReject(ApprovalInfo approvalInfo);
}
