package com.ifacebox.web.modules.transaction.order.service;

import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.modules.finance.dao.FinanceRechargeDetailInfoDao;
import com.ifacebox.web.modules.transaction.order.dao.OrderInfoDao;
import com.ifacebox.web.modules.transaction.order.dao.OrderQueryDao;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.apache.catalina.User;
import org.apache.ibatis.annotations.Param;
import org.hibernate.validator.constraints.EAN;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class OrderQueryService {
    @Resource
    public OrderQueryDao orderQueryDao;
    @Resource
    public OrderInfoDao orderInfoDao;

    public void getAllUser(List<MasterUser> allUser, String username) {
        List<MasterUser> list = orderQueryDao.queryUserList(username);
        //他创建的全部下级用户
        if(list.size()>0){
            for(MasterUser user:list){
                if(username.equals(user.getUsername())){
                    continue;
                }
                allUser.add(user);
                getAllUser(allUser,user.getUsername());
            }
        }
        //他绑定的全部下级用户
        List<MasterUser> bindList = orderQueryDao.queryBindUserList(username);
        //存在绑定用户
        if(bindList.size()>0){
            for(MasterUser user:bindList){
                allUser.add(user);
                getAllUser(allUser,user.getUsername());
            }
        }
    }
    /**
     *
     * @param allUser 已经保存的表
     * @param username
     * @return
     */
    public boolean isExistUser(List<MasterUser> allUser, String username){
        for (MasterUser user:allUser){
            if(username.equals(user.getUsername())){
                return true;
            }
        }
        return false;
    }

    public List<OrderInfo> getAllOrder(List<MasterUser> allUser, OrderInfo orderInfo) {
        //取所以广告主广告集合
        List<OrderInfo> result = new ArrayList<>();
        for (MasterUser user:allUser){
            orderInfo.setCreateUser(user.getUsername());
            List<OrderInfo> order = orderInfoDao.queryAll(orderInfo);
            result.addAll(order);
        }
        return result;
    }

    public List<OrderInfo> queryAll1(OrderInfo orderInfo, List<MasterUser> allUser){
        return orderInfoDao.queryAll1(orderInfo,allUser);
    }
    public Long  totalAll1(OrderInfo orderInfo, List<MasterUser> allUser){
        return orderInfoDao.totalAll1(orderInfo,allUser);
    }

    public boolean orderPower(MasterUser masterUser){
        //超级管理员,销售管理员,市场,能看到全部,其他角色看到下级
        if (masterUser.getId()==1||MasterUserTypeEnum.TYPE_SELL_CHIEF.getType().equals(masterUser.getType())||MasterUserTypeEnum.TYPE_MARKET.getType().equals(masterUser.getType())){
            return true;
        }else{
            return false;
        }
    }
}
