package com.ifacebox.web.modules.transaction.order.service;

import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.transaction.order.dao.OrderMonitorDao;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.model.OrderMonitor;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.io.FileOutputStream;
import java.util.Date;
import java.util.List;

@Service
public class OrderMonitorService {
    @Resource
    public OsConfig config;
    @Resource
    public OrderInfoService orderInfoService;
    @Resource
    public OrderMonitorDao orderMonitorDao;

    public BaseResponse downManagePoi(String orderId) {
        OrderInfo info = orderInfoService.getOrderById(orderId);
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.PAY_FAIL, "订单不存在！");
        }
        List<PoiPrice> dataList = orderMonitorDao.getPoiList(orderId);
        //创建工作簿
        XSSFWorkbook workBook = new XSSFWorkbook();
        //创建sheet
        XSSFSheet sheet = workBook.createSheet();
        workBook.setSheetName(0,"监播点位表");
        XSSFRow titleRow = sheet.createRow(0);
        String [] cellTitle;
        cellTitle = new String[]{"点位编号", "设备编号", "点位名称", "点位地址", "省", "市", "区","屏幕数","投放方式编码","投放方式","展现量","触达量","监播URL"};
        for(int i=0;i<cellTitle.length;i++){
            titleRow.createCell(i).setCellValue(cellTitle[i]);
        }
        for (int i=0;i<dataList.size();i++){
            XSSFRow row = sheet.createRow(i+1);
            row.createCell(0).setCellValue(dataList.get(i).getPoiId());
            row.createCell(1).setCellValue(dataList.get(i).getDeviceId());
            row.createCell(2).setCellValue(dataList.get(i).getPoiName());
            row.createCell(3).setCellValue(dataList.get(i).getPoiAddress());
            row.createCell(4).setCellValue(dataList.get(i).getProvince());
            row.createCell(5).setCellValue(dataList.get(i).getCity());
            row.createCell(6).setCellValue(dataList.get(i).getCounty());
            row.createCell(7).setCellValue(dataList.get(i).getScreenNum());
            row.createCell(8).setCellValue(dataList.get(i).getAdsTypeId());
            row.createCell(9).setCellValue(dataList.get(i).getAdsTypeName());
            row.createCell(10).setCellValue("");
            row.createCell(11).setCellValue("");
            row.createCell(12).setCellValue("");
        }
        String fileName = "监播上传模板_"+ BaseUtils.getUUID()+".xlsx";
        String floder = config.rootPath+config.reportPath;
        BaseUtils.createFolder(floder);
        String filePath = floder+fileName;
        try {
            FileOutputStream outStream = new FileOutputStream(filePath);
            workBook.write(outStream);
            outStream.flush();
            outStream.close();
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }

    public OrderMonitor queryMonitor(OrderMonitor monitor) {
        return orderMonitorDao.queryMonitor(monitor);
    }

    public boolean updateExcel(OrderMonitor monitor) {
        return !ObjectUtils.isEmpty(orderMonitorDao.updateExcel(monitor));
    }
    public boolean insertExcel(OrderMonitor monitor) {
        return !ObjectUtils.isEmpty(orderMonitorDao.insertExcel(monitor));
    }
    public boolean saveExcel(OrderMonitor excelP, OrderMonitor fromP) {
        excelP.setTime(fromP.getTime());
        excelP.setOrderId(fromP.getOrderId());
        //查询该订单下是否有该点位。
        OrderMonitor poi = orderMonitorDao.queryOrderPoi(excelP);
        if (ObjectUtils.isEmpty(poi)){
            return true;
        }
        OrderMonitor monitor = this.queryMonitor(excelP);
        if (!ObjectUtils.isEmpty(monitor)){
            return this.updateExcel(excelP);
        }else{
            return this.insertExcel(excelP);
        }


    }

    public List<OrderMonitor> query(PoiPrice poiQuery) {
        return orderMonitorDao.query(poiQuery);
    }

    public Long total(PoiPrice poiQuery) {
        return orderMonitorDao.total(poiQuery);
    }

    public BaseResponse downMonitorPoi(PoiPrice poiQuery) {
        OrderInfo info = orderInfoService.getOrderById(poiQuery.getOrderId());
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.PAY_FAIL, "订单不存在！");
        }
        List<OrderMonitor> dataList = orderMonitorDao.getMonitor(poiQuery);
        //创建工作簿
        XSSFWorkbook workBook = new XSSFWorkbook();
        //创建sheet`
        XSSFSheet sheet = workBook.createSheet();
        workBook.setSheetName(0,"监播点位表");
        XSSFRow titleRow = sheet.createRow(0);
        String [] cellTitle;
        cellTitle = new String[]{"点位编号","设备编号","点位名称", "点位地址", "省", "市", "区","屏幕数","投放方式ID","投放方式","展现量","监播日期"};
        for(int i=0;i<cellTitle.length;i++){
            titleRow.createCell(i).setCellValue(cellTitle[i]);
        }
        try {
            for (int i=0;i<dataList.size();i++){
                XSSFRow row = sheet.createRow(i+1);
                OrderMonitor data = dataList.get(i);
                row.createCell(0).setCellValue(data.getPoiId());
                row.createCell(1).setCellValue(data.getDeviceId());
                row.createCell(2).setCellValue(data.getPoiName());
                row.createCell(3).setCellValue(data.getPoiAddress());
                row.createCell(4).setCellValue(data.getProvince());
                row.createCell(5).setCellValue(data.getCity());
                row.createCell(6).setCellValue(data.getCounty());
                row.createCell(7).setCellValue(data.getScreenNum());
                row.createCell(8).setCellValue(data.getAdsTypeId());
                row.createCell(9).setCellValue(data.getAdsTypeName());
                row.createCell(10).setCellValue(data.getShowNumber()==null?"":data.getShowNumber()+"");
  /*              row.createCell(11).setCellValue(data.getTouchNumber()==null?"":data.getTouchNumber()+"");
                row.createCell(12).setCellValue(data.getUrl()==null?"":data.getUrl());*/
                row.createCell(11).setCellValue(data.getTime());
            }
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        String fileName = "监播数据_"+ BaseUtils.getUUID()+".xlsx";
        String floder = config.rootPath+config.reportPath;
        BaseUtils.createFolder(floder);
        String filePath = floder+fileName;
        try {
            FileOutputStream outStream = new FileOutputStream(filePath);
            workBook.write(outStream);
            outStream.flush();
            outStream.close();
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }

    public OrderMonitor monitorCount(PoiPrice poiQuery) {
        OrderMonitor poi = orderMonitorDao.monitorPoiCount(poiQuery);
        OrderMonitor play= orderMonitorDao.monitorPlayCount(poiQuery);
        OrderMonitor result = new OrderMonitor();
        if (ObjectUtils.isEmpty(play)) {
            result.setShowNumber(0);
            result.setTouchNumber(0);
        }else{
            result.setShowNumber(play.getShowNumber());
            result.setTouchNumber(play.getTouchNumber());
        }
        result.setPoiCount(poi.getPoiCount());
        result.setScreenCount(poi.getScreenCount());
        return result;
    }


    public BaseResponse downMonitorPoiCount(PoiPrice poiQuery) {
        OrderInfo info = orderInfoService.getOrderById(poiQuery.getOrderId());
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.PAY_FAIL, "订单不存在！");
        }
        List<OrderMonitor> dataList = orderMonitorDao.getMonitor(poiQuery);
        //创建工作簿
        XSSFWorkbook workBook = new XSSFWorkbook();
        //创建sheet`
        XSSFSheet sheet = workBook.createSheet();
        workBook.setSheetName(0,"监播点位表");
        XSSFRow titleRow = sheet.createRow(0);
        String [] cellTitle;
        cellTitle = new String[]{"点位编号","设备编号","点位名称", "点位地址", "省", "市", "区","屏幕数","投放方式ID","投放方式","展现量","监播日期"};
        for(int i=0;i<cellTitle.length;i++){
            titleRow.createCell(i).setCellValue(cellTitle[i]);
        }
        try {
            for (int i=0;i<dataList.size();i++){
                XSSFRow row = sheet.createRow(i+1);
                OrderMonitor data = dataList.get(i);
                row.createCell(0).setCellValue(data.getPoiId());
                row.createCell(1).setCellValue(data.getDeviceId());
                row.createCell(2).setCellValue(data.getPoiName());
                row.createCell(3).setCellValue(data.getPoiAddress());
                row.createCell(4).setCellValue(data.getProvince());
                row.createCell(5).setCellValue(data.getCity());
                row.createCell(6).setCellValue(data.getCounty());
                row.createCell(7).setCellValue(data.getScreenNum());
                row.createCell(8).setCellValue(data.getAdsTypeId());
                row.createCell(9).setCellValue(data.getAdsTypeName());
                row.createCell(10).setCellValue(data.getShowNumber()==null?"":data.getShowNumber()+"");
  /*              row.createCell(11).setCellValue(data.getTouchNumber()==null?"":data.getTouchNumber()+"");
                row.createCell(12).setCellValue(data.getUrl()==null?"":data.getUrl());*/
                row.createCell(11).setCellValue(data.getTime());
            }
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        String fileName = "监播数据_"+ BaseUtils.getUUID()+".xlsx";
        String floder = config.rootPath+config.reportPath;
        BaseUtils.createFolder(floder);
        String filePath = floder+fileName;
        try {
            FileOutputStream outStream = new FileOutputStream(filePath);
            workBook.write(outStream);
            outStream.flush();
            outStream.close();
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }

    public OrderMonitor queryProgress(String orderId) {
        //查询出,总投放点位数,屏幕数,触达数
        OrderMonitor orderMonitor = orderMonitorDao.queryShowProgress(orderId);
        if(orderMonitor==null){
            orderMonitor = new OrderMonitor();
            orderMonitor.setShowNumber(0);
        }
        OrderMonitor poiCount = orderMonitorDao.queryPoiProgress(orderId);
        if(poiCount!=null){
            orderMonitor.setPoiCount(poiCount.getPoiCount()==null?0:poiCount.getPoiCount());
            orderMonitor.setScreenCount(poiCount.getScreenCount()==null?0:poiCount.getScreenCount());
        }
        //查询订单信息
        OrderInfo orderInfo = orderInfoService.getOrderById(orderId);
        //投放天数,OrderDay,消耗金额,consumeMoney
        orderMonitor.setConsumeMoney(orderInfo.getConsumeMoney()==null?"0":orderInfo.getConsumeMoney());
        //已投放天数
        Date date1 = BaseUtils.parseDate(orderInfo.getStartTime(), "yyyy-MM-dd");
        Date date2 = new Date();
        Date date3 = BaseUtils.parseDate(orderInfo.getEndTime(), "yyyy-MM-dd");
        orderMonitor.setOrderDay((int) ((date3.getTime() - date1.getTime())/(1000L*3600L*24L))+1);
        int consumeDay = (int) ((date2.getTime() - date1.getTime())/(1000L*3600L*24L));
        //已经在投放了
        if(consumeDay>0){
            if(consumeDay>=orderMonitor.getOrderDay()){
                consumeDay = orderMonitor.getOrderDay();
            }
            orderMonitor.setConsumeDay(consumeDay);
        }else{
            orderMonitor.setConsumeDay(0);
        }
        return orderMonitor;
    }

    public void updateShow(OrderMonitor monitor) {
        orderMonitorDao.updateShow(monitor);
    }

    public boolean SysNoticeInsert(String orderId,String time) {
        orderMonitorDao.deleteMonitor(orderId,time);
        return !ObjectUtils.isEmpty(orderMonitorDao.SysNoticeInsert(orderId,time));
    }
}
