package com.ifacebox.web.modules.transaction.material.dao;

import com.ifacebox.web.modules.transaction.material.model.MaterialInfo;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface MaterialWebDao {

    @Insert({"<script>"
            , "INSERT INTO material_info_list"
            , "(material_name, material_md5,material_url,width,height,material_type,material_size,describes,create_user)"
            , "VALUES ( #{materialName}, #{materialMd5},#{materialUrl},#{width},#{height},#{materialType},#{materialSize},#{describes},#{createUser})"
            , "</script>"})
    Integer save(MaterialInfo materialInfo);

    @Select({"<script>"
            , "SELECT a.* FROM material_info_list a left join master_user b on a.create_user = b.id "
            , "<where>"
            , "<if test='examineStatus != null '>AND a.examine_status = #{examineStatus}</if>"
            , "<if test='createUser != null '>AND a.create_user = #{createUser}</if>"
            , "<if test='materialName != null and !materialName.isEmpty()'>AND a.material_name like \"%\"#{materialName}\"%\"</if>"
            , "<if test='materialType != null '>AND a.material_type = #{materialType}</if>"
            , "</where>"
            , "ORDER BY create_time DESC LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<MaterialInfo> query(MaterialInfo materialInfo);

    @Select({"<script>"
            , "SELECT COUNT(*) FROM material_info_list"
            , "<where>"
            , "<if test='examineStatus != null '>AND examine_status = #{examineStatus}</if>"
            , "<if test='createUser != null '>AND create_user = #{createUser}</if>"
            , "<if test='materialName != null and !materialName.isEmpty()'> AND material_name like \"%\"#{materialName}\"%\"</if>"
            , "<if test='materialType != null '>AND material_type = #{materialType}</if>"
            , "</where>"
            , "</script>"})
    Long total(MaterialInfo materialInfo);

    @Delete({"<script>"
            , "DELETE FROM material_info_list WHERE id = #{id}"
            , "</script>"})
    Integer delete(Integer id);

    @Select({"<script>"
            , "SELECT * FROM material_info_list where id = #{id}"
            , "</script>"})
    MaterialInfo queryById(Integer id);

    @Update({"<script>"
            , "UPDATE material_info_list SET"
            , "examine_status = #{examineStatus},examine_msg = #{examineMsg},examine_user=#{examineUser}"
            , " WHERE id = #{id}"
            , "</script>"})
    Integer examine(MaterialInfo materialInfo);
    
    @Update({"<script>"
            , "UPDATE material_info_list SET"
            , "material_md5 = #{materialMd5},material_url = #{materialUrl},material_type=#{materialType},material_size=#{materialSize}"
            , " WHERE id = #{id}"
            , "</script>"})
    Integer updateCreative(MaterialInfo materialInfo);
}
