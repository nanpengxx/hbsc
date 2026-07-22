package com.ifacebox.web.modules.finance.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.math.MathUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.graphbuilder.curve.NURBSpline;
import com.ifacebox.web.admin.master.dao.MasterUserDao;
import com.ifacebox.web.admin.master.model.*;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.modules.finance.dao.FinanceRechargeDetailInfoDao;
import com.ifacebox.web.modules.finance.dao.FinanceRechargeInfoDao;
import com.ifacebox.web.modules.finance.model.*;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import com.ifacebox.web.modules.transaction.tackle.model.TackleInfo;
import com.sun.org.apache.xpath.internal.operations.Bool;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class FinanceRechargeInfoService {

    @Resource
    private FinanceRechargeInfoDao financeRechargeInfoDao;

    @Resource
    private FinanceRechargeDetailInfoDao detailInfoDao;

    @Resource
    private MasterUserDao masterUserDao;

    @Resource
    private OrderInfoService orderInfoService;


    private String DEFAULT_RECHARGE_NUMBER = "1";

    @Resource
    private MasterUserService masterUserService;

    public List<FinanceRechargeInfo> query(MasterUser masterUser, FinanceRechargeInfoQuery financeRechargeInfoQuery) {

        //如果用户类型是销售代理
        if (masterUser.getType().intValue() == MasterUserTypeEnum.TYPE_SELL_AGENT.getType()) {

        }
        return formatterUserType(financeRechargeInfoDao.query(masterUser, financeRechargeInfoQuery));
    }

    public Long total(MasterUser masterUser, FinanceRechargeInfoQuery financeRechargeInfoQuery) {
        return financeRechargeInfoDao.total(masterUser, financeRechargeInfoQuery);
    }

    public FinanceRechargeInfo queryInfoByUserId(String userId) {
        return financeRechargeInfoDao.queryInfoByUserId(userId);
    }

    @Transactional
    public Integer deduce(FinanceRechargeInfo financeRechargeInfo) {
        return financeRechargeInfoDao.deduce(financeRechargeInfo);
    }

    public Integer refund(FinanceRechargeInfo financeRechargeInfo) {
        return financeRechargeInfoDao.refund(financeRechargeInfo);
    }

    public Integer refundCreditAmount(FinanceRechargeInfo financeRechargeInfo) {
        return financeRechargeInfoDao.refundCreditAmount(financeRechargeInfo);
    }

    public Integer cancel(FinanceRechargeInfo financeRechargeInfo) {
        return financeRechargeInfoDao.cancel(financeRechargeInfo);
    }

    public Integer cancelCredit(FinanceRechargeInfo financeRechargeInfo) {
        return financeRechargeInfoDao.cancelCredit(financeRechargeInfo);
    }

    //是否有足够的金额进行支付；订单支付时调用
    public BaseResponse isPay(String userId, String totalAmount) {
        if (StringUtils.isEmpty(userId) || StringUtils.isEmpty(totalAmount)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户id和充值金额不可为空!");
        }
        FinanceRechargeInfo financeRechargeInfo = queryInfoByUserId(userId);
        if (ObjectUtil.isEmpty(financeRechargeInfo)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "充值账户不存在");
        }
        if (NumberUtil.toBigDecimal(financeRechargeInfo.getTotalBalance()).compareTo(new BigDecimal(totalAmount)) < 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    /**
     * 支付服务：需要传递支付的用户id 和支付金额
     * 判断充值账户是否存在
     * 判断账号余额是否可支付
     * 交易记录入库
     * 扣除支付金额
     *
     * @param userId
     * @param totalAmount
     * @return
     */
    @Transactional
    public BaseResponse pay(String userId, String totalAmount, String orderId) {
        if (StringUtils.isEmpty(userId) || StringUtils.isEmpty(totalAmount)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户id和充值金额不可为空!");
        }
        FinanceRechargeInfo rechargeInfo = queryInfoByUserId(userId);
        if (ObjectUtil.isEmpty(rechargeInfo)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }

        //查询账户余额是否可支付当前订单;
        if (NumberUtil.toBigDecimal(rechargeInfo.getTotalBalance()).compareTo(new BigDecimal(totalAmount))< 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }
        //交易记录入库
        detailInfoDao.add(new FinanceRechargeDetailInfo(userId, "3", "-" + totalAmount, orderId));
        FinanceRechargeInfo financeRechargeInfo = new FinanceRechargeInfo();
        financeRechargeInfo.setUserId(userId);
        financeRechargeInfo.setTotalAmount(totalAmount);
        //支付
        financeRechargeInfoDao.deduce(financeRechargeInfo);
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @Transactional
    public BaseResponse payOrder(String userId, String username, String totalAmount, String orderId) {
        if (StringUtils.isEmpty(userId) || StringUtils.isEmpty(totalAmount)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户id和充值金额不可为空!");
        }
        //订单金额为0,则可直接进行支付，不需要对账户余额等进行判断
        if (Double.parseDouble(totalAmount) == 0) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        FinanceRechargeInfo rechargeInfo = queryInfoByUserId(userId);
        if (ObjectUtil.isEmpty(rechargeInfo)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }
        /**
         * 如果允许透支；审核状态为通过
         * 允许透支：
         * 1、广告主账户的余额大于订单金额，则直接从账户中进行扣除；
         * 2、广告主账户的余额小于订单金额，判透支额度是否大于差额（余额-订单），如果大于则直接进行扣款；
         */
        if(StrUtil.equals(rechargeInfo.getOverdraftStatus(),OverdraftStatusEnum.ALLOW_OVERDRAFT.getOverdraftStatus())&&
           StrUtil.equals(rechargeInfo.getOverdraftVerifyStatus(),"1")){

            //如果余额大于订单金额，则直接从账户余额进行扣除
            if (NumberUtil.toBigDecimal(rechargeInfo.getTotalBalance()).compareTo(NumberUtil.toBigDecimal(totalAmount)) > 0) {
                return handlerOverdraftAdUser(username, userId, rechargeInfo, totalAmount, orderId);
            }
            // 计算订单金额和订单支付金额的差额；即余额-差额计算所需要的授信额度
            BigDecimal balanceAmount=NumberUtil.sub(rechargeInfo.getTotalBalance(),totalAmount);
            //判断授信额度绝对值是否大于差额绝对值;即授信额度+差额的值是否大于0
            if(NumberUtil.add(balanceAmount,NumberUtil.toBigDecimal(rechargeInfo.getOverdraftAmount())).compareTo(NumberUtil.toBigDecimal("0"))<0){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "透支额度不足");
            }
            //即授信额度+差额的值是否大于0,则进行扣款
            if(NumberUtil.add(balanceAmount,NumberUtil.toBigDecimal(rechargeInfo.getOverdraftAmount())).compareTo(NumberUtil.toBigDecimal("0"))>=0){
                return handlerOverdraftAdUser(username, userId, rechargeInfo, totalAmount, orderId);
            }
        }

        //当前用户是否有授信额度，无授信额度则从账户余额进行扣款
        if (ObjectUtil.isNotEmpty(rechargeInfo.getCreditAmount()) && NumberUtil.toBigDecimal(rechargeInfo.getCreditAmount()).compareTo(NumberUtil.toBigDecimal("0"))<=0) {
            return handlerAdUser(username, userId, rechargeInfo, totalAmount, orderId);
        }

        //查询账户余额+授信额度是否大于订单金额；如果小于订单金额提示账户余额不足;
        if (NumberUtil.toBigDecimal(NumberUtil.add(rechargeInfo.getTotalBalance(),rechargeInfo.getCreditAmount())).compareTo(NumberUtil.toBigDecimal(totalAmount)) < 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }

        //账户余额够支付订单金额
        if (NumberUtil.toBigDecimal(rechargeInfo.getTotalBalance()).compareTo(NumberUtil.toBigDecimal(totalAmount)) >= 0) {
            return handlerAdUser(username, userId, rechargeInfo, totalAmount, orderId);
        }
        //账户授信额度够支付订单金额；且账户余额为空
        if (NumberUtil.toBigDecimal(rechargeInfo.getTotalBalance()).doubleValue() <= 0 && NumberUtil.toBigDecimal(rechargeInfo.getCreditAmount()).doubleValue() > 0) {
            if (NumberUtil.toBigDecimal(rechargeInfo.getCreditAmount()).compareTo(NumberUtil.toBigDecimal(totalAmount)) < 0) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
            }
            return handlerAgentFirstUser(username, userId, rechargeInfo, username, totalAmount, orderId);
        }
        //账户余额不足以支付订单金额
        if (NumberUtil.toBigDecimal(rechargeInfo.getTotalBalance()).compareTo(NumberUtil.toBigDecimal(totalAmount)) < 0) {

            //广告主余额账户记录入库
            insertAdDetailInfo(userId, username, orderId, rechargeInfo.getTotalBalance(), "1");
            //广告主账户扣除账户余额
            accountDeduce(userId, rechargeInfo.getTotalBalance());
            //一级代理结果入库
            FinanceRechargeInfo firstLevelAgentRechargeInfo = getFinanceRechargeInfo(username, totalAmount, orderId, rechargeInfo);
            FinanceRechargeInfo firstLevelRechargeInfo = new FinanceRechargeInfo();
            firstLevelRechargeInfo.setUserId(firstLevelAgentRechargeInfo.getUserId());
            firstLevelRechargeInfo.setTotalAmount(NumberUtil.sub(totalAmount + "", rechargeInfo.getTotalBalance() + "").toString());
            //一级代理账户扣除余额
            accountDeduce(firstLevelAgentRechargeInfo.getUserId(), NumberUtil.sub(totalAmount + "", rechargeInfo.getTotalBalance() + "").toString());
            //插入广告主扣除授信额度记录
            insertAdCreditDetailInfo(userId, username, orderId, firstLevelRechargeInfo.getTotalAmount(), "2");
            //广告主账户扣除授信额度
            adAccountCreditDeduce(userId, firstLevelRechargeInfo.getTotalAmount());

            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL,"支付失败");
    }

    private FinanceRechargeInfo getFinanceRechargeInfo(String username, String totalAmount, String orderId, FinanceRechargeInfo rechargeInfo) {
        //查询一级代理是否存在
        FinanceRechargeInfo firstLevelAgentRechargeInfo = queryInfoByUserId(getAgentUser(username));
        FinanceRechargeDetailInfo firstLevelDetailInfo=new FinanceRechargeDetailInfo(firstLevelAgentRechargeInfo.getUserId(), "3", "-" + NumberUtil.sub(totalAmount + "", rechargeInfo.getTotalBalance() + "").doubleValue(), orderId);
        firstLevelDetailInfo.setPayType("1");
        firstLevelDetailInfo.setContent(createAdContent(username, "-" +NumberUtil.sub(totalAmount + "", rechargeInfo.getTotalBalance() + "").doubleValue(), orderId));
        //交易记录入库
        detailInfoDao.add(firstLevelDetailInfo);
        return firstLevelAgentRechargeInfo;
    }

    private void insertAdCreditDetailInfo(String userId, String username, String orderId, String totalAmount2, String s) {
        FinanceRechargeDetailInfo adDetailInfo = new FinanceRechargeDetailInfo(userId, "3", "-" + totalAmount2, orderId);
        adDetailInfo.setPayType(s);
        adDetailInfo.setContent(createAdContent(username, "-" + totalAmount2, orderId));
        detailInfoDao.add(adDetailInfo);
    }

    private void adAccountCreditDeduce(String userId, String totalAmount2) {
        //从广告主账户减授信额度
        FinanceRechargeInfo adRechargeInfo = new FinanceRechargeInfo();
        adRechargeInfo.setUserId(userId);
        adRechargeInfo.setTotalAmount(totalAmount2);
        financeRechargeInfoDao.deduceCreditAmount(adRechargeInfo);
    }

    //广告主账户扣除账户余额
    private void accountDeduce(String userId, String totalBalance) {
        FinanceRechargeInfo financeRechargeInfo = new FinanceRechargeInfo();
        financeRechargeInfo.setUserId(userId);
        financeRechargeInfo.setTotalAmount(totalBalance);
        //支付
        financeRechargeInfoDao.deduce(financeRechargeInfo);
    }

    private void insertAdDetailInfo(String userId, String username, String orderId, String totalBalance, String s) {
        //广告主账户扣余额记录入库
        FinanceRechargeDetailInfo financeRechargeDetailInfo = new FinanceRechargeDetailInfo(userId, "3", "-" + totalBalance, orderId);
        financeRechargeDetailInfo.setPayType(s);
        financeRechargeDetailInfo.setContent(createAdContent(username, "-" + totalBalance, orderId));
        //交易记录入库
        detailInfoDao.add(financeRechargeDetailInfo);
    }

    public BaseResponse handlerAdUser(String userName, String userId, FinanceRechargeInfo rechargeInfo, String totalAmount, String orderId) {
        //查询账户余额是否可支付当前订单;
        if (NumberUtil.toBigDecimal(rechargeInfo.getTotalBalance()).compareTo(NumberUtil.toBigDecimal(totalAmount)) < 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }
        FinanceRechargeDetailInfo financeRechargeDetailInfo = new FinanceRechargeDetailInfo(userId, "3", "-" + totalAmount, orderId);
        financeRechargeDetailInfo.setPayType("1");
        financeRechargeDetailInfo.setContent(createAdContent(userName, totalAmount, orderId));
        //交易记录入库
        detailInfoDao.add(financeRechargeDetailInfo);
        FinanceRechargeInfo financeRechargeInfo = new FinanceRechargeInfo();
        financeRechargeInfo.setUserId(userId);
        financeRechargeInfo.setTotalAmount(totalAmount);
        //支付
        financeRechargeInfoDao.deduce(financeRechargeInfo);

        return new BaseResponse(StatusResponse.SUCCESS);
    }

    /**
     * 处理允许透支的广告主
     * @param userName
     * @param userId
     * @param rechargeInfo
     * @param totalAmount
     * @param orderId
     * @return
     */
    public BaseResponse handlerOverdraftAdUser(String userName, String userId, FinanceRechargeInfo rechargeInfo, String totalAmount, String orderId) {
        //查询账户余额是否可支付当前订单;
        FinanceRechargeDetailInfo financeRechargeDetailInfo = new FinanceRechargeDetailInfo(userId, "3", "-" + totalAmount, orderId);
        financeRechargeDetailInfo.setPayType("1");
        financeRechargeDetailInfo.setContent(createAdContent(userName, totalAmount, orderId));
        //交易记录入库
        detailInfoDao.add(financeRechargeDetailInfo);
        FinanceRechargeInfo financeRechargeInfo = new FinanceRechargeInfo();
        financeRechargeInfo.setUserId(userId);
        financeRechargeInfo.setTotalAmount(totalAmount);
        //支付
        financeRechargeInfoDao.deduce(financeRechargeInfo);

        return new BaseResponse(StatusResponse.SUCCESS);
    }

    public BaseResponse handlerAgentFirstUser(String userName, String userId, FinanceRechargeInfo rechargeInfo, String username, String totalAmount, String orderId) {

        String firstAgentUserId=getAgentUser(username);
        //查询一级代理是否存在
        FinanceRechargeInfo firstLevelAgentRechargeInfo = queryInfoByUserId(firstAgentUserId);
        if (ObjectUtil.isEmpty(firstLevelAgentRechargeInfo)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "账户余额不足");
        }

        FinanceRechargeDetailInfo financeRechargeDetailInfo = new FinanceRechargeDetailInfo(userId, "3", "-" + totalAmount, orderId);
        financeRechargeDetailInfo.setPayType("2");
        financeRechargeDetailInfo.setContent(createAdContent(userName, totalAmount, orderId));
        //交易记录入库
        detailInfoDao.add(financeRechargeDetailInfo);
        //从广告主账户减授信额度
        FinanceRechargeInfo adRechargeInfo = new FinanceRechargeInfo();
        adRechargeInfo.setUserId(userId);
        adRechargeInfo.setTotalAmount(totalAmount);
        financeRechargeInfoDao.deduceCreditAmount(adRechargeInfo);


        FinanceRechargeDetailInfo firstLevelAgentRechargeDetailInfo = new FinanceRechargeDetailInfo(firstAgentUserId, "3", "-" + totalAmount, orderId);
        firstLevelAgentRechargeDetailInfo.setPayType("1");
        firstLevelAgentRechargeDetailInfo.setContent(createFirstAgentContent(username, totalAmount, orderId));
        //交易记录入库
        detailInfoDao.add(firstLevelAgentRechargeDetailInfo);
        FinanceRechargeInfo firstLevelRechargeInfo = new FinanceRechargeInfo();
        firstLevelRechargeInfo.setUserId(firstLevelAgentRechargeInfo.getUserId());
        firstLevelRechargeInfo.setTotalAmount(totalAmount);
        //从一级代理账户扣除金额
        financeRechargeInfoDao.deduce(firstLevelRechargeInfo);

        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @Transactional
    public Integer confirmRefund(MasterUser masterUser, FinanceRechargeInfo financeRechargeInfo) {
        FinanceRechargeDetailInfo financeRechargeDetailInfo = new FinanceRechargeDetailInfo(financeRechargeInfo.getUserId(), "2", "-" + financeRechargeInfo.getFrozenAmount());
        financeRechargeDetailInfo.setRechargeUser(masterUser.getUsername());
        financeRechargeDetailInfo.setPayType("1");
        financeRechargeDetailInfo.setContent(createRefundContent(masterUser, financeRechargeInfo));
        //退款账户被减款交易记录到详情表中
        detailInfoDao.add(createOpRefundDetail(masterUser, financeRechargeInfo,"1"));
        detailInfoDao.add(financeRechargeDetailInfo);
        return financeRechargeInfoDao.confirmRefund(financeRechargeInfo);
    }

    /**
     * 组装广告主支付消费记录
     *
     * @return
     */
    public String createAdContent(String username, String totalAmount, String orderId) {
        StringBuffer sb = new StringBuffer();
        //充值用户
        sb.append("用户:[" + username);
        sb.append("]进行订单支付,支付金额:[");
        sb.append(totalAmount);
        sb.append("]元,订单编号:[");
        sb.append(orderId);
        sb.append("]");
        return sb.toString();
    }

    public String createFirstAgentContent(String username, String totalAmount, String orderId) {
        StringBuffer sb = new StringBuffer();
        //充值用户
        sb.append("用户:["+username);
        sb.append("]进行订单支付,支付金额:[");
        sb.append(totalAmount);
        sb.append("]元,订单编号:[");
        sb.append(orderId);
        sb.append("]");
        return sb.toString();
    }

    /**
     * 组装财务退款记录
     * 退款账户的冻结资金进行减少
     */

    public String createRefundContent(MasterUser masterUser, FinanceRechargeInfo financeRechargeInfo) {
        StringBuffer sb = new StringBuffer();
        //充值用户
        sb.append("用户:[" + masterUserDao.queryById(NumberUtil.parseInt(financeRechargeInfo.getUserId())).getUsername());
        sb.append("]进行退款,");
        sb.append("[" + masterUser.getUsername());
        sb.append("]向其账户退款，退款金额:[" + financeRechargeInfo.getFrozenAmount() + "]元");
        return sb.toString();
    }

    /**
     *
     */
    public String createOpRefundContent(MasterUser masterUser, FinanceRechargeInfo financeRechargeInfo) {
        StringBuffer sb = new StringBuffer();
        //充值用户
        sb.append("用户:[" + masterUser.getUsername());
        sb.append("]收到[" + masterUserDao.queryById(NumberUtil.parseInt(financeRechargeInfo.getUserId())).getUsername());
        sb.append("]退款，退款金额:[" + financeRechargeInfo.getFrozenAmount() + "]元");
        return sb.toString();
    }


    @Transactional
    public Integer agentConfirmRefund(MasterUser masterUser, FinanceRechargeInfo financeRechargeInfo,String type) {
        FinanceRechargeDetailInfo financeRechargeDetailInfo = new FinanceRechargeDetailInfo(financeRechargeInfo.getUserId(), "2", "-" + financeRechargeInfo.getFrozenAmount());
        financeRechargeDetailInfo.setRechargeUser(masterUser.getUsername());
        //授信额度
        financeRechargeDetailInfo.setPayType("2");
        financeRechargeDetailInfo.setContent(createRefundContent(masterUser, financeRechargeInfo));
        //退款账户被减款交易记录到详情表中
        detailInfoDao.add(createOpRefundDetail(masterUser, financeRechargeInfo,"2"));

        //添加到详情记录
        detailInfoDao.add(financeRechargeDetailInfo);

        //退回的金额需要退回到原账户
        FinanceRechargeInfo financeRechargeInfo1 = new FinanceRechargeInfo();
        //设置退回账号id
        financeRechargeInfo1.setUserId(StrUtil.toString(masterUser.getId()));
        //设置退款金额
        financeRechargeInfo1.setTotalAmount(financeRechargeInfo.getFrozenAmount());
        //一级代理的授信额度进行退款;
        if(FinanceRefundEnum.CREDIT_TYPE.getFrozenType().equals(type)){
            financeRechargeInfoDao.updateCreditAmountByUserId(financeRechargeInfo1);
        }else{
            financeRechargeInfoDao.updateNoNumbers(financeRechargeInfo1);
        }
        return financeRechargeInfoDao.confirmRefund(financeRechargeInfo);
    }

    public FinanceRechargeDetailInfo createOpRefundDetail(MasterUser masterUser, FinanceRechargeInfo financeRechargeInfo,String payType) {
        FinanceRechargeDetailInfo financeRechargeDetailInfo = new FinanceRechargeDetailInfo(StrUtil.toString(masterUser.getId()), "2", "" + financeRechargeInfo.getFrozenAmount());
        financeRechargeDetailInfo.setRechargeUser(masterUser.getUsername());
        financeRechargeDetailInfo.setPayType(payType);
        financeRechargeDetailInfo.setContent(createOpRefundContent(masterUser, financeRechargeInfo));
        return financeRechargeDetailInfo;
    }

    /**
     * 财务充值不需要从账户扣款
     *
     * @param masterUser
     * @param financeRechargeInfo
     * @return
     */
    @Transactional
    public Integer add(MasterUser masterUser, FinanceRechargeInfo financeRechargeInfo) {
        FinanceRechargeDetailInfo financeRechargeDetailInfo = new FinanceRechargeDetailInfo(financeRechargeInfo.getUserId(), "1", financeRechargeInfo.getTotalAmount());
        financeRechargeDetailInfo.setRechargeUser(masterUser.getUsername());
        financeRechargeDetailInfo.setContent(createTradeContent(masterUser, financeRechargeInfo));
        //账户余额
        financeRechargeDetailInfo.setPayType("1");
        if (financeRechargeInfoDao.queryByUserId(financeRechargeInfo.getUserId()) > 0) {
            //更新充值
            detailInfoDao.add(financeRechargeDetailInfo);
            //充值账户被减款交易记录到详情表中
            detailInfoDao.add(createOpRechargeDetail(masterUser, financeRechargeInfo,"1","1"));
            return financeRechargeInfoDao.update(financeRechargeInfo);
        }
        financeRechargeInfo.setRechargeNumbers("1");
        detailInfoDao.add(financeRechargeDetailInfo);
        //充值账户被减款交易记录到详情表中
        detailInfoDao.add(createOpRechargeDetail(masterUser, financeRechargeInfo,"1","1"));
        return financeRechargeInfoDao.add(financeRechargeInfo);
    }

    //组装交易记录
    public String createTradeContent(MasterUser masterUser, FinanceRechargeInfo financeRechargeInfo) {
        StringBuffer sb = new StringBuffer();
        //充值用户
        sb.append("用户:[" + masterUserDao.queryById(NumberUtil.parseInt(financeRechargeInfo.getUserId())).getUsername());
        //sb.append(",于"+DateUtil.format(DateUtil.date(),"yyyy-MM-dd HH:mm:ss"));
        sb.append("]收到[" + masterUser.getUsername());
        sb.append("]充值，充值金额:[" + financeRechargeInfo.getTotalAmount() + "]元");
        return sb.toString();
    }

    //组装财务充值账户交易记录
    public String createOpTradeContent(MasterUser masterUser, FinanceRechargeInfo financeRechargeInfo) {
        StringBuffer sb = new StringBuffer();
        //充值用户
        sb.append("用户:[" + masterUser.getUsername());
        sb.append("]向[" + masterUserDao.queryById(NumberUtil.parseInt(financeRechargeInfo.getUserId())).getUsername());
        sb.append("]进行充值，充值金额:[" + financeRechargeInfo.getTotalAmount() + "]元");
        return sb.toString();
    }

    /**
     * 组装充值方交易记录
     *
     * @return
     */
    public FinanceRechargeDetailInfo createOpRechargeDetail(MasterUser masterUser, FinanceRechargeInfo financeRechargeInfo,String type,String payType) {
        FinanceRechargeDetailInfo financeRechargeDetailInfo = new FinanceRechargeDetailInfo(StrUtil.toString(masterUser.getId()), type, "-"+financeRechargeInfo.getTotalAmount());
        financeRechargeDetailInfo.setRechargeUser(masterUser.getUsername());
        financeRechargeDetailInfo.setPayType(payType);
        financeRechargeDetailInfo.setContent(createOpTradeContent(masterUser, financeRechargeInfo));
        return financeRechargeDetailInfo;
    }

    /**
     * 代理充值
     * 需要从代理账户减去相应的充值金额
     *
     * @param masterUser
     * @param financeRechargeInfo
     * @return
     */
    @Transactional
    public Integer agentAdd(MasterUser masterUser, FinanceRechargeInfo financeRechargeInfo) {
        //被充值账户交易记录
        FinanceRechargeDetailInfo financeRechargeDetailInfo = new FinanceRechargeDetailInfo(financeRechargeInfo.getUserId(), "1", financeRechargeInfo.getTotalAmount());
        financeRechargeDetailInfo.setPayType("2");
        financeRechargeDetailInfo.setRechargeUser(masterUser.getUsername());
        financeRechargeDetailInfo.setContent(createTradeContent(masterUser, financeRechargeInfo));

        //更新代理用户授信额度
        FinanceRechargeInfo deduceFinanceRechargeInfo = new FinanceRechargeInfo();
        deduceFinanceRechargeInfo.setTotalAmount(financeRechargeInfo.getTotalAmount());
        deduceFinanceRechargeInfo.setUserId(StrUtil.toString(masterUser.getId()));

        //查询用户是否存在
        if (financeRechargeInfoDao.queryByUserId(financeRechargeInfo.getUserId()) > 0) {
            //充值记录插入到详情表中
            detailInfoDao.add(financeRechargeDetailInfo);

            //充值账户被减款交易记录到详情表中
            detailInfoDao.add(createOpRechargeDetail(masterUser, financeRechargeInfo,"1","2"));

            //一级代理账户的授信额度增加
            financeRechargeInfoDao.agentAddCredit(deduceFinanceRechargeInfo);
            return financeRechargeInfoDao.updateCreditAmount(financeRechargeInfo);
        }
        financeRechargeInfo.setRechargeNumbers("1");
        //充值记录插入到详情表中
        detailInfoDao.add(financeRechargeDetailInfo);
        //充值账户被减款交易记录到详情表中
        detailInfoDao.add(createOpRechargeDetail(masterUser, financeRechargeInfo,"1","2"));
        financeRechargeInfoDao.agentAddCredit(deduceFinanceRechargeInfo);
        return financeRechargeInfoDao.addCreditAmount(financeRechargeInfo);
    }

    public Integer updateFrozenAmountByUserId(String userId, String frozenAmount) {
        return financeRechargeInfoDao.updateFrozenAmountByUserId(userId, frozenAmount);
    }

    @Transactional
    public boolean WxCharge(String userId, String tradeNo, String totalFee) {
        //判断该笔订单，是否已经充值成功了。如果成功，返回true;未充值，进行充值
        String fee=NumberUtil.div(NumberUtil.toBigDecimal(totalFee),NumberUtil.toBigDecimal("100")).toString();
        if (financeRechargeInfoDao.isWxCharge(userId, tradeNo) > 0) {
            return true;
        }
        //微信充值记录
        financeRechargeInfoDao.doWxChargeDetail(userId, tradeNo, fee);
        FinanceRechargeInfo f = financeRechargeInfoDao.queryInfoByUserId(userId);
        FinanceRechargeInfo newf = new FinanceRechargeInfo();
        newf.setUserId(userId);
        newf.setTotalAmount(fee);
        if (ObjectUtils.isEmpty(f)) {
            newf.setRechargeNumbers("1");
            return financeRechargeInfoDao.add(newf) > 0;
        } else {
            return financeRechargeInfoDao.update(newf) > 0;
        }
    }

    public List<FinanceRechargeInfo> formatterUserType(List<FinanceRechargeInfo> list) {
        if (ObjectUtil.isEmpty(list)) {
            return list;
        }
        for (FinanceRechargeInfo financeRechargeInfo : list) {
            if (StrUtil.isNotEmpty(financeRechargeInfo.getUserType())) {
                financeRechargeInfo.setUserTypeExplain(getTypeExplain(financeRechargeInfo.getUserType()));
            }
        }
        return list;
    }

    private String getTypeExplain(String type) {
        for (MasterUserTypeEnum menuType : MasterUserTypeEnum.values()) {
            if (StrUtil.toString(menuType.getType()).equals(type)) {
                return menuType.getName();
            }
        }
        return "";
    }

    //查询渠道代理
    public String getAgentUser(String username) {
        String userId = "";
        boolean flag = true;
        do {
            MasterUser rootUser = masterUserService.queryCreateUserByName(username);
            //渠道代理结束
            if (rootUser != null && (rootUser.getType() == MasterUserTypeEnum.TYPE_SELL_AGENT.getType())) {
                userId = StrUtil.toString(rootUser.getId());
                username = rootUser.getUsername();
            } else {
                flag = false;
            }
        } while (flag);
        return userId;
    }

    public Double parseNull2Zero(Double value) {
        if (ObjectUtil.isEmpty(value)) {
            return 0.0;
        }
        return value;
    }

    /**
     * 订单退款逻辑
     */
    public boolean refundOrder(TackleInfo tackleInfo){

        //查询充值记录
        List<FinanceRechargeDetailInfo> financeRechargeDetailInfos = detailInfoDao.queryByOrderId(tackleInfo.getOrderId(),RechargeTypeEnum.TYPE_CONSUME.getType());
        if(ObjectUtil.isEmpty(financeRechargeDetailInfos)){
            return false;
        }
        //如果只是通过一种支付方式;则退款金额原路返回
        if(financeRechargeDetailInfos.size()==1){
            if(ObjectUtil.isNotEmpty(tackleInfo.getRefundMoney())){

                MasterUser masterUser=masterUserDao.queryByUsername(tackleInfo.getCreateUser());

                FinanceRechargeDetailInfo financeRechargeDetailInfo1 = new FinanceRechargeDetailInfo(StrUtil.toString(masterUser.getId()), RechargeTypeEnum.TYPE_REFUND.getType(), ""+tackleInfo.getRefundMoney(), tackleInfo.getOrderId());
                financeRechargeDetailInfo1.setPayType("1");
                financeRechargeDetailInfo1.setContent(createRefundOrderContent(masterUser.getUsername(), tackleInfo.getRefundMoney()+""));
                //交易记录入库
                detailInfoDao.add(financeRechargeDetailInfo1);
                return  financeRechargeInfoDao.refundOrderMoney(StrUtil.toString(masterUser.getId()),tackleInfo.getRefundMoney())>0;
            }
        }
        //说明支付用的是授信额度且消耗的是一级代理账户余额；
        //退款时需要把授信额度退到广告主账户，并把余额退还到账户余额中;
        if(financeRechargeDetailInfos.size()==2){
            if(ObjectUtil.isNotEmpty(tackleInfo.getRefundMoney())){

                for(FinanceRechargeDetailInfo financeRechargeDetailInfo:financeRechargeDetailInfos){
                    //授信额度;授信额度退还到广告主账户
                    if(financeRechargeDetailInfo.getPayType().equals("2")){
                        adUserRefundCredit(tackleInfo, financeRechargeDetailInfo.getUserId());
                    }
                    if(financeRechargeDetailInfo.getPayType().equals("1")){
                        agentRefundOrderMoney(tackleInfo, financeRechargeDetailInfo.getUserId());
                    }
                }
            }
            return true;
        }
        //说明支付用的是组合支付;支付逻辑先从账户余额进行扣除；账户余额金额不足的话扣除广告主的授信额度；
        //退款时需要把账户余额的钱退还到广告主账户
        if(financeRechargeDetailInfos.size()==3){
            //查询广告创建用户
            MasterUser masterUser=masterUserDao.queryByUsername(tackleInfo.getCreateUser());
            //广告主消费记录
            FinanceRechargeDetailInfo adDetailInfo
                    = detailInfoDao.queryByOrderIdAndUserId(tackleInfo.getOrderId(), RechargeTypeEnum.TYPE_CONSUME.getType(), StrUtil.toString(masterUser.getId()));
            //一级代理扣款记录
            FinanceRechargeDetailInfo firstLevelDetailInfo
                    =detailInfoDao.queryByOrderIdExcludeUserId(tackleInfo.getOrderId(), RechargeTypeEnum.TYPE_CONSUME.getType(), StrUtil.toString(masterUser.getId()));
            //扣款金额小于支付的授信额度;直接退还授信额度;
            if(NumberUtil.toBigDecimal(tackleInfo.getRefundMoney()).compareTo(NumberUtil.toBigDecimal(firstLevelDetailInfo.getRechargeAmount()).abs())<=0){
                //广告主账户进行授信额度退款
                adUserRefundCredit(tackleInfo, adDetailInfo.getUserId());
                //一级代理进行余额退款
                agentRefundOrderMoney(tackleInfo, firstLevelDetailInfo.getUserId());
                return true;
            }
            //扣款金额大于支付的授信额度
            //再从广告主账户扣除
            if(NumberUtil.toBigDecimal(tackleInfo.getRefundMoney()).compareTo(NumberUtil.toBigDecimal(firstLevelDetailInfo.getRechargeAmount()).abs())>0){
                MasterUser adMasterUser=masterUserDao.queryById(Integer.parseInt(adDetailInfo.getUserId()));
                //广告主账户进行授信额度退款
                adUserRefundCredit(tackleInfo, masterUser, adDetailInfo, firstLevelDetailInfo);

                MasterUser agentMasterUser=masterUserDao.queryById(Integer.parseInt(firstLevelDetailInfo.getUserId()));
                //一级代理进行授信额度授权
                agentRefundOrderMoney(tackleInfo, masterUser, firstLevelDetailInfo, agentMasterUser);
                //广告主退款剩余的金额
                adUserRemainRefundMoney(tackleInfo, masterUser, adDetailInfo, firstLevelDetailInfo);
                return true;
            }
        }
        return false;
    }

    private void adUserRemainRefundMoney(TackleInfo tackleInfo, MasterUser masterUser, FinanceRechargeDetailInfo adDetailInfo, FinanceRechargeDetailInfo firstLevelDetailInfo) {
        //计算扣除授信额度后的金额
        String remainRefundMoney= NumberUtil.sub(tackleInfo.getRefundMoney(),NumberUtil.toBigDecimal(firstLevelDetailInfo.getRechargeAmount()).abs().toString()).toString();
        FinanceRechargeDetailInfo adRechargeDetailInfo= new FinanceRechargeDetailInfo(adDetailInfo.getUserId(), RechargeTypeEnum.TYPE_REFUND.getType(), remainRefundMoney+""
                , tackleInfo.getOrderId());
        adRechargeDetailInfo.setPayType("1");
        adRechargeDetailInfo.setContent(createRefundOrderContent(masterUser.getUsername(), remainRefundMoney+""));
        //交易记录入库
        detailInfoDao.add(adRechargeDetailInfo);
        financeRechargeInfoDao.refundOrderMoney(adDetailInfo.getUserId(),remainRefundMoney);
    }

    private void agentRefundOrderMoney(TackleInfo tackleInfo, MasterUser masterUser, FinanceRechargeDetailInfo firstLevelDetailInfo, MasterUser agentMasterUser) {
        FinanceRechargeDetailInfo agentDetailInfo1 = new FinanceRechargeDetailInfo(firstLevelDetailInfo.getUserId(), RechargeTypeEnum.TYPE_REFUND.getType(), Math.abs(Double.parseDouble(firstLevelDetailInfo.getRechargeAmount()))+"", tackleInfo.getOrderId());
        agentDetailInfo1.setPayType("1");
        agentDetailInfo1.setContent(createRefundOrderContent(masterUser.getUsername(), Math.abs(Double.parseDouble(firstLevelDetailInfo.getRechargeAmount()))+""));
        //交易记录入库
        detailInfoDao.add(agentDetailInfo1);
        financeRechargeInfoDao.refundOrderMoney(StrUtil.toString(agentMasterUser.getId()),NumberUtil.toBigDecimal(firstLevelDetailInfo.getRechargeAmount()).abs().toString());
    }

    private void adUserRefundCredit(TackleInfo tackleInfo, MasterUser masterUser, FinanceRechargeDetailInfo adDetailInfo, FinanceRechargeDetailInfo firstLevelDetailInfo) {
        FinanceRechargeDetailInfo financeRechargeDetailInfo1 = new FinanceRechargeDetailInfo(adDetailInfo.getUserId(), RechargeTypeEnum.TYPE_REFUND.getType(), Math.abs(Double.parseDouble(firstLevelDetailInfo.getRechargeAmount()))+""
                , tackleInfo.getOrderId());
        financeRechargeDetailInfo1.setPayType("2");
        financeRechargeDetailInfo1.setContent(createRefundOrderContent(masterUser.getUsername(), Math.abs(Double.parseDouble(firstLevelDetailInfo.getRechargeAmount()))+""));
        //交易记录入库
        detailInfoDao.add(financeRechargeDetailInfo1);

        financeRechargeInfoDao.refundCredit(adDetailInfo.getUserId(),NumberUtil.toBigDecimal(firstLevelDetailInfo.getRechargeAmount()).abs().toString());
    }

    //一级代理账户进行退款;
    private void agentRefundOrderMoney(TackleInfo tackleInfo, String userId) {
        MasterUser masterUser=masterUserDao.queryById(Integer.parseInt(userId));
        FinanceRechargeDetailInfo financeRechargeDetailInfo1 = new FinanceRechargeDetailInfo(userId, RechargeTypeEnum.TYPE_REFUND.getType(), ""+tackleInfo.getRefundMoney(), tackleInfo.getOrderId());
        financeRechargeDetailInfo1.setPayType("1");
        financeRechargeDetailInfo1.setContent(createRefundOrderContent(masterUser.getUsername(), tackleInfo.getRefundMoney()+""));
        //交易记录入库
        detailInfoDao.add(financeRechargeDetailInfo1);
        financeRechargeInfoDao.refundOrderMoney(StrUtil.toString(masterUser.getId()),tackleInfo.getRefundMoney());
    }

    //退款的金额退还到广告主账户
    private void adUserRefundCredit(TackleInfo tackleInfo, String userId) {
        MasterUser masterUser=masterUserDao.queryById(Integer.parseInt(userId));
        FinanceRechargeDetailInfo financeRechargeDetailInfo1 = new FinanceRechargeDetailInfo(userId, RechargeTypeEnum.TYPE_REFUND.getType(), ""+tackleInfo.getRefundMoney(), tackleInfo.getOrderId());
        financeRechargeDetailInfo1.setPayType("2");
        financeRechargeDetailInfo1.setContent(createRefundOrderContent(masterUser.getUsername(), tackleInfo.getRefundMoney()+""));
        //交易记录入库
        detailInfoDao.add(financeRechargeDetailInfo1);
        financeRechargeInfoDao.refundCredit(userId,tackleInfo.getRefundMoney());
    }

    public String createRefundOrderContent(String username, String totalAmount) {
        StringBuffer sb = new StringBuffer();
        //充值用户
        sb.append("用户:["+username);
        sb.append("]收到订单退款,退款金额:[");
        sb.append(totalAmount);
        sb.append("]元");
        return sb.toString();
    }
    public Boolean overdraftSave(FinanceRechargeInfo financeRechargeInfo){
        return financeRechargeInfoDao.overdraftSave(financeRechargeInfo)>0;
    }

    public Boolean overdraftAdd(FinanceRechargeInfo financeRechargeInfo){
        return financeRechargeInfoDao.overdraftAdd(financeRechargeInfo)>0;
    }
    public Boolean overdraftVerify(FinanceRechargeInfo financeRechargeInfo){
        return financeRechargeInfoDao.overdraftVerify(financeRechargeInfo)>0;
    }


}
