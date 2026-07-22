package com.ifacebox.web.modules.invoice.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.invoice.dao.InvoiceApplyInfoDao;
import com.ifacebox.web.modules.invoice.dao.InvoiceRecordDao;
import com.ifacebox.web.modules.invoice.model.InvoiceApplyExcelInfo;
import com.ifacebox.web.modules.invoice.model.InvoiceApplyInfo;
import com.ifacebox.web.modules.invoice.model.InvoiceApplyInfoQuery;
import com.ifacebox.web.modules.invoice.model.InvoiceRecordInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author : zyq
 * @Date: 2024-11-08
 */
@Service
public class InvoiceApplyInfoService {

    @Resource
    private InvoiceApplyInfoDao invoiceApplyInfoDao;

    @Resource
    private InvoiceRecordDao invoiceRecordDao;

    public List<InvoiceApplyInfo> query(MasterUser masterUser, InvoiceApplyInfoQuery invoiceApplyInfoQuery) {
        if(StrUtil.isNotEmpty(invoiceApplyInfoQuery.getEndTime())){
            invoiceApplyInfoQuery.setEndTime(invoiceApplyInfoQuery.getEndTime()+" 23:59:59");
        }
        return formatterUserType(fillInvoicedAmount(invoiceApplyInfoDao.query(masterUser,invoiceApplyInfoQuery)));
    }

    public List<InvoiceApplyExcelInfo> applyInfo2ExcelInfo(List<InvoiceApplyInfo> list){
        List<InvoiceApplyExcelInfo> excelInfoList=new ArrayList<>();
        if(ObjectUtil.isNotEmpty(list)){
            for(InvoiceApplyInfo invoiceApplyInfo:list){
                InvoiceApplyExcelInfo excelInfo=new InvoiceApplyExcelInfo();
                BeanUtil.copyProperties(invoiceApplyInfo,excelInfo);
                excelInfoList.add(excelInfo);
            }
        }
        return excelInfoList;
    }

    public List<InvoiceApplyInfo> formatterUserType(List<InvoiceApplyInfo> list) {
        if (ObjectUtil.isEmpty(list)) {
            return list;
        }
        for (InvoiceApplyInfo applyInfo : list) {
            if (StrUtil.isNotEmpty(applyInfo.getUserType())) {
                applyInfo.setUserTypeExplain(getTypeExplain(applyInfo.getUserType()));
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

    public Long total(MasterUser masterUser,InvoiceApplyInfoQuery invoiceApplyInfoQuery) {
        if(StrUtil.isNotEmpty(invoiceApplyInfoQuery.getEndTime())){
            invoiceApplyInfoQuery.setEndTime(invoiceApplyInfoQuery.getEndTime()+" 23:59:59");
        }
        return invoiceApplyInfoDao.total(masterUser,invoiceApplyInfoQuery);
    }

    //设置已开发发票金额
    public List<InvoiceApplyInfo> fillInvoicedAmount(List<InvoiceApplyInfo> list){
        if(ObjectUtil.isNotEmpty(list)){
            for(InvoiceApplyInfo applyInfo:list){
                    InvoiceRecordInfo invoiceRecordInfo=invoiceRecordDao.queryGroupByAppId(applyInfo.getId());
                    if(ObjectUtil.isNotEmpty(invoiceRecordInfo)){
                        applyInfo.setInvoicedAmount(invoiceRecordInfo.getInvoicedAmount());
                        applyInfo.setInvoiceNumber(invoiceRecordInfo.getInvoiceNumber());
                    }
            }
        }
        return list;
    }

    public Boolean save(InvoiceApplyInfo applyInfo, UserAgent userAgent) {
        applyInfo.setApplyUserId(StrUtil.toString(userAgent.getMasterUser().getId()));
        applyInfo.setBusinessNo(StrUtil.replace(UUID.randomUUID().toString(),"-",""));
        return invoiceApplyInfoDao.save(applyInfo) > 0;
    }
    public Boolean auditEdit(InvoiceApplyInfo applyInfo){
        return invoiceApplyInfoDao.auditEdit(applyInfo)>0;
    }

    public Boolean invoicingStatusEdit(InvoiceApplyInfo applyInfo){
        return invoiceApplyInfoDao.invoicingStatusEdit(applyInfo)>0;
    }

    public Boolean edit(InvoiceApplyInfo applyInfo) {
        return invoiceApplyInfoDao.edit(applyInfo) > 0;
    }
    public Boolean delete(Integer id){
        return invoiceApplyInfoDao.delete(id)>0;
    }
    public InvoiceApplyInfo queryById(Integer id){
        return invoiceApplyInfoDao.queryById(id);
    }
}
