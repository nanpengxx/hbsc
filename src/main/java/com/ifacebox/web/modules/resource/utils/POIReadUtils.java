package com.ifacebox.web.modules.resource.utils;

import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.util.ArrayList;
import java.util.List;

public class POIReadUtils extends ExcelUtils{

    public static void main(String[] args) {
        String filePath = "C:\\Users\\22933\\Desktop\\test.xlsx";
        String titles[] = {"设备ID","点位名称(必填)","点位地址(必填)","省(必填)","市(必填)","区(必填)","经度","纬度","屏幕数(必填)"};
        System.out.println(isQualified(titles,filePath));
    }

    public static boolean isQualified(String [] titles,String filePath){
        Workbook wb = readExcel(filePath);
        Sheet sheet = wb.getSheetAt(0);
        if (wb != null) {
            try {
                Row row = sheet.getRow(0);
                if(titles.length!=row.getLastCellNum()){
                    return false;
                }
                for (int cellNum = 0; cellNum < row.getLastCellNum(); cellNum++) {
                    String excelTitle = row.getCell(cellNum).toString();
                    String tempTitle = titles[cellNum];
                    if (!tempTitle.equals(excelTitle)){
                        return false;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            return true;
        }else{
            return false;
        }
    }

    public static List<PoiInfo> getPoiByExcel(String filePath){
        Workbook wb = readExcel(filePath);
        Sheet sheet;
        Row row;
        // 定义存放一行数据的List
        ArrayList<PoiInfo> rowList = new ArrayList<>();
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
                    PoiInfo poiRow = new PoiInfo();
                    for (int cellNum = 0; cellNum < row.getLastCellNum(); cellNum++) {
                        if (rowNum!=0){
                            poiRow.setByExel(poiRow,cellNum,sheet.getRow(rowNum).getCell(cellNum));
                        }
                    }
                    if (rowNum!=0){
                        rowList.add(poiRow);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return rowList;
    }

    public static List<PoiPrice> getOrderPoiByExcel(String filePath){
        Workbook wb = readExcel(filePath);
        Sheet sheet;
        Row row;
        // 定义存放一行数据的List
        ArrayList<PoiPrice> rowList = new ArrayList<>();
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
                    PoiPrice poiRow = new PoiPrice();
                    for (int cellNum = 0; cellNum < row.getLastCellNum(); cellNum++) {
                        if (rowNum!=0){
                            poiRow.setOrderPoi(poiRow,cellNum,sheet.getRow(rowNum).getCell(cellNum));
                        }
                    }
                    if (rowNum!=0){
                        rowList.add(poiRow);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return rowList;
    }
}
