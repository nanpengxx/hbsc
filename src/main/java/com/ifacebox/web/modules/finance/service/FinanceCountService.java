package com.ifacebox.web.modules.finance.service;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.modules.finance.dao.FinanceCountDao;
import com.ifacebox.web.modules.finance.model.FinanceCountInfo;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfoQuery;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;

@Service
public class FinanceCountService {

    @Resource
    private FinanceCountDao financeCountDao;

    public List<FinanceCountInfo> query() {
        return financeCountDao.query();
    }

    public List<FinanceCountInfo> queryByFinanceType(){
        return financeCountDao.queryByFinanceType();
    }
    public  List<FinanceCountInfo> queryAllByFinanceType( FinanceRechargeInfoQuery financeRechargeInfoQuery){
        return financeCountDao.queryAllByFinanceType(financeRechargeInfoQuery);
    }
    public List<FinanceCountInfo> queryAll( FinanceRechargeInfoQuery financeRechargeInfoQuery){
        return financeCountDao.queryAll(financeRechargeInfoQuery);
    }
    public Long countByFinanceType(FinanceRechargeInfoQuery financeRechargeInfoQuery){
        return  financeCountDao.countByFinanceType(financeRechargeInfoQuery);
    }

    public List<FinanceCountInfo> formatter(List<FinanceCountInfo> list,List<FinanceCountInfo> resultList) {
        if (ObjectUtil.isEmpty(list)) {
            return resultList;
        }
        if (ObjectUtil.isEmpty(resultList)) {
            return resultList;
        }
        for (FinanceCountInfo fci : resultList) {
            for (FinanceCountInfo financeCountInfo : list) {
                if (financeCountInfo.getUserId().equals(fci.getUserId())) {
                    merge(fci, financeCountInfo);
                }
            }
        }
        return resultList;
    }
    public List<FinanceCountInfo> formatterFinance(List<FinanceCountInfo> list,List<FinanceCountInfo> resultList) {
        if (ObjectUtil.isEmpty(list)) {
            return resultList;
        }
        if (ObjectUtil.isEmpty(resultList)) {
            return resultList;
        }
        for (FinanceCountInfo fci : resultList) {
            for (FinanceCountInfo financeCountInfo : list) {
                if (financeCountInfo.getUsername().equals(fci.getUsername())) {
                    merge(fci, financeCountInfo);
                }
            }
        }
        return resultList;
    }

    private void merge(FinanceCountInfo fci, FinanceCountInfo financeCountInfo) {
        if (financeCountInfo.getType().equals("1")) {
            fci.setRechargeTotal(financeCountInfo.getRechargeTotal());
        }
    }


    public Long count( FinanceRechargeInfoQuery financeRechargeInfoQuery) {
        return financeCountDao.count(financeRechargeInfoQuery);
    }

    public List<FinanceCountInfo> queryAllGroupByUserId(FinanceRechargeInfoQuery financeRechargeInfoQuery){
        return financeCountDao.queryAllGroupByUserId(financeRechargeInfoQuery);
    }

    public Long countAllGroupByUserId(FinanceRechargeInfoQuery financeRechargeInfoQuery){
        return financeCountDao.countAllGroupByUserId(financeRechargeInfoQuery);
    }
}
