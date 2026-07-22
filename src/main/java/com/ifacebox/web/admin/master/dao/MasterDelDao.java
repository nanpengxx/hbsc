package com.ifacebox.web.admin.master.dao;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Component;

@Mapper
@Component
public interface MasterDelDao {

    @Delete({"<script>"
            , "DELETE FROM finance_info WHERE user_id = #{id}"
            , "</script>"})
    Integer deleteFinanceInfo(Integer id);

    @Delete({"<script>"
            , "DELETE FROM finance_recharge_detail WHERE user_id = #{id}"
            , "</script>"})
    Integer deleteFinanceRechargeDetail(Integer id);

    @Delete({"<script>"
            , "DELETE FROM finance_recharge_info WHERE user_id = #{id}"
            , "</script>"})
    Integer deleteFinanceRechargeInfo(Integer id);


    @Delete({"<script>"
            , "DELETE FROM industry_apply_list WHERE user_id = #{id}"
            , "</script>"})
    Integer deleteIndustryApply(Integer id);

    @Delete({"<script>"
            , "DELETE FROM master_recommend WHERE username = #{username}"
            , "</script>"})
    Integer deleteMasterRecommend(String username);

    @Delete({"<script>"
            , "DELETE FROM material_info_list WHERE create_user = #{id}"
            , "</script>"})
    Integer deleteMaterial(Integer id);


    @Delete({"<script>"
            , "DELETE FROM order_info_list WHERE create_user = #{username}"
            , "</script>"})
    Integer deleteOrderInfoList(String username);

    @Delete({"<script>"
            , "DELETE FROM weixin_bind_list WHERE user_id = #{id}"
            , "</script>"})
    Integer deleteWeixinBind(Integer id);

    @Update({"<script>"
            , "update master_user set create_user = '系统' WHERE create_user = #{userName}"
            , "</script>"})
    Integer deleteCreateInfo(String userName);

    @Delete({"<script>"
            , "DELETE FROM weixin_bind_list WHERE user_id = #{id}"
            , "</script>"})
    Integer deleteWxBind(Integer id);
}
