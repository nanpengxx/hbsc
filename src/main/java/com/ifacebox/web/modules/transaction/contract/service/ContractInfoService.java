package com.ifacebox.web.modules.transaction.contract.service;

import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.transaction.contract.dao.ContractInfoDao;
import com.ifacebox.web.modules.transaction.contract.model.ContractInfo;
import com.ifacebox.web.modules.transaction.material.dao.MaterialWebDao;
import com.ifacebox.web.modules.transaction.material.model.MaterialInfo;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class ContractInfoService {

    @Resource
    public ContractInfoDao contractInfoDao;

    public Long total(ContractInfo contractInfo) {
        return contractInfoDao.total(contractInfo);
    }

    public List<ContractInfo> query(ContractInfo contractInfo) {
        return contractInfoDao.query(contractInfo);
    }

    public Long orderTotalById(String id) {
        return contractInfoDao.orderTotalById(id);
    }

    public List<ContractInfo> orderListById(ContractInfo contractInfo) {
        return contractInfoDao.orderListById(contractInfo);
    }

    public boolean save(ContractInfo contractInfo) {
        return !ObjectUtils.isEmpty(contractInfoDao.save(contractInfo));
    }

    public boolean edit(ContractInfo contractInfo) {
        return !ObjectUtils.isEmpty(contractInfoDao.edit(contractInfo));
    }


    public ContractInfo queryById(Integer id) {
        return contractInfoDao.queryById(id);
    }

    public boolean delete(Integer id) {
        return !ObjectUtils.isEmpty(contractInfoDao.delete(id));
    }

    public ContractInfo queryBindByOrder(String orderId) {
         return contractInfoDao.queryBindByOrder(orderId);
    }

    public Long orderTotal(ContractInfo contractInfo) {
        return contractInfoDao.orderTotal(contractInfo);
    }

    public List<ContractInfo> orderList(ContractInfo contractInfo) {
        return contractInfoDao.orderList(contractInfo);
    }

    @Transactional
    public boolean bindSave(ContractInfo contractInfo) {
        //绑定,在查,在更新
        contractInfoDao.bindSave(contractInfo);
        contractInfoDao.updateOrderNumber(this.orderTotalById(contractInfo.getContractId()),contractInfo.getContractId());
        return true;
    }

    @Transactional
    public boolean deleteBind(ContractInfo contractInfo) {
        contractInfoDao.deleteBind(contractInfo);
        contractInfoDao.updateOrderNumber(this.orderTotalById(contractInfo.getContractId()),contractInfo.getContractId());
        return true;
    }
}
