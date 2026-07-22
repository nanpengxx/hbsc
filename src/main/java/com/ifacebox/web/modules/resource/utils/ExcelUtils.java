package com.ifacebox.web.modules.resource.utils;

import java.io.FileInputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.http.HttpServletResponse;

public class ExcelUtils {

    //显示的导出表的标题
    private String title;
    //导出表的列名
    private String[] rowName ;

    private List<Object[]>  dataList = new ArrayList<Object[]>();

    HttpServletResponse response;

    public ExcelUtils() {
        super();
    }

    public static void main(String[] args) {
        String filePath = "C:\\Users\\Administrator\\Desktop\\123456.xlsx";
        Workbook wb = readExcel(filePath);
        Sheet sheet;
        Row row;
        if (wb != null) {
            try {
                List<List<List<Object>>> list = new ArrayList<>();
                System.err.println("页签数量：" + wb.getNumberOfSheets());
                // 循环页签
                for (int sheetNum = 0; sheetNum < wb.getNumberOfSheets(); sheetNum++) {
                    // 指定页签的值
                    sheet = wb.getSheetAt(sheetNum);
                    // 定义存放一个页签中所有数据的List
                    List<List<Object>> sheetList = new ArrayList<>();

                    System.err.println("行总数：" + sheet.getLastRowNum());
                    // 循环行
                    //for (int rowNum = 0; rowNum <= sheet.getLastRowNum(); rowNum++) {
                    for (int rowNum = 0; rowNum <= 10000; rowNum++) {
                        // 指定行的值
                        row = sheet.getRow(rowNum);
                        // 定义存放一行数据的List
                        List<Object> rowList = new ArrayList<>();
                        // 循环列
                        for (int cellNum = 0; cellNum < row.getLastCellNum(); cellNum++) {
                            Cell cell = sheet.getRow(rowNum).getCell(cellNum);
                            rowList.add(getStringCellValue(cell));
                        }
                        try {
                            String id = rowList.get(0) + "";
                            String checkPhoto = "http://file.hebsckj-hotel.com/Check/"+rowList.get(1) + "";
                            String idPhoto = "http://file.hebsckj-hotel.com/Id/"+rowList.get(2) + "";
                            FileUtil.downLoadFromUrl(checkPhoto,"C:\\Users\\Administrator\\Desktop\\check",id);
                            FileUtil.downLoadFromUrl(idPhoto,"C:\\Users\\Administrator\\Desktop\\id",id);
                            System.out.println(id + "," + checkPhoto + "," + idPhoto);
                        } catch (Exception e) {
                            continue;
                        }
                        //sheetList.add(rowList);
                    }
                    list.add(sheetList);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    //判断文件格式
    public static Workbook readExcel(String filePath){
        if(filePath==null){
            return null;
        }
        String extString;
        extString = filePath.substring(filePath.lastIndexOf("."));
        try {
            InputStream is = new FileInputStream(filePath);
            if(".xls".equals(extString)){
                return new HSSFWorkbook(is);
            }else if(".xlsx".equals(extString)){
                return new XSSFWorkbook(is);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String getStringCellValue(Cell cell) {
        String cellValue;
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                cellValue = cell.getStringCellValue();
                break;
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Date date = cell.getDateCellValue();
                    cellValue = sdf.format(date);
                } else {
                    cellValue = String.valueOf(cell.getNumericCellValue());
                }
                break;
            case BOOLEAN:
                cellValue = String.valueOf(cell.getBooleanCellValue());
                break;
            default:
                cellValue = "";
                break;
        }
        return cellValue;
    }
}
