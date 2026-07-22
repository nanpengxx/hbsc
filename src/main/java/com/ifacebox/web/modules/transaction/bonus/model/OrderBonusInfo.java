package com.ifacebox.web.modules.transaction.bonus.model;

/**
 * 佣金管理
 */
public class OrderBonusInfo {
    private Integer id;

    //订单id
    private String orderId;
    //分利金额
    private Double bonus;

    //分配给下级用户金额
    private Double distributeBonus;

    //订单分利锁 1：可更新，2：不可更新
    private Integer lock;
    //顶级销售用户
    private String rootUser;
    //分利用户
    private String bonusUser;
    //分利时间
    private String bonusTime;
    //支付金额
    private Double payMoney;
    //订单名称
    private String orderName;
    //广告投放用户
    private String createUser;
    //是否分配:0-未分配；1-已分配
    private Integer status;
    //下级用户
    private String nextUser;
    //渠道代理
    private String channelAgentUser;
    //订单状态
    private Integer orderStatus;
    //订单结束日期
    private String endTime;
    //订单投放日期
    private String startTime;

    private String createTime;
    //提成系数
    private String commissionRate;

    public OrderBonusInfo() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }


    public Integer getLock() {
        return lock;
    }

    public void setLock(Integer lock) {
        this.lock = lock;
    }

    public String getRootUser() {
        return rootUser;
    }

    public void setRootUser(String rootUser) {
        this.rootUser = rootUser;
    }

    public String getBonusUser() {
        return bonusUser;
    }

    public void setBonusUser(String bonusUser) {
        this.bonusUser = bonusUser;
    }

    public String getBonusTime() {
        return bonusTime;
    }

    public void setBonusTime(String bonusTime) {
        this.bonusTime = bonusTime;
    }

    public Double getPayMoney() {
        return payMoney;
    }

    public void setPayMoney(Double payMoney) {
        this.payMoney = payMoney;
    }

    public String getOrderName() {
        return orderName;
    }

    public void setOrderName(String orderName) {
        this.orderName = orderName;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public Double getBonus() {
        return bonus;
    }

    public void setBonus(Double bonus) {
        this.bonus = bonus;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getNextUser() {
        return nextUser;
    }

    public void setNextUser(String nextUser) {
        this.nextUser = nextUser;
    }

    public Double getDistributeBonus() {
        return distributeBonus;
    }

    public void setDistributeBonus(Double distributeBonus) {
        this.distributeBonus = distributeBonus;
    }

    public String getChannelAgentUser() {
        return channelAgentUser;
    }

    public void setChannelAgentUser(String channelAgentUser) {
        this.channelAgentUser = channelAgentUser;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getEndTime() {
        return endTime;
    }
    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(String commissionRate) {
        this.commissionRate = commissionRate;
    }
}
