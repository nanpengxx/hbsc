package com.ifacebox.web.modules.finance.dao;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfo;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfoQuery;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface FinanceRechargeInfoDao {

    @Select({"<script>"
            , "select f.id,f.credit_amount,f.overdraft_verify_status,f.total_credit_amount,f.remain_credit_amount,f.remain_credit_amount,f.used_credit_amount,f.user_id,total_balance,frozen_amount,f.recharge_numbers,f.last_time,f.total_amount,total_amount-total_balance as consumeAmount,m.username as userName,m.id as userId,"
            ," m.type as userType,m.company,f.overdraft_status,f.overdraft_amount  from finance_recharge_info f right join master_user m on f.user_id=m.id"
            , "<where>"
            ," and m.type in (1,8,2)"
            ,"<if test='masterUser.type==1'> and m.id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==2'> and (m.create_user=#{masterUser.username} or m.id=#{masterUser.id})</if>"
            ,"<if test='financeRechargeInfoQuery.userType!=null and !financeRechargeInfoQuery.userType.isEmpty()'>AND m.type=#{financeRechargeInfoQuery.userType} </if>"
            , "<if test='financeRechargeInfoQuery.userName != null and !financeRechargeInfoQuery.userName.isEmpty()'>AND m.username like concat('%',#{financeRechargeInfoQuery.userName},'%')</if>"
            , "<if test='financeRechargeInfoQuery.overdraftStatus != null and !financeRechargeInfoQuery.overdraftStatus.isEmpty()'>AND f.overdraft_status=#{financeRechargeInfoQuery.overdraftStatus}</if>"
            , "<if test='financeRechargeInfoQuery.overdraftVerifyStatus != null and !financeRechargeInfoQuery.overdraftVerifyStatus.isEmpty()'>AND f.overdraft_verify_status=#{financeRechargeInfoQuery.overdraftVerifyStatus}</if>"
            , "</where>"
            ," order by f.last_time desc LIMIT #{financeRechargeInfoQuery.offset}, #{financeRechargeInfoQuery.limit}"
            , "</script>"})
    List<FinanceRechargeInfo> query(MasterUser masterUser,FinanceRechargeInfoQuery financeRechargeInfoQuery);


    @Select({"<script>"
            , " select id,user_id,credit_amount,used_credit_amount,total_balance,frozen_amount,recharge_numbers,last_time,total_amount,total_amount-credit_amount - total_balance as consumeAmount,total_income,frozen_type,bonus_amount,overdraft_status,overdraft_amount,overdraft_verify_status "
            ," from finance_recharge_info  where user_id=#{userId}"
            , "</script>"})
    FinanceRechargeInfo queryInfoByUserId(String userId);

    @Select({"<script>"
            , "select count(*) from finance_recharge_info f right join master_user m on f.user_id=m.id"
            , "<where>"
            ," and m.type in (1,8,2)"
            ,"<if test='masterUser.type==1'> and m.id=#{masterUser.id}</if>"
            ,"<if test='masterUser.type==2'> and (m.create_user=#{masterUser.username} or m.id=#{masterUser.id})</if>"
            ,"<if test='financeRechargeInfoQuery.userType!=null and !financeRechargeInfoQuery.userType.isEmpty()'>AND m.type=#{financeRechargeInfoQuery.userType} </if>"
            , "<if test='financeRechargeInfoQuery.userName != null and !financeRechargeInfoQuery.userName.isEmpty()'>AND m.username like concat('%',#{financeRechargeInfoQuery.userName},'%')</if>"
            , "<if test='financeRechargeInfoQuery.overdraftStatus != null and !financeRechargeInfoQuery.overdraftStatus.isEmpty()'>AND f.overdraft_status=#{financeRechargeInfoQuery.overdraftStatus}</if>"
            , "<if test='financeRechargeInfoQuery.overdraftVerifyStatus != null and !financeRechargeInfoQuery.overdraftVerifyStatus.isEmpty()'>AND f.overdraft_verify_status=#{financeRechargeInfoQuery.overdraftVerifyStatus}</if>"
            , "</where>"
            , "</script>"})
    Long total(MasterUser masterUser,FinanceRechargeInfoQuery financeRechargeInfoQuery);

    @Insert("insert into finance_recharge_info(user_id,recharge_numbers,total_amount,total_balance,last_time) values(#{userId},#{rechargeNumbers},#{totalAmount},#{totalAmount},now())")
    Integer add(FinanceRechargeInfo financeRechargeInfo);

    @Insert("insert into finance_recharge_info(user_id,recharge_numbers,total_amount,credit_amount,last_time) values(#{userId},#{rechargeNumbers},#{totalAmount},#{totalAmount},now())")
    Integer addCreditAmount(FinanceRechargeInfo financeRechargeInfo);

    @Update("update finance_recharge_info set recharge_numbers=recharge_numbers+1,total_balance=total_balance+#{totalAmount},total_amount=total_amount+#{totalAmount},last_time=now() where user_id=#{userId}")
    Integer update(FinanceRechargeInfo financeRechargeInfo);

    @Update("update finance_recharge_info set recharge_numbers=recharge_numbers+1,credit_amount=credit_amount+#{totalAmount},total_amount=total_amount+#{totalAmount},last_time=now() where user_id=#{userId}")
    Integer updateCreditAmount(FinanceRechargeInfo financeRechargeInfo);

    //更新金额，退款时用，退回金额时，可用金额增加；
    @Update("update finance_recharge_info set total_balance=total_balance+#{totalAmount},last_time=now() where user_id=#{userId} ")
    Integer updateNoNumbers(FinanceRechargeInfo financeRechargeInfo);

    @Update("update finance_recharge_info set credit_amount=credit_amount+#{totalAmount},last_time=now() where user_id=#{userId} ")
    Integer updateCreditAmountByUserId(FinanceRechargeInfo financeRechargeInfo );

    @Update("update finance_recharge_info set total_balance=total_balance-#{totalAmount},used_credit_amount=used_credit_amount+#{totalAmount}  where user_id=#{userId}")
    Integer deduce(FinanceRechargeInfo financeRechargeInfo);


    @Update("update finance_recharge_info set total_balance=total_balance-#{totalAmount},frozen_amount=frozen_amount+#{totalAmount},frozen_type=#{frozenType} where user_id=#{userId}")
    Integer refund(FinanceRechargeInfo financeRechargeInfo);

    @Update("update finance_recharge_info set credit_amount=credit_amount-#{totalAmount},frozen_amount=frozen_amount+#{totalAmount},frozen_type=#{frozenType} where user_id=#{userId}")
    Integer refundCreditAmount(FinanceRechargeInfo financeRechargeInfo);

    @Update("update finance_recharge_info set total_balance=total_balance+#{frozenAmount},frozen_amount=frozen_amount-#{frozenAmount} where user_id=#{userId}")
    Integer cancel(FinanceRechargeInfo financeRechargeInfo);

    @Update("update finance_recharge_info set credit_amount=credit_amount+#{frozenAmount},frozen_amount=frozen_amount-#{frozenAmount} where user_id=#{userId}")
    Integer cancelCredit(FinanceRechargeInfo financeRechargeInfo);

    /**
     * 申请人账号退款
     * @param financeRechargeInfo 充值信息
     * @return integer
     */
    @Update("update finance_recharge_info set frozen_amount=frozen_amount-#{frozenAmount} where user_id=#{userId}")
    Integer confirmRefund(FinanceRechargeInfo financeRechargeInfo);

    @Update("update finance_recharge_info set total_balance=total_balance+#{frozenAmount} where user_id=#{userId}")
    Integer addRefund(FinanceRechargeInfo financeRechargeInfo);

    @Select({"<script>"
            , "select count(*) from finance_recharge_info f  where f.user_id=#{userId}"
            , "</script>"})
    Long queryByUserId(String userId);

    @Select({"<script>"
            , "select count(*) from finance_recharge_detail f  where f.type = 1 and f.user_id=#{userId} and f.order_id = #{orderId}"
            , "</script>"})
    Long isWxCharge(String userId,String orderId);

    @Insert("insert into finance_recharge_detail(type,user_id,recharge_amount,recharge_user,order_id,create_time) values(1,#{userId},#{totalFee},'微信支付',#{totalFee},now())")
    Integer doWxChargeDetail(String userId, String tradeNo, String totalFee);

    @Update("update finance_recharge_info set credit_amount=IFNULL(credit_amount,0)-#{totalAmount} where user_id=#{userId}")
    Integer agentAddCredit(FinanceRechargeInfo financeRechargeInfo);

    @Insert({"<script>"
            , "insert into finance_recharge_info(user_id,bonus_amount) values(#{userId},#{bonusAmount})"
            ,"</script>"})
    Integer addBonusAmount(String userId,String bonusAmount);

    @Update({"<script>"
            ,"update finance_recharge_info set bonus_amount=#{bonusAmount}+bonus_amount where user_id=#{userId}"
            ,"</script>"})
    Integer updateBonusAmountByUserId(String userId,String bonusAmount);

    @Update("update finance_recharge_info set frozen_amount=frozen_amount+#{frozenAmount},bonus_amount=bonus_amount-#{frozenAmount} where user_id=#{userId}")
    Integer updateFrozenAmountByUserId(String userId,String frozenAmount);

    @Update("update finance_recharge_info set frozen_amount=frozen_amount-#{frozenAmount},bonus_amount=bonus_amount+#{frozenAmount} where user_id=#{userId}")
    Integer cancelFrozenAmountByUserId(String userId,String frozenAmount);

    @Update("update finance_recharge_info set frozen_amount=frozen_amount-#{frozenAmount} where user_id=#{userId}")
    Integer confirmPay(String userId,String frozenAmount);

    @Update("update finance_recharge_info set credit_amount=credit_amount-#{totalAmount} where user_id=#{userId}")
    Integer deduceCreditAmount(FinanceRechargeInfo financeRechargeInfo);

    @Update("update finance_recharge_info set total_balance=total_balance+#{refundMoney} where user_id=#{userId}")
    Integer refundOrderMoney(String userId,String refundMoney);

    @Update({"<script>"
            ,"update finance_recharge_info set  credit_amount=credit_amount+#{refundMoney} where user_id=#{userId}"
            ,"</script>"})
    Integer refundCredit(String userId,String refundMoney);

    @Update({"<script>"
            ,"update finance_recharge_info set overdraft_status=#{overdraftStatus},overdraft_amount=#{overdraftAmount},overdraft_verify_status=#{overdraftVerifyStatus} where id=#{id}"
            ,"</script>"})
    Integer overdraftSave(FinanceRechargeInfo financeRechargeInfo);

    @Insert({"<script>"
            ,"insert into finance_recharge_info(user_id,overdraft_status,overdraft_amount) values(#{userId},#{overdraftStatus},#{overdraftAmount})"
            ,"</script>"})
    Integer overdraftAdd(FinanceRechargeInfo financeRechargeInfo);

    @Update({"<script>"
            ,"update finance_recharge_info set overdraft_verify_status=#{overdraftVerifyStatus} where id=#{id}"
            ,"</script>"})
    Integer overdraftVerify(FinanceRechargeInfo financeRechargeInfo);

}
