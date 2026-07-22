package com.ifacebox.web.modules.finance.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.modules.finance.dao.FinanceCompanyCountDao;
import com.ifacebox.web.modules.finance.model.FinanceCountInfo;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfoQuery;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.List;

@Service
public class FinanceCompanyService {

    @Resource
    private FinanceCompanyCountDao financeCompanyCountDao;

    public List<FinanceCountInfo> queryGroupByOrderCompany(FinanceRechargeInfoQuery financeRechargeInfoQuery){
        formatterParam(financeRechargeInfoQuery);
        return formatterRechargeTotal(financeCompanyCountDao.queryGroupByOrderCompany(financeRechargeInfoQuery), financeRechargeInfoQuery);
    }

    public Long  countGroupByOrderCompany(FinanceRechargeInfoQuery financeRechargeInfoQuery){
        return financeCompanyCountDao.countGroupByOrderCompany(financeRechargeInfoQuery);
    }

    /**
     *  开始时间后面拼接 00:00:0
     * 结束时间后面拼接 23:59:59
     * @param financeRechargeInfoQuery
     * @return
     */
    public FinanceRechargeInfoQuery formatterParam(FinanceRechargeInfoQuery financeRechargeInfoQuery){
        if(ObjectUtil.isEmpty(financeRechargeInfoQuery)){
            return financeRechargeInfoQuery;
        }
        if(StrUtil.isNotEmpty(financeRechargeInfoQuery.getStartTime())){
            financeRechargeInfoQuery.setStartTime(financeRechargeInfoQuery.getStartTime()+" 00:00:00");
        }
        if(StrUtil.isNotEmpty(financeRechargeInfoQuery.getEndTime())){
            financeRechargeInfoQuery.setEndTime(financeRechargeInfoQuery.getEndTime()+" 23:59:59");
        }
        return financeRechargeInfoQuery;
    }

    public List<FinanceCountInfo> formatterRechargeTotal(List<FinanceCountInfo> list,FinanceRechargeInfoQuery financeRechargeInfoQuery){
        if(ObjectUtil.isEmpty(list)){
            return list;
        }
        for(FinanceCountInfo financeCountInfo:list){
            if(ObjectUtil.isNotEmpty(financeCountInfo.getRechargeTotal())){
                //把广告主的消耗费用转成非负数据
                financeCountInfo.setRechargeTotal(Math.abs(financeCountInfo.getRechargeTotal()));
            }
            if(ObjectUtil.isNotEmpty(financeCountInfo)){
                financeCountInfo.setOrderNumber(countOrderNumberByCompanyId(financeRechargeInfoQuery,financeCountInfo.getCompanyId())+"");
            }
        }
        return list;
    }

    /**
     * 跟进公司ID查询订单编号
     * @param financeRechargeInfoQuery
     * @param companyId
     * @return
     */
    public Long countOrderNumberByCompanyId(FinanceRechargeInfoQuery financeRechargeInfoQuery,String companyId){
        return financeCompanyCountDao.countOrderNumberByCompanyId(financeRechargeInfoQuery,companyId);
    }

}
