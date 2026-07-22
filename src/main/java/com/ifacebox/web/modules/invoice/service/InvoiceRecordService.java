package com.ifacebox.web.modules.invoice.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.invoice.dao.InvoiceRecordDao;
import com.ifacebox.web.modules.invoice.model.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author : zyq
 * @Date: 2024-11-11
 */
@Service
public class InvoiceRecordService {

    @Resource
    private InvoiceRecordDao invoiceRecordDao;

    @Resource
    private OsConfig osConfig;

    public List<InvoiceRecordInfo> query(MasterUser masterUser,InvoiceApplyInfoQuery invoiceApplyInfoQuery) {
        invoiceApplyInfoQuery.setInvoicingStatus(InvoicingStatusEnum.INVOICED.getInvoicingStatus());
        if(StrUtil.isNotEmpty(invoiceApplyInfoQuery.getEndTime())){
            invoiceApplyInfoQuery.setEndTime(invoiceApplyInfoQuery.getEndTime()+" 23:59:59");
        }
        return formatterUserType(fillInvoicedAmount(invoiceRecordDao.query(masterUser,invoiceApplyInfoQuery)));
    }

    public List<InvoiceRecordInfo> formatterUserType(List<InvoiceRecordInfo> list) {
        if (ObjectUtil.isEmpty(list)) {
            return list;
        }
        for (InvoiceRecordInfo applyInfo : list) {
            if (StrUtil.isNotEmpty(applyInfo.getUserType())) {
                applyInfo.setUserTypeExplain(getTypeExplain(applyInfo.getUserType()));
            }
        }
        return list;
    }

    //设置已开发发票金额
    public List<InvoiceRecordInfo> fillInvoicedAmount(List<InvoiceRecordInfo> list) {
        if (ObjectUtil.isNotEmpty(list)) {
            for (InvoiceRecordInfo applyInfo : list) {
                InvoiceRecordInfo invoiceRecordInfo = invoiceRecordDao.queryGroupByAppId(applyInfo.getId());
                if (ObjectUtil.isNotEmpty(invoiceRecordInfo)) {
                    applyInfo.setInvoicedAmount(invoiceRecordInfo.getInvoicedAmount());
                    applyInfo.setInvoiceNumber(invoiceRecordInfo.getInvoiceNumber());
                }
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

    public List<InvoiceRecordInfo> queryRecordInfo(InvoiceApplyInfoQuery invoiceApplyInfoQuery){
        return invoiceRecordDao.queryRecordInfo(invoiceApplyInfoQuery);
    }

    public Long total(MasterUser masterUser,InvoiceApplyInfoQuery invoiceApplyInfoQuery) {
        if(StrUtil.isNotEmpty(invoiceApplyInfoQuery.getEndTime())){
            invoiceApplyInfoQuery.setEndTime(invoiceApplyInfoQuery.getEndTime()+" 23:59:59");
        }
        return invoiceRecordDao.total(masterUser,invoiceApplyInfoQuery);
    }

    public Long totalRecordInfo(InvoiceApplyInfoQuery invoiceApplyInfoQuery){
        return invoiceRecordDao.totalRecordInfo(invoiceApplyInfoQuery);
    }


    public Boolean save(InvoiceRecordInfo recordInfo) {
        return invoiceRecordDao.save(recordInfo) > 0;
    }

    public Boolean edit(InvoiceRecordInfo recordInfo) {
        return invoiceRecordDao.edit(recordInfo) > 0;
    }

    public Boolean delete(Integer id) {
        return invoiceRecordDao.delete(id) > 0;
    }

    public InvoiceRecordInfo queryById(Integer id) {
        return invoiceRecordDao.queryById(id);
    }
    public List<InvoiceRecordExcelInfo> queryListByApplyId(Integer applyId){
        return formatterBillPath(invoiceRecordDao.queryListByApplyId(applyId));
    }

    public List<InvoiceRecordExcelInfo> formatterBillPath(List<InvoiceRecordExcelInfo> list){
        if(ObjectUtil.isNotEmpty(list)){
            for(InvoiceRecordExcelInfo excelInfo:list){
                excelInfo.setBillPath(osConfig.suffixUrl+excelInfo.getBillPath());
            }
        }
        return list;
    }

    public Long queryByApplyId(Integer applyId){
        return invoiceRecordDao.queryByApplyId(applyId);
    }

}
