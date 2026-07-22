package com.ifacebox.web.admin.master.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserBindQuery;
import com.ifacebox.web.admin.master.model.MasterUserQuery;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author znn
 */
@Mapper
@Component
public interface MasterUserDao {

    @Select({"<script>"
            , "SELECT * FROM master_user ORDER BY create_time DESC"
            , "</script>"})
    List<MasterUser> queryByAll();

    @Select({"<script>"
            , "SELECT m.*,d.department FROM master_user m left join master_user_department d  on m.department_id=d.id  "
            , "<where>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 and  masterUser.type!=10 '>  (m.id=#{masterUser.id} or m.create_user=#{masterUser.username} or find_in_set(m.id,#{ids}) ) </if>"
            ,"<if test='masterUser.type==4'> AND  type in (1,2,3,4,8,9,10,11,12)  </if>"
            ,"<if test='masterUser.type==10'> AND  type in (1,2,3,8,9,10,11,12)  </if>"
            ,"<if test='masterUser.type==11'> AND  type in (1,2,3,8,9,10,11,12)  </if>"
            ," AND type in (1,2,3,4,10,11,12) "
            , "<if test='masterUserQuery.name != null and !masterUserQuery.name.isEmpty()'>AND name like concat('%',#{masterUserQuery.name},'%')</if>"
            , "<if test='masterUserQuery.username != null and !masterUserQuery.username.isEmpty()'>AND username like concat('%',#{masterUserQuery.username},'%')</if>"
            , "<if test='masterUserQuery.company != null and !masterUserQuery.company.isEmpty()'>AND company like concat('%',#{masterUserQuery.company},'%')</if>"
            , "<if test='masterUserQuery.type != null and !masterUserQuery.type.isEmpty()'>AND type= #{masterUserQuery.type}</if>"
            , "<if test='masterUserQuery.createUser != null and !masterUserQuery.createUser.isEmpty()'>AND m.create_user like concat('%',#{masterUserQuery.createUser},'%')</if>"
            , "<if test='masterUserQuery.departmentId != null and !masterUserQuery.departmentId.isEmpty()'>AND m.department_id= #{masterUserQuery.departmentId}</if>"
            , "</where>"
            , "  LIMIT #{masterUserQuery.offset}, #{masterUserQuery.limit}"
            , "</script>"})
    List<MasterUser> query(MasterUserQuery masterUserQuery,MasterUser masterUser,String ids);

    @Select({"<script>"
            , "SELECT m.*,d.department FROM master_user m left join master_user_department d  on m.department_id=d.id  "
            , "<where>"
            ," and type in (3)"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 '> and   (m.id=#{masterUser.id} or m.create_user=#{masterUser.username} or find_in_set(m.id,#{ids}) ) </if>"
            , "<if test='masterUserQuery.name != null and !masterUserQuery.name.isEmpty()'>AND m.name like concat('%',#{masterUserQuery.name},'%')</if>"
            , "<if test='masterUserQuery.username != null and !masterUserQuery.username.isEmpty()'>AND m.username like concat('%',#{masterUserQuery.username},'%')</if>"
            , "<if test='masterUserQuery.company != null and !masterUserQuery.company.isEmpty()'>AND m.company like concat('%',#{masterUserQuery.company},'%')</if>"
            , "<if test='masterUserQuery.type != null and !masterUserQuery.type.isEmpty()'>AND m.type= #{masterUserQuery.type}</if>"
            , "<if test='masterUserQuery.createUser != null and !masterUserQuery.createUser.isEmpty()'>AND m.create_user= #{masterUserQuery.createUser}</if>"
            , "</where>"
            , "ORDER BY create_time DESC LIMIT #{masterUserQuery.offset}, #{masterUserQuery.limit}"
            , "</script>"})
    List<MasterUser> queryRate(MasterUserQuery masterUserQuery,MasterUser masterUser,String ids);

    @Select({"<script>"
            , "SELECT count(*) FROM master_user m left join master_user_department d  on m.department_id=d.id "
            , "<where>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 and  masterUser.type!=10'>  (m.id=#{masterUser.id} or m.create_user=#{masterUser.username} or find_in_set(m.id,#{ids})) </if>"
           //销售管理员
            ,"<if test='masterUser.type==4'> AND  type in (1,2,3,4,8,9,10,11,12)  </if>"
            //销售总监
            ,"<if test='masterUser.type==10'> AND  type in (1,2,3,8,9,10,11,12)  </if>"
            ,"<if test='masterUser.type==11'> AND  type in (1,2,3,8,9,10,11,12)  </if>"
            ," AND type in (1,2,3,4,10,11,12) "
            , "<if test='masterUserQuery.name != null and !masterUserQuery.name.isEmpty()'>AND name like concat('%',#{masterUserQuery.name},'%')</if>"
            , "<if test='masterUserQuery.username != null and !masterUserQuery.username.isEmpty()'>AND username like concat('%',#{masterUserQuery.username},'%')</if>"
            , "<if test='masterUserQuery.company != null and !masterUserQuery.company.isEmpty()'>AND company like concat('%',#{masterUserQuery.company},'%')</if>"
            , "<if test='masterUserQuery.type != null and !masterUserQuery.type.isEmpty()'>AND type= #{masterUserQuery.type}</if>"
            , "<if test='masterUserQuery.createUser != null and !masterUserQuery.createUser.isEmpty()'>AND m.create_user like concat('%',#{masterUserQuery.createUser},'%')</if>"
            , "<if test='masterUserQuery.departmentId != null and !masterUserQuery.departmentId.isEmpty()'>AND m.department_id= #{masterUserQuery.departmentId}</if>"
            , "</where>"
            , "</script>"})
    Long total(MasterUserQuery masterUserQuery,MasterUser masterUser,String ids);

    @Select({"<script>"
            , "SELECT COUNT(*) FROM master_user "
            , "<where>"
            ," and type in (3)"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 '> and   (id=#{masterUser.id} or create_user=#{masterUser.username} or find_in_set(id,#{ids}) ) </if>"
            , "<if test='masterUserQuery.name != null and !masterUserQuery.name.isEmpty()'>AND m.name like concat('%',#{masterUserQuery.name},'%')</if>"
            , "<if test='masterUserQuery.username != null and !masterUserQuery.username.isEmpty()'>AND m.username like concat('%',#{masterUserQuery.username},'%')</if>"
            , "<if test='masterUserQuery.company != null and !masterUserQuery.company.isEmpty()'>AND company like concat('%',#{masterUserQuery.company},'%')</if>"
            , "<if test='masterUserQuery.type != null and !masterUserQuery.type.isEmpty()'>AND type= #{masterUserQuery.type}</if>"
            , "<if test='masterUserQuery.createUser != null and !masterUserQuery.createUser.isEmpty()'>AND create_user= #{masterUserQuery.createUser}</if>"
            , "</where>"
            , "</script>"})
    Long totalRate(MasterUserQuery masterUserQuery,MasterUser masterUser,String ids);

    @Select({"<script>"
            , "SELECT * FROM master_user WHERE id = #{id}"
            , "</script>"})
    MasterUser queryById(Integer id);

    @Select({"<script>"
            , "SELECT * FROM master_user WHERE username = #{username} AND password = #{password}"
            , "</script>"})
    MasterUser queryByUsernameAndPassword(String username, String password);

    @Select({"<script>"
            , "SELECT * FROM master_user WHERE username = #{username}"
            , "</script>"})
    MasterUser queryByUsername(String username);

    @Select({"<script>"
            , "SELECT * FROM master_user WHERE create_user = #{username}"
            , "</script>"})
    List<MasterUser> queryListByUsername(String username);

    @Select({"<script>"
            , "SELECT count(1) FROM master_user WHERE create_user = #{username}"
            , "</script>"})
    Long countByUsername(String username);

    @Select({"<script>"
            , "SELECT * FROM master_user WHERE mobile = #{mobile} AND password = #{password}"
            , "</script>"})
    MasterUser queryByMobileAndPassword(String mobile, String password);

    @Select({"<script>"
            , "SELECT * FROM master_user WHERE mobile = #{mobile}"
            , "</script>"})
    MasterUser queryByMobile(String mobile);

    @Select({"<script>"
            , "SELECT * FROM master_user WHERE email = #{email} AND password = #{password}"
            , "</script>"})
    MasterUser queryByEmailAndPassword(String email, String password);

    @Select({"<script>"
            , "SELECT * FROM master_user WHERE email = #{email}"
            , "</script>"})
    MasterUser queryByEmail(String email);

    @Insert({"<script>"
            , "INSERT INTO master_user"
            , "( name, username, password, mobile, email, attr_id, status_id, create_user,type,company,department_id)"
            , "VALUES ( #{name}, #{username}, #{password}, #{mobile}, #{email}, #{attrId}, #{statusId}, #{createUser},#{type},#{company},#{departmentId})"
            , "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer save(MasterUser masterUser);

    @Update({"<script>"
            , "UPDATE master_user SET"
            , "name = #{name}, username = #{username}, mobile = #{mobile}, email = #{email}"
            , ", attr_id = #{attrId}, status_id = #{statusId}, update_user = #{updateUser},type=#{type},company=#{company},department_id=#{departmentId}"
            ,",update_time = now()"
            , " WHERE id = #{id}"
            , "</script>"})
    Integer edit(MasterUser masterUser);

    @Update({"<script>"
            , "UPDATE master_user SET"
            ," commission_rate=#{commissionRate},verify_id=#{verifyId},update_time = now()"
            , " WHERE id = #{id}"
            , "</script>"})
    Integer updateRate(MasterUser masterUser);

    @Update({"<script>"
            , "UPDATE master_user SET"
            ," verify_id=#{verifyId},verify_reason=#{verifyReason},update_time = now()"
            , " WHERE id = #{id}"
            , "</script>"})
    Integer updateVerify(MasterUser masterUser);

    @Update({"<script>"
            , "UPDATE master_user SET login_ip = #{loginIp}, login_time = now() WHERE id = #{id}"
            , "</script>"})
    Integer editLogin(MasterUser masterUser);

    @Update({"<script>"
            , "UPDATE master_user SET password = #{password} WHERE id = #{id}"
            , "</script>"})
    Integer editPassword(MasterUser masterUser);

    @Delete({"<script>"
            , "DELETE FROM master_user WHERE id = #{id}"
            , "</script>"})
    Integer delete(Integer id);

    @Select({"<script>"
            , "SELECT * FROM master_user where create_user=#{createUser}"
            , "</script>"})
    List<MasterUser> queryByCreateUserName(String createUser);


    @Select({"<script>"
            , "SELECT * FROM master_user "
            , "<where>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 '> and  (id=#{masterUser.id} or create_user=#{masterUser.username} or find_in_set(id,#{ids}) ) </if>"
            ," AND type in (5,6,7,8,9) "
            , "<if test='masterUserQuery.name != null and !masterUserQuery.name.isEmpty()'>AND name like concat('%',#{masterUserQuery.name},'%')</if>"
            , "<if test='masterUserQuery.username != null and !masterUserQuery.username.isEmpty()'>AND username like concat('%',#{masterUserQuery.username},'%')</if>"
            , "<if test='masterUserQuery.company != null and !masterUserQuery.company.isEmpty()'>AND company like concat('%',#{masterUserQuery.company},'%')</if>"
            , "<if test='masterUserQuery.type != null and !masterUserQuery.type.isEmpty()'>AND type= #{masterUserQuery.type}</if>"
            , "<if test='masterUserQuery.createUser != null and !masterUserQuery.createUser.isEmpty()'>AND create_user like concat('%',#{masterUserQuery.createUser},'%')</if>"
            , "</where>"
            , "  LIMIT #{masterUserQuery.offset}, #{masterUserQuery.limit}"
            , "</script>"})
    List<MasterUser> sysQuery(MasterUserQuery masterUserQuery,MasterUser masterUser,String ids);


    @Select({"<script>"
            , "SELECT COUNT(*) FROM master_user"
            , "<where>"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 '> and   (id=#{masterUser.id} or create_user=#{masterUser.username} or find_in_set(id,#{ids})) </if>"
            ," AND type in (5,6,7,8,9) "
            , "<if test='masterUserQuery.name != null and !masterUserQuery.name.isEmpty()'>AND name like concat('%',#{masterUserQuery.name},'%')</if>"
            , "<if test='masterUserQuery.username != null and !masterUserQuery.username.isEmpty()'>AND username like concat('%',#{masterUserQuery.username},'%')</if>"
            , "<if test='masterUserQuery.company != null and !masterUserQuery.company.isEmpty()'>AND company like concat('%',#{masterUserQuery.company},'%')</if>"
            , "<if test='masterUserQuery.type != null and !masterUserQuery.type.isEmpty()'>AND type= #{masterUserQuery.type}</if>"
            , "<if test='masterUserQuery.createUser != null and !masterUserQuery.createUser.isEmpty()'>AND create_user like concat('%',#{masterUserQuery.createUser},'%')</if>"
            , "</where>"
            , "</script>"})
    Long sysTotal(MasterUserQuery masterUserQuery,MasterUser masterUser,String ids);

    @Select({"<script>"
            , "SELECT COUNT(*) FROM master_user"
            , "<where>"
//            ," AND type in (5,6,7,8,9) "
            , "<if test='name != null and !name.isEmpty()'>AND name like concat('%',#{name},'%')</if>"
            , "<if test='username != null and !username.isEmpty()'>AND username like concat('%',#{username},'%')</if>"
            , "<if test='company != null and !company.isEmpty()'>AND company like concat('%',#{company},'%')</if>"
            , "<if test='type != null and !type.isEmpty()'>AND type= #{type}</if>"
            , "<if test='createUser != null and !createUser.isEmpty()'>AND create_user like concat('%',#{createUser},'%')</if>"
            , "</where>"
            , "</script>"})
    Long allSysTotal(MasterUserQuery masterUserQuery);

    @Select({"<script>"
            , "SELECT * FROM master_user "
            , "<where>"
//            ," AND type in (5,6,7,8,9) "
            , "<if test='name != null and !name.isEmpty()'>AND name like concat('%',#{masterUserQuery.name},'%')</if>"
            , "<if test='username != null and !username.isEmpty()'>AND username like concat('%',#{username},'%')</if>"
            , "<if test='company != null and !company.isEmpty()'>AND company like concat('%',#{company},'%')</if>"
            , "<if test='type != null and !type.isEmpty()'>AND type= #{masterUserQuery.type}</if>"
            , "<if test='createUser != null and !createUser.isEmpty()'>AND create_user like concat('%',#{createUser},'%')</if>"
            , "</where>"
            , "  LIMIT #{offset}, #{limit}"
            , "</script>"})
    List<MasterUser> allSysQuery(MasterUserQuery masterUserQuery);
    /**
     * 渠道代理查询
     * @param masterUserBindQuery
     * @return
     */
    @Select({"<script>"
            ,"select * from master_user "
            ,"<where>"
            ," AND type=#{type}"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 '> and  (id=#{masterUser.id} or create_user=#{masterUser.username} or find_in_set(id,#{ids}) ) </if>"
            ,"<if test='masterUserBindQuery.userId != null and !masterUserBindQuery.userId.isEmpty()'>AND  id in (select user_id from master_user_agent_bind where bind_user_id=#{masterUserBindQuery.userId}) </if>"
            ,"<if test='masterUserBindQuery.name!=null and !masterUserBindQuery.name.isEmpty()'> and name like concat('%',#{masterUserBindQuery.name},'%')</if>"
            ,"<if test='masterUserBindQuery.username!=null and !masterUserBindQuery.username.isEmpty()'> and username like concat('%',#{masterUserBindQuery.username},'%')</if>"
            ,"</where>"
            , "  LIMIT #{masterUserBindQuery.offset}, #{masterUserBindQuery.limit}"
            ,"</script>"})
    List<MasterUser> queryByType(MasterUser masterUser,MasterUserBindQuery masterUserBindQuery,String type,String ids);

    /**
     * 渠道代理查询
     * @param masterUserBindQuery
     * @return
     */
    @Select({"<script>"
            ,"select count(*) from master_user  "
            ,"<where>"
            ," AND type=#{type}"
            ,"<if test='masterUser.attrId!=1 and masterUser.type!=4 '> and  (id=#{masterUser.id} or create_user=#{masterUser.username} or find_in_set(id,#{ids}) ) </if>"
            ,"<if test='masterUserBindQuery.userId != null and !masterUserBindQuery.userId.isEmpty()'> AND  id in (select user_id from master_user_agent_bind where bind_user_id=#{masterUserBindQuery.userId}) </if>"
            ,"<if test='masterUserBindQuery.name!=null and !masterUserBindQuery.name.isEmpty()'> and name like concat('%',#{masterUserBindQuery.name},'%')</if>"
            ,"<if test='masterUserBindQuery.username!=null and !masterUserBindQuery.username.isEmpty()'> and username like concat('%',#{masterUserBindQuery.username},'%')</if>"
            ,"</where>"
            ,"</script>"})
    Long totalByType(MasterUser masterUser,MasterUserBindQuery masterUserBindQuery, String type,String ids);


    @Update({"<script>"
            ,"update master_user set department_id=#{departmentId} where find_in_set(id,#{ids})"
            ,"</script>"})
    Integer updateDepartmentIdByUserIds(String departmentId,String ids);


}
