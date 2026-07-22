package com.ifacebox.web.modules.finance.model;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.ifacebox.web.modules.finance.convert.TypeConverter;

/**
 * 充值明细
 */

@HeadRowHeight(20)
public class FinanceRechargeDetailInfo {

    @ExcelIgnore
    private Integer id;
    //用户id
    @ExcelIgnore
    private String userId;
    //充值类型 1-充值；2-退款
    @ExcelProperty(value="交易类型",index = 3,converter = TypeConverter.class)
    @ColumnWidth(16)
    private String type;
    //用户名称
    @ExcelProperty(value="用户名称",index = 0)
    @ColumnWidth(16)
    private String userName;

    @ExcelIgnore
    private String rechargeAmount;


    //充值金额
    //用户名称
    @ExcelProperty(value="交易金额",index = 2)
    @ColumnWidth(16)
    private String rechargeAmountD;


    //创建时间
    @ExcelProperty(value="交易时间",index = 6)
    @ColumnWidth(16)
    private String createTime;

    //订单编号
    @ExcelIgnore
    private String orderId;
    //充值用户
    @ExcelProperty(value="操作用户",index = 4)
    @ColumnWidth(16)
    private String rechargeUser;

    //用户类型
    @ExcelIgnore
    private String userType;


    @ExcelProperty(value="用户类型",index = 1)
    @ColumnWidth(16)
    private String userTypeExplain;

    //用户公司名称
    @ExcelIgnore
    private String company;

    @ExcelIgnore
    private String companyId;

    //充值明细内容
    @ExcelProperty(value="交易内容",index = 5)
    @ColumnWidth(60)
    private String content;

    //支付类型：账户余额；授信额度
    @ExcelIgnore
    private String payType;

    @ExcelIgnore
    private String billType;

    @ExcelIgnore
    private String orderCompany;



    public FinanceRechargeDetailInfo() {
        this.payType="";
    }

    public FinanceRechargeDetailInfo(String userId, String type, String rechargeAmount) {
        this.userId = userId;
        this.type = type;
        this.rechargeAmount = rechargeAmount;
        this.payType="";
    }



    public FinanceRechargeDetailInfo(String userId, String type, String rechargeAmount, String orderId) {
        this.userId = userId;
        this.type = type;
        this.rechargeAmount = rechargeAmount;
        this.orderId = orderId;
        this.payType="";
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRechargeAmount() {
        return rechargeAmount;
    }

    public void setRechargeAmount(String rechargeAmount) {
        this.rechargeAmount = rechargeAmount;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getRechargeUser() {
        return rechargeUser;
    }

    public void setRechargeUser(String rechargeUser) {
        this.rechargeUser = rechargeUser;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getUserTypeExplain() {
        return userTypeExplain;
    }

    public void setUserTypeExplain(String userTypeExplain) {
        this.userTypeExplain = userTypeExplain;
    }

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }


    public String getRechargeAmountD() {
        return rechargeAmountD;
    }

    public void setRechargeAmountD(String rechargeAmountD) {
        this.rechargeAmountD = rechargeAmountD;
    }

    public String getBillType() {
        return billType;
    }

    public void setBillType(String billType) {
        this.billType = billType;
    }

    public String getOrderCompany() {
        return orderCompany;
    }

    public void setOrderCompany(String orderCompany) {
        this.orderCompany = orderCompany;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }
}
