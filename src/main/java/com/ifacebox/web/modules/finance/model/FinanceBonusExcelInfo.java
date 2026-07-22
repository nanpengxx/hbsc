package com.ifacebox.web.modules.finance.model;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.excel.annotation.ExcelProperty;

public class FinanceBonusExcelInfo {

    @Excel(name="佣金分配",width = 10)
    private String  bonus;
    @Excel(name="分配用户",width = 20)
    private String channelAgentUser;
    @Excel(name="分配时间",width = 20)
    private String bonusTime;

    @Excel(name="银行账户",width = 20)
    private String bankNo;

    @Excel(name="开户行",width = 20)
    private String bankName;


    public FinanceBonusExcelInfo() {
    }


    public String getBonus() {
        return bonus;
    }

    public void setBonus(String bonus) {
        this.bonus = bonus;
    }

    public String getChannelAgentUser() {
        return channelAgentUser;
    }

    public void setChannelAgentUser(String channelAgentUser) {
        this.channelAgentUser = channelAgentUser;
    }

    public String getBonusTime() {
        return bonusTime;
    }
    public void setBonusTime(String bonusTime) {
        this.bonusTime = bonusTime;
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
}
