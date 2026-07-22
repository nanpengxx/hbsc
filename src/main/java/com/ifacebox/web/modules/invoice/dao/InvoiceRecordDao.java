package com.ifacebox.web.modules.invoice.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.invoice.model.InvoiceApplyInfoQuery;
import com.ifacebox.web.modules.invoice.model.InvoiceRecordExcelInfo;
import com.ifacebox.web.modules.invoice.model.InvoiceRecordInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * @Author : zyq
 * @Date: 2024-11-11
 */
@Mapper
public interface InvoiceRecordDao {

    @Select({"<script>"
            , "select a.*,r.id as record_id,r.bill_path,r.actual_amount,r.create_time as record_create_time,mu.username,mu.type  "
            ," from invoice_record_info r "
            ," JOIN invoice_apply_info a on r.apply_id=a.id "
            ," JOIN master_user mu on a.apply_user_id=mu.id"
            ,"<where>"
            ,"<if test='masterUser.type==1'> and a.apply_user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==5'> and a.audit_status=1</if>"
            ,"<if test='query.applyUsername != null and !query.applyUsername.isEmpty()'> and mu.username like concat('%',#{query.applyUsername},'%')</if>"
            ,"<if test='query.invoiceTitle != null and !query.invoiceTitle.isEmpty()'> and a.invoice_title like concat('%',#{query.invoiceTitle},'%')</if>"
            ,"<if test='query.taxNumber != null and !query.taxNumber.isEmpty()'> and a.tax_number like concat('%',#{query.taxNumber},'%')</if>"
            ,"<if test='query.auditStatus != null and !query.auditStatus.isEmpty()'> and a.audit_status=#{query.auditStatus}</if>"
            ,"<if test='query.invoicingStatus != null and !query.invoicingStatus.isEmpty()'> and a.invoicing_status=#{query.invoicingStatus}</if>"
            , "<if test='query.startTime != null and !query.startTime.isEmpty()'>and a.create_time &gt;= #{query.startTime}</if>"
            , "<if test='query.endTime != null and !query.endTime.isEmpty()'>and a.create_time &lt; #{query.endTime}</if>"
            ,"</where>"
            , "<if test='query.offset!=null and query.limit!=null'>"
            , " order by a.create_time desc LIMIT #{query.offset}, #{query.limit}"
            , "</if>"
            , "</script>"})
    @Results({@Result(column = "username", property = "applyUsername")
            , @Result(column = "type", property = "userType")})
    List<InvoiceRecordInfo> query(MasterUser masterUser,InvoiceApplyInfoQuery query);

    @Select({"<script>"
            , "select * from invoice_record_info"
            , "<where>"
            , "<if test='applyId!=null and !applyId.isEmpty()'> and apply_id=#{applyId} </if>"
            , "</where>"
            , "<if test='offset!=null and limit!=null'>"
            , "LIMIT #{offset}, #{limit}"
            , "</if>"
            , "</script>"})
    @Results({@Result(column = "username", property = "applyUsername")})
    List<InvoiceRecordInfo> queryRecordInfo(InvoiceApplyInfoQuery invoiceApplyInfoQuery);

    @Select({"<script>"
            , "select count(*) from  invoice_record_info r "
            ," JOIN invoice_apply_info a on r.apply_id=a.id "
            ," JOIN master_user mu on a.apply_user_id=mu.id"
            ,"<where>"
            ,"<if test='masterUser.type==1'> and a.apply_user_id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==5'> and a.audit_status=1</if>"
            ,"<if test='query.applyUsername != null and !query.applyUsername.isEmpty()'> and mu.username like concat('%',#{query.applyUsername},'%')</if>"
            ,"<if test='query.invoiceTitle != null and !query.invoiceTitle.isEmpty()'> and a.invoice_title like concat('%',#{query.invoiceTitle},'%')</if>"
            ,"<if test='query.taxNumber != null and !query.taxNumber.isEmpty()'> and a.tax_number like concat('%',#{query.taxNumber},'%')</if>"
            ,"<if test='query.auditStatus != null and !query.auditStatus.isEmpty()'> and a.audit_status=#{query.auditStatus}</if>"
            ,"<if test='query.invoicingStatus != null and !query.invoicingStatus.isEmpty()'> and a.invoicing_status=#{query.invoicingStatus}</if>"
            , "<if test='query.startTime != null and !query.startTime.isEmpty()'>and a.create_time &gt;= #{query.startTime}</if>"
            , "<if test='query.endTime != null and !query.endTime.isEmpty()'>and a.create_time &lt; #{query.endTime}</if>"
            ,"</where>"
            , "</script>"})
    Long total(MasterUser masterUser,InvoiceApplyInfoQuery query);

    @Select({"<script>"
            , "select count(*) from invoice_record_info"
            , "<where>"
            , "<if test='applyId!=null and !applyId.isEmpty()'> and apply_id=#{applyId} </if>"
            , "</where>"
            , "</script>"})
    Long totalRecordInfo(InvoiceApplyInfoQuery invoiceApplyInfoQuery);


    @Select({"<script>"
            , "select apply_id,sum(actual_amount) as invoicedAmount,count(*) as invoiceNumber  from invoice_record_info where apply_id=#{applyId} group by apply_id"
            , "</script>"})
    InvoiceRecordInfo queryGroupByAppId(Integer applyId);

    @Insert({"<script>"
            , "insert into invoice_record_info(apply_id,actual_amount,bill_path,create_time)"
            , "values(#{applyId},#{actualAmount},#{billPath},now())"
            , "</script>"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    Integer save(InvoiceRecordInfo recordInfo);

    @Insert({"<script>"
            , "update  invoice_record_info set actual_amount=#{actualAmount}"
            , " where id=#{id}"
            , "</script>"
    })
    Integer edit(InvoiceRecordInfo recordInfo);

    @Delete({"<script>"
            , "DELETE FROM invoice_record_info WHERE id = #{id}"
            , "</script>"})
    Integer delete(Integer id);

    @Select({"<script>"
            , "SELECT * FROM invoice_record_info WHERE id = #{id} limit 1"
            , "</script>"})
    InvoiceRecordInfo queryById(Integer id);

    @Select({"<script>"
            , "select count(*) from invoice_record_info where apply_id=#{applyId}"
            , "</script>"})
    Long queryByApplyId(Integer applyId);

    @Select({"<script>"
            , "select *   from invoice_record_info where apply_id=#{applyId}"
            , "</script>"})
    List<InvoiceRecordExcelInfo> queryListByApplyId(Integer applyId);


}
