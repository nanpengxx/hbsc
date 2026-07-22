package com.ifacebox.web.modules.finance.model;

public class FinanceRechargeInfo {

    private Integer id;
    //用户id
    private String userId;
    //用户名称
    private String userName;
    //账户余额
    private String totalBalance;
    //充值次数
    private String rechargeNumbers;
    // 最后一次充值时间
    private String lastTime;
    //累计充值金额
    private String totalAmount;
    //累计消费金额
    private String consumeAmount;
    //冻结金额
    private String frozenAmount;
    //佣金收益
    private String totalIncome;
    //邀请好友数
    public Integer registerNum;
    //佣金好友数
    public Integer incomeNum;
    //类型1-充值；2-退款
    public String type;

    public String createTime;

    public String createUser;

    public String userType;

    private String userTypeExplain;

    public String company;

    //授信额度
    private String creditAmount;
    //总授信额度
    private String totalCreditAmount;
    //已用授信额度
    private String usedCreditAmount;
    //剩余授信额度
    private String remainCreditAmount;
    //佣金收入
    private String bonusAmount;
    //冻结类型;0-从余额中冻结;1-从授信额度中冻结
    private String frozenType;

    private String bankNo;

    private String bankName;

    private String financeCompany;

    //透支状态
    private String overdraftStatus;

    //透支额度
    private String overdraftAmount;

    //审核状态 0-待审；1-通过；2-拒绝
    private String overdraftVerifyStatus;

    //提交类型 1-申请；2-审核；
    private String overdraftType;

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public FinanceRechargeInfo() {

    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public Integer getRegisterNum() {
        return registerNum;
    }

    public void setRegisterNum(Integer registerNum) {
        this.registerNum = registerNum;
    }

    public Integer getIncomeNum() {
        return incomeNum;
    }

    public void setIncomeNum(Integer incomeNum) {
        this.incomeNum = incomeNum;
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

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }


    public String getRechargeNumbers() {
        return rechargeNumbers;
    }

    public void setRechargeNumbers(String rechargeNumbers) {
        this.rechargeNumbers = rechargeNumbers;
    }

    public String getLastTime() {
        return lastTime;
    }

    public void setLastTime(String lastTime) {
        this.lastTime = lastTime;
    }


    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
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

    public String getUserTypeExplain() {
        return userTypeExplain;
    }

    public void setUserTypeExplain(String userTypeExplain) {
        this.userTypeExplain = userTypeExplain;
    }


    public String getFrozenType() {
        return frozenType;
    }

    public void setFrozenType(String frozenType) {
        this.frozenType = frozenType;
    }

    public String getBankNo() {
        return bankNo;
    }

    public void setBankNo(String bankNo) {
        this.bankNo = bankNo;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getFinanceCompany() {
        return financeCompany;
    }

    public void setFinanceCompany(String financeCompany) {
        this.financeCompany = financeCompany;
    }

    public String getTotalBalance() {
        return totalBalance;
    }

    public void setTotalBalance(String totalBalance) {
        this.totalBalance = totalBalance;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getConsumeAmount() {
        return consumeAmount;
    }

    public void setConsumeAmount(String consumeAmount) {
        this.consumeAmount = consumeAmount;
    }

    public String getFrozenAmount() {
        return frozenAmount;
    }

    public void setFrozenAmount(String frozenAmount) {
        this.frozenAmount = frozenAmount;
    }

    public void setTotalIncome(String totalIncome) {
        this.totalIncome = totalIncome;
    }

    public String getCreditAmount() {
        return creditAmount;
    }

    public void setCreditAmount(String creditAmount) {
        this.creditAmount = creditAmount;
    }

    public String getTotalCreditAmount() {
        return totalCreditAmount;
    }

    public void setTotalCreditAmount(String totalCreditAmount) {
        this.totalCreditAmount = totalCreditAmount;
    }

    public String getUsedCreditAmount() {
        return usedCreditAmount;
    }

    public void setUsedCreditAmount(String usedCreditAmount) {
        this.usedCreditAmount = usedCreditAmount;
    }

    public String getRemainCreditAmount() {
        return remainCreditAmount;
    }

    public void setRemainCreditAmount(String remainCreditAmount) {
        this.remainCreditAmount = remainCreditAmount;
    }

    public String getBonusAmount() {
        return bonusAmount;
    }

    public void setBonusAmount(String bonusAmount) {
        this.bonusAmount = bonusAmount;
    }

    public String getTotalIncome() {
        return totalIncome;
    }

    public String getOverdraftStatus() {
        return overdraftStatus;
    }

    public void setOverdraftStatus(String overdraftStatus) {
        this.overdraftStatus = overdraftStatus;
    }

    public String getOverdraftAmount() {
        return overdraftAmount;
    }

    public void setOverdraftAmount(String overdraftAmount) {
        this.overdraftAmount = overdraftAmount;
    }

    public String getOverdraftVerifyStatus() {
        return overdraftVerifyStatus;
    }

    public void setOverdraftVerifyStatus(String overdraftVerifyStatus) {
        this.overdraftVerifyStatus = overdraftVerifyStatus;
    }

    public String getOverdraftType() {
        return overdraftType;
    }

    public void setOverdraftType(String overdraftType) {
        this.overdraftType = overdraftType;
    }
}
