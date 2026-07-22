package com.ifacebox.web.modules.resource.utils;

import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class test {
    public static void main(String[] args) throws IOException {
        //创建工作簿
        XSSFWorkbook workBook = new XSSFWorkbook();
        //创建sheet
        XSSFSheet sheet = workBook.createSheet();
        workBook.setSheetName(0,"POI信息");
        XSSFRow titleRow = sheet.createRow(0);
        String [] cellTitle = {"名称","地点","数量"};
        for(int i=0;i<cellTitle.length;i++){
            titleRow.createCell(i).setCellValue(cellTitle[i]);
        }
        List<PoiInfo> list = new ArrayList<PoiInfo>();
        PoiInfo P1 = new PoiInfo(); P1.setPoiName("华海环球"); P1.setPoiAddress("新华区");P1.setScreenNum(1);
        PoiInfo P2 = new PoiInfo(); P2.setPoiName("燕山"); P2.setPoiAddress("桥东区");P2.setScreenNum(2);
        PoiInfo P3 = new PoiInfo(); P3.setPoiName("世纪"); P3.setPoiAddress("桥西区");P3.setScreenNum(3);
        PoiInfo P4 = new PoiInfo(); P4.setPoiName("美丽华"); P4.setPoiAddress("长安区");P4.setScreenNum(4);
        list.add(P1);
        list.add(P2);
        list.add(P3);
        list.add(P4);

        for (int i=0;i<list.size();i++){
            XSSFRow row = sheet.createRow(i+1);
            row.createCell(0).setCellValue(list.get(i).getPoiName());
            row.createCell(1).setCellValue(list.get(i).getPoiAddress());
            row.createCell(2).setCellValue(list.get(i).getScreenNum());
        }

        File file = new File("C:\\Users\\Administrator\\Desktop\\test.xlsx");
        FileOutputStream outStream = new FileOutputStream(file);
        workBook.write(outStream);
        outStream.flush();
        outStream.close();
    }
}
