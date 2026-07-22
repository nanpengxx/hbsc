package com.ifacebox.web.modules.invoice.dao;

import com.ifacebox.web.admin.master.model.MasterRole;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.modules.invoice.model.InvoiceApplyInfo;
import com.ifacebox.web.modules.invoice.model.InvoiceApplyInfoQuery;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * @Author : zyq
 * @Date: 2024-11-08
 */
@Mapper
public interface InvoiceApplyInfoDao {


    @Select({"<script>"
            , "select ai.*,mu.username,mu.type from invoice_apply_info  ai INNER JOIN master_user mu on ai.apply_user_id=mu.id"
            ,"<where>"
            ,"<if test='masterUser.type==1'> and ai.apply_user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==5'> and ai.audit_status=1</if>"
            ,"<if test='query.applyUsername != null and !query.applyUsername.isEmpty()'> and mu.username like concat('%',#{query.applyUsername},'%')</if>"
            ,"<if test='query.invoiceTitle != null and !query.invoiceTitle.isEmpty()'> and ai.invoice_title like concat('%',#{query.invoiceTitle},'%')</if>"
            ,"<if test='query.taxNumber != null and !query.taxNumber.isEmpty()'> and ai.tax_number like concat('%',#{query.taxNumber},'%')</if>"
            ,"<if test='query.auditStatus != null and !query.auditStatus.isEmpty()'> and ai.audit_status=#{query.auditStatus}</if>"
            ,"<if test='query.invoicingStatus != null and !query.invoicingStatus.isEmpty()'> and ai.invoicing_status=#{query.invoicingStatus}</if>"
            , "<if test='query.startTime != null and !query.startTime.isEmpty()'>and ai.create_time &gt;= #{query.startTime}</if>"
            , "<if test='query.endTime != null and !query.endTime.isEmpty()'>and ai.create_time &lt; #{query.endTime}</if>"
            ,"</where>"
            , "<if test='query.offset!=null and query.limit!=null'>"
            , " order by ai.create_time desc LIMIT #{query.offset}, #{query.limit}"
            , "</if>"
            , "</script>"})
    @Results({@Result(column = "username", property = "applyUsername")
            , @Result(column = "type", property = "userType")})
    List<InvoiceApplyInfo> query(MasterUser masterUser,InvoiceApplyInfoQuery query);

    @Select({"<script>"
            , "select count(*) from invoice_apply_info  ai INNER JOIN master_user mu on ai.apply_user_id=mu.id "
            ,"<where>"
            ,"<if test='masterUser.type==1'> and ai.apply_user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==5'> and ai.audit_status=1</if>"
            ,"<if test='query.applyUsername != null and !query.applyUsername.isEmpty()'> and mu.username like concat('%',#{query.applyUsername},'%')</if>"
            ,"<if test='query.invoiceTitle != null and !query.invoiceTitle.isEmpty()'> and ai.invoice_title like concat('%',#{query.invoiceTitle},'%')</if>"
            ,"<if test='query.taxNumber != null and !query.taxNumber.isEmpty()'> and ai.tax_number like concat('%',#{query.taxNumber},'%')</if>"
            ,"<if test='query.auditStatus != null and !query.auditStatus.isEmpty()'> and ai.audit_status=#{query.auditStatus}</if>"
            ,"<if test='query.invoicingStatus != null and !query.invoicingStatus.isEmpty()'> and ai.invoicing_status=#{query.invoicingStatus}</if>"
            , "<if test='query.startTime != null and !query.startTime.isEmpty()'>and ai.create_time &gt;= #{query.startTime}</if>"
            , "<if test='query.endTime != null and !query.endTime.isEmpty()'>and ai.create_time &lt; #{query.endTime}</if>"
            ,"</where>"
            , "</script>"})

    Long total(MasterUser masterUser,InvoiceApplyInfoQuery query);


    @Insert({"<script>"
            , "insert into invoice_apply_info(business_no,apply_user_id,apply_username,invoice_type,invoice_title,"
            , "tax_number,invoice_amount,contact_address,contact_phone,bank_name,bank_account,remarks,create_time)"
            , "values(#{businessNo},#{applyUserId},#{applyUsername},#{invoiceType},#{invoiceTitle},"
            , "#{taxNumber},#{invoiceAmount},#{contactAddress},#{contactPhone},#{bankName},#{bankAccount},#{remarks},now())"
            , "</script>"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    Integer save(InvoiceApplyInfo applyInfo);

    @Update({
            "<script>"
            , " update invoice_apply_info set apply_username=#{applyUsername},invoice_type=#{invoiceType},"
            , "invoice_title=#{invoiceTitle},tax_number=#{taxNumber},invoice_amount=#{invoiceAmount},contact_address=#{contactAddress},"
            , "contact_phone=#{contactPhone},bank_name=#{bankName},bank_account=#{bankAccount},remarks=#{remarks} where id=#{id}"
            , "</script>"
    })
    Integer edit(InvoiceApplyInfo applyInfo);

    @Update({
            "<script>"
            , " update invoice_apply_info set audit_status=#{auditStatus},audit_info=#{auditInfo} "
            , " where id=#{id}"
            , "</script>"
    })
    Integer auditEdit(InvoiceApplyInfo applyInfo);

    @Update({
            "<script>"
            , " update invoice_apply_info set invoicing_status=#{invoicingStatus}"
            , " where id=#{id}"
            , "</script>"
    })
    Integer invoicingStatusEdit(InvoiceApplyInfo applyInfo);

    @Delete({"<script>"
            , "DELETE FROM invoice_apply_info WHERE id = #{id}"
            , "</script>"})
    Integer delete(Integer id);

    @Select({"<script>"
            , "SELECT * FROM invoice_apply_info WHERE id = #{id} limit 1"
            , "</script>"})
    InvoiceApplyInfo queryById(Integer id);
}
