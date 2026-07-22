package com.ifacebox.web.modules.transaction.order.utils;

import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.utils.ExcelUtils;
import com.ifacebox.web.modules.transaction.order.model.OrderMonitor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.util.ArrayList;
import java.util.List;

public class ReadMonitorUtils extends ExcelUtils {

    public static List<OrderMonitor> getPoiByExcel(String filePath){
        Workbook wb = readExcel(filePath);
        Sheet sheet;
        Row row;
        // 定义存放一行数据的List
        ArrayList<OrderMonitor> rowList = new ArrayList<>();
        if (wb != null) {
            try {
                // 循环页签
                int sheetNum = 0;
                // 指定页签的值
                sheet = wb.getSheetAt(sheetNum);
                // 循环行
                for (int rowNum = 0; rowNum <= sheet.getLastRowNum(); rowNum++) {
                    // 指定行的值
                    row = sheet.getRow(rowNum);
                    OrderMonitor monitor = new OrderMonitor();
                    for (int cellNum = 0; cellNum < row.getLastCellNum(); cellNum++) {
                        if (rowNum!=0){
                            monitor.setByExel(monitor,cellNum,sheet.getRow(rowNum).getCell(cellNum));
                        }
                    }
                    if (rowNum!=0){
                        rowList.add(monitor);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return rowList;
    }
}
