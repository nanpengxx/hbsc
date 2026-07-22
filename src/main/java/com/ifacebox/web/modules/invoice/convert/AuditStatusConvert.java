package com.ifacebox.web.modules.invoice.convert;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.ifacebox.web.modules.invoice.model.AuditStatusEnum;

/**
 * @Author : zyq
 * @Date: 2024-11-14
 */
public class AuditStatusConvert implements Converter<String> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public String convertToJavaData(ReadConverterContext<?> context) {
        return context.getReadCellData().getStringValue();
    }

    @Override
    public WriteCellData<?> convertToExcelData(WriteConverterContext<String> context) {
        for (AuditStatusEnum auditStatusEnum : AuditStatusEnum.values()) {
            if (StrUtil.equals(context.getValue(),auditStatusEnum.getAuditStatus())) {
                return new WriteCellData<>(auditStatusEnum.getAuditStatusExplain());
            }
        }
        return new WriteCellData<>("");
    }

}