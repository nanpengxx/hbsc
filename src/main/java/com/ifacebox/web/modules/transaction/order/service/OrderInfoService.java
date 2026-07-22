package com.ifacebox.web.modules.transaction.order.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.master.dao.MasterUserAgentBindDao;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.resource.adtype.dao.AdsTypeDao;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.resource.progress.model.Progress;
import com.ifacebox.web.modules.resource.progress.service.ProgressService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.transaction.order.dao.OrderInfoDao;
import com.ifacebox.web.modules.transaction.order.dao.OrderMonitorDao;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.model.OrderMonitor;
import org.apache.ibatis.annotations.Param;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import javax.annotation.Resource;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

@Service
public class OrderInfoService {
    @Resource
    public OrderInfoDao orderInfoDao;
    @Resource
    public ProgressService progressService;
    @Resource
    public OsConfig config;
    @Resource
    public AdsTypeDao adsTypeDao;
    @Resource
    public MasterUserService masterUserService;
    @Resource
    public OrderMonitorDao orderMonitorDao;
    @Resource
    public MasterUserAgentBindDao masterUserAgentBindDao;

    public boolean save(OrderInfo orderInfo, UserAgent userAgent) {
        String time = orderInfo.getStartTime();
        orderInfo.setStartTime(time.split(OrderInfo.TIME_SPLIT)[0]);
        orderInfo.setEndTime(time.split(OrderInfo.TIME_SPLIT)[1]);
        orderInfo.setOrderId(this.getOrderId());
        orderInfo.setCreateUser(userAgent.getMasterUser().getUsername());
        return !ObjectUtils.isEmpty(orderInfoDao.save(orderInfo));
    }

    @Transactional
    public boolean edit(OrderInfo orderInfo) {
        String time = orderInfo.getStartTime();
        orderInfo.setStartTime(time.split(OrderInfo.TIME_SPLIT)[0]);
        orderInfo.setEndTime(time.split(OrderInfo.TIME_SPLIT)[1]);
        //该订单需要重新进入审核;
        return !ObjectUtils.isEmpty(orderInfoDao.edit(orderInfo));
    }

    public String getOrderId(){
//        SimpleDateFormat simpleDateFormat;
//        simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSSSSSS");
//        Date date = new Date();
//        return simpleDateFormat.format(date);
          while(true){
              Random random = new Random();
              String id = "1"+(random.nextInt(900000000)+100000000);
              if (id.length()==10&&ObjectUtils.isEmpty(getOrderById(id))) {
                  return id;
              }
          }
    };

    public Long total(OrderInfo orderInfo) {
        return orderInfoDao.total(orderInfo);
    }

    public List<OrderInfo> query(OrderInfo orderInfo) {
        return orderInfoDao.query(orderInfo);
    }

    public boolean isPay(String orderId){
        return !ObjectUtils.isEmpty(orderInfoDao.isPay(orderId));
    }

    public OrderInfo getOrderById(String orderId) {
        return orderInfoDao.getOrderById(orderId);
    }

    public List<PoiPrice> getAllOrderPoi(PoiPrice p) {
        return orderInfoDao.getAllOrderPoi(p);
    }

    public Long getAllPoiTotal(PoiPrice p) {
        return orderInfoDao.getAllPoiTotal(p);
    }

    public String getAdsLot(String typeId){
        List<AdsTypeInfo> list = new ArrayList<AdsTypeInfo>();
        if (typeId!=null){
            list = adsTypeDao.queryByParentId(typeId);
        }else{
            list = adsTypeDao.queryAllAdslot();
        }
        String result = null;
        for (AdsTypeInfo adslot:list){
            if (result==null){
                result = "'"+adslot.getId()+"'";
            }else {
                result = result+","+"'"+adslot.getId()+"'";
            }
        }
        return result;
    }

    public Long getManagePoiTotal(PoiPrice p) {
        return orderInfoDao.getManagePoiTotal(p);
    }

    public List<PoiPrice> getManagePoi(PoiPrice p) {
        return orderInfoDao.getManagePoi(p);
    }

    public BaseResponse downManagePoi(PoiPrice poiQuery,MasterUser user) {
        OrderInfo info = this.getOrderById(poiQuery.getOrderId());
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.PAY_FAIL, "订单不存在！");
        }
        poiQuery = PoiPrice.getCity(poiQuery);
        poiQuery.setUserId(user.getId()+"");
        //poiQuery.setAdsTypeId(info.getAdsType());
        List<PoiPrice> dataList = user.getType().equals(MasterUserTypeEnum.TYPE_MEDIA.getType())?orderInfoDao.downMediaManagePoi(poiQuery):orderInfoDao.downManagePoi(poiQuery);
        //创建工作簿
        XSSFWorkbook workBook = new XSSFWorkbook();
        //创建sheet
        XSSFSheet sheet = workBook.createSheet();
        workBook.setSheetName(0,"订单点位表");
        XSSFRow titleRow = sheet.createRow(0);
        String [] cellTitle;
        if(poiQuery.downMedia){
            cellTitle = new String[]{"点位编号","设备编号","媒体方", "行业", "场景", "点位名称", "点位地址", "省", "市", "区", "经度", "纬度", "屏幕数量","标签&属性","投放形式","定价(单屏/天)"};
        }else{
            cellTitle = new String[]{"点位编号","设备编号","行业","场景","点位名称","点位地址","省","市","区","经度","纬度","屏幕数量","标签&属性","投放形式","定价(单屏/天)"};
        }
        for(int i=0;i<cellTitle.length;i++){
            titleRow.createCell(i).setCellValue(cellTitle[i]);
        }
        for (int i=0;i<dataList.size();i++){
            XSSFRow row = sheet.createRow(i+1);
            if (poiQuery.downMedia){
                row.createCell(0).setCellValue(dataList.get(i).getPoiId());
                row.createCell(1).setCellValue(dataList.get(i).getDeviceId());
                row.createCell(2).setCellValue(dataList.get(i).getMediaName());
                row.createCell(3).setCellValue(dataList.get(i).getIndustryName());
                row.createCell(4).setCellValue(dataList.get(i).getSceneName());
                row.createCell(5).setCellValue(dataList.get(i).getPoiName());
                row.createCell(6).setCellValue(dataList.get(i).getPoiAddress());
                row.createCell(7).setCellValue(dataList.get(i).getProvince());
                row.createCell(8).setCellValue(dataList.get(i).getCity());
                row.createCell(9).setCellValue(dataList.get(i).getCounty());
                row.createCell(10).setCellValue(dataList.get(i).getPoiX());
                row.createCell(11).setCellValue(dataList.get(i).getPoiY());
                row.createCell(12).setCellValue(dataList.get(i).getScreenNum());
                row.createCell(12).setCellValue(dataList.get(i).getPoiLabel());
                row.createCell(13).setCellValue(dataList.get(i).getAdsTypeName());
                row.createCell(14).setCellValue(dataList.get(i).getPrice());
            }else{
                row.createCell(0).setCellValue(dataList.get(i).getPoiId());
                row.createCell(1).setCellValue(dataList.get(i).getDeviceId());
                row.createCell(2).setCellValue(dataList.get(i).getIndustryName());
                row.createCell(3).setCellValue(dataList.get(i).getSceneName());
                row.createCell(4).setCellValue(dataList.get(i).getPoiName());
                row.createCell(5).setCellValue(dataList.get(i).getPoiAddress());
                row.createCell(6).setCellValue(dataList.get(i).getProvince());
                row.createCell(7).setCellValue(dataList.get(i).getCity());
                row.createCell(8).setCellValue(dataList.get(i).getCounty());
                row.createCell(9).setCellValue(dataList.get(i).getPoiX());
                row.createCell(10).setCellValue(dataList.get(i).getPoiY());
                row.createCell(11).setCellValue(dataList.get(i).getScreenNum());
                row.createCell(12).setCellValue(dataList.get(i).getPoiLabel());
                row.createCell(13).setCellValue(dataList.get(i).getAdsTypeName());
                row.createCell(14).setCellValue(dataList.get(i).getPrice());
            }
        }
        String fileName = "点位表_"+ BaseUtils.getUUID()+".xlsx";
        String floder = config.rootPath+config.reportPath;
        BaseUtils.createFolder(floder);
        String filePath = floder+fileName;
        try {
            FileOutputStream outStream = new FileOutputStream(filePath);
            workBook.write(outStream);
            outStream.flush();
            outStream.close();
        }catch (Exception e){
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }


    public BaseResponse downAllOrderPoi(PoiPrice poiQuery,MasterUser user) {
        poiQuery = PoiPrice.getCity(poiQuery);
        //poiQuery.setAdsTypeId(info.getAdsType());
        List<PoiPrice> dataList = orderInfoDao.getAllDownOrderPoi(poiQuery);
        //创建工作簿
        XSSFWorkbook workBook = new XSSFWorkbook();
        //创建sheet
        XSSFSheet sheet = workBook.createSheet();
        workBook.setSheetName(0,"可投点位表");
        XSSFRow titleRow = sheet.createRow(0);
        String [] cellTitle;
        cellTitle = new String[]{"点位编号","设备编号", "行业", "场景", "点位名称", "点位地址", "省", "市", "区", "经度", "纬度", "屏幕数量","标签&属性","投放形式","投放标识","定价(单屏/天)","点位状态"};
        for(int i=0;i<cellTitle.length;i++){
            titleRow.createCell(i).setCellValue(cellTitle[i]);
        }
        for (int i=0;i<dataList.size();i++){
            XSSFRow row = sheet.createRow(i+1);
            row.createCell(0).setCellValue(dataList.get(i).getPoiId());
            row.createCell(1).setCellValue(dataList.get(i).getDeviceId());
            row.createCell(2).setCellValue(dataList.get(i).getIndustryName());
            row.createCell(3).setCellValue(dataList.get(i).getSceneName());
            row.createCell(4).setCellValue(dataList.get(i).getPoiName());
            row.createCell(5).setCellValue(dataList.get(i).getPoiAddress());
            row.createCell(6).setCellValue(dataList.get(i).getProvince());
            row.createCell(7).setCellValue(dataList.get(i).getCity());
            row.createCell(8).setCellValue(dataList.get(i).getCounty());
            row.createCell(9).setCellValue(dataList.get(i).getPoiX());
            row.createCell(10).setCellValue(dataList.get(i).getPoiY());
            row.createCell(11).setCellValue(dataList.get(i).getScreenNum());
            row.createCell(12).setCellValue(dataList.get(i).getPoiLabel());
            row.createCell(13).setCellValue(dataList.get(i).getAdsTypeName());
            row.createCell(14).setCellValue(dataList.get(i).getAdsTypeId());
            row.createCell(15).setCellValue(dataList.get(i).getPrice());
            row.createCell(16).setCellValue(dataList.get(i).getPoiStatus());
        }
        String fileName = "可投点位表"+ BaseUtils.getUUID()+".xlsx";
        String floder = config.rootPath+config.reportPath;
        BaseUtils.createFolder(floder);
        String filePath = floder+fileName;
        try {
            FileOutputStream outStream = new FileOutputStream(filePath);
            workBook.write(outStream);
            outStream.flush();
            outStream.close();
        }catch (Exception e){
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }

    public boolean addPoi(String orderId,PoiPrice poi) {
        if(!ObjectUtils.isEmpty(orderInfoDao.findOrderAndPoi(orderId,poi.getPoiId(),poi.getAdsTypeId()))){
            return true;
        }else{
            return !ObjectUtils.isEmpty(orderInfoDao.addPoi(orderId,poi.getPoiId(),poi.getAdsTypeId()));
        }
    }
    public boolean addPoi(String orderId,List<PoiPrice> poiIds) {
        for (PoiPrice poiInfo:poiIds){
            if (!this.addPoi(orderId,poiInfo)) {
                return false;
            }
        }
        return true;
    }

    public boolean delPoi(String orderId,PoiPrice poi) {
        return !ObjectUtils.isEmpty(orderInfoDao.delPoi(orderId,poi.getPoiId(),poi.getAdsTypeId()));
    }

    public boolean delPoi(String orderId, List<PoiPrice> pois) {
        for (PoiPrice poi:pois){
            if (!this.delPoi(orderId,poi)) {
                return false;
            }
        }
        return true;
    }
    //更新订单金额;
    public Long poiNumber(String orderID) {
        return orderInfoDao.poiNumber(orderID);
    }
    @Transactional
    public boolean updateTheoryMoney(String orderId){
        OrderInfo orderInfo = this.getOrderById(orderId);
        //查询该订单是否有选点位
        if(!(this.poiNumber(orderId)==0)){
            Date date1 = BaseUtils.parseDate(orderInfo.startTime, "yyyy-MM-dd");
            Date date2 = BaseUtils.parseDate(orderInfo.endTime, "yyyy-MM-dd");
            int betweenDays = (int) ((date2.getTime() - date1.getTime()) / (1000L*3600L*24L));
            BigDecimal time = new BigDecimal((betweenDays+1)+"");
            BigDecimal sumMoney = null;
            List<PoiInfo> mediaList = orderInfoDao.getMediaByOrder(orderId);
            for(PoiInfo media:mediaList){
                //该媒体下的设备,订单金额.
                BigDecimal money = new BigDecimal(orderInfoDao.getMediaMoney(orderId,media.getMediaId())).multiply(time);
                if(sumMoney==null){
                    sumMoney = money;
                }else{
                    sumMoney = sumMoney.add(money);
                }
                //是否有记录了,没有更新,有则
                if(orderInfoDao.mediaCount(orderId,media.getMediaId())>0){
                    orderInfoDao.updateMediaOrder(orderId,media.getMediaId(),money);
                }else{
                    orderInfoDao.insertMediaOrder(orderId,media.getMediaId(),money);
                }
            }
            return !ObjectUtils.isEmpty(orderInfoDao.updateTheoryMoney(orderId,sumMoney.toString(),time.toString()));
        }else{
            return !ObjectUtils.isEmpty(orderInfoDao.updateTheoryMoney(orderId,"0","0"));
        }
    }

    public boolean delete(String orderId) {
        return !ObjectUtils.isEmpty(orderInfoDao.delete(orderId));
    }

    public boolean deletePoi(String orderId) {
        if(this.poiNumber(orderId)==0){
            return true;
        }
        return !ObjectUtils.isEmpty(orderInfoDao.deletePoi(orderId));
    }

    public boolean bulkpoiSave(String orderId, PoiPrice p) {
        //OrderInfo order = this.getOrderById(orderId);
        p = PoiPrice.getCity(p);
        p.setOrderId(orderId);
        //p.setAdsTypeId(order.getAdsType());
        List<PoiPrice> poiList = orderInfoDao.getBulkPoiList(p);
        int total = poiList.size();
        int success = 0;
        for(PoiPrice poi:poiList){
            if(!this.addPoi(orderId,poi)){
                progressService.jobLog(new Progress(p.getJobId(), Progress.STATUS_FAIL,BaseUtils.getProgress(success,total),"点位定向选择失败！"));
                return false;
            }
            success++;
            progressService.jobLog(new Progress(p.getJobId(), Progress.STATUS_ING,BaseUtils.getProgress(success,total),"点位定向选择中"));
        }
        progressService.jobLog(new Progress(p.getJobId(), Progress.STATUS_SUCCESS,BaseUtils.getProgress(success,total),"点位定向选择成功！"));
        return true;
    }

    public boolean examine(OrderInfo updateInfo) {
        return !ObjectUtils.isEmpty(orderInfoDao.examine(updateInfo));
    }

    public List<OrderInfo>  queryExamineList(OrderInfo orderInfo) {
        return orderInfoDao.queryExamineList(orderInfo);
    }

    public Long queryExamineTotal(OrderInfo orderInfo) {
        return orderInfoDao.queryExamineTotal(orderInfo);
    }

    public boolean updatePayStatus(OrderInfo orderInfo) {
        return !ObjectUtils.isEmpty(orderInfoDao.updatePayStatus(orderInfo.getOrderId()));
    }

    public boolean queryByMaterial(Integer materialId){
        return orderInfoDao.queryByMaterial(materialId)>0;
    }

    @Transactional
    public boolean insertBonus(OrderInfo orderInfo) {
        //该用户的顶级
        String userName = orderInfo.getCreateUser();
        boolean flag  =true;
        do {
            MasterUser rootUser = masterUserService.queryCreateUserByName(userName);
            //订单广告主的创建用户
            if(rootUser!=null&&(rootUser.getType() == MasterUserTypeEnum.TYPE_YITOU.getType()
                    ||rootUser.getType().equals(MasterUserTypeEnum.TYPE_SALES_DIRECTOR.getType())
                    ||rootUser.getType().equals(MasterUserTypeEnum.TYPE_SALES_VP.getType()))
                    ||rootUser.getType().equals(MasterUserTypeEnum.TYPE_SALES.getType())){
                //如果是易投用户，直接结束掉
                userName = rootUser.getUsername();
                if (rootUser.getType() == MasterUserTypeEnum.TYPE_YITOU.getType()){
                    flag = false;
                }
            }else{
                flag = false;
            }
        }while(flag);


       // 如果广告订单用户，存在上级销售用户，入库订单分利记录
        if (ObjectUtil.isNotEmpty(userName)){
            //跟进创建用户查找渠道代理
            String agentUserName=getAgentUser(orderInfo.getCreateUser());

            //查询出绑定的用户也入库
            orderInfoDao.insertBonus(orderInfo.getOrderId(),userName,agentUserName);
            //绑定的渠道代理分润入库
            List<MasterUser> list=getSellAgent(orderInfo.getCreateUser());
            if(ObjectUtil.isNotEmpty(list)){
                for(MasterUser masterUser:list){
                    orderInfoDao.insertBonus(orderInfo.getOrderId(),userName,masterUser.getUsername());
                }
            }
        }
        return true;
    }

    //查询渠道代理
    public String getAgentUser(String username){
        String agentUserName="";
        Integer userType=0;
        boolean flag  =true;
        do {
            MasterUser rootUser = masterUserService.queryCreateUserByName(username);
            //渠道代理结束
            if(rootUser!=null&&(rootUser.getType() == MasterUserTypeEnum.TYPE_YITOU.getType()||rootUser.getType() == MasterUserTypeEnum.TYPE_SELL_COMMON.getType()||rootUser.getType() == MasterUserTypeEnum.TYPE_SELL_AGENT.getType())){
                if (rootUser.getType() == MasterUserTypeEnum.TYPE_YITOU.getType()){
                    flag = false;
                }
                if (rootUser.getType() == MasterUserTypeEnum.TYPE_SELL_COMMON.getType()){
                    flag = false;
                }
                agentUserName = rootUser.getUsername();
                username=rootUser.getUsername();
                userType=rootUser.getType();
            }else{
                flag = false;
            }
        }while(flag);
        if(userType.equals(MasterUserTypeEnum.TYPE_SELL_COMMON.getType())){
            return agentUserName;
        }
        return "";
    }

    public List<MasterUser> getSellAgent(String username){
        String userId="";
        boolean flag  =true;
        do {
            MasterUser rootUser = masterUserService.queryCreateUserByName(username);
            //渠道代理结束
            if(rootUser!=null&&(rootUser.getType() == MasterUserTypeEnum.TYPE_YITOU.getType()||rootUser.getType() == MasterUserTypeEnum.TYPE_SELL_COMMON.getType()||rootUser.getType() == MasterUserTypeEnum.TYPE_SELL_AGENT.getType())){
                if (rootUser.getType() == MasterUserTypeEnum.TYPE_YITOU.getType()){
                    flag = false;
                }
                //找到其上级一级代理
                if (rootUser.getType() == MasterUserTypeEnum.TYPE_SELL_AGENT.getType()){
                    flag = false;
                }
                //如果是易投用户，直接结束掉
                userId =StrUtil.toString(rootUser.getId());
                username=rootUser.getUsername();
            }else{
                flag = false;
            }
        }while(flag);
        if(StrUtil.isNotEmpty(userId)){
           return  masterUserAgentBindDao.queryByUserId(userId);
        }
        return new ArrayList();
    }

    public Long getMediaManagePoiTotal(PoiPrice p) {
        return orderInfoDao.getMediaManagePoiTotal(p);
    }

    public List<PoiPrice> getMediaManagePoi(PoiPrice p) {
        return orderInfoDao.getMediaManagePoi(p);
    }

    public boolean scheduleExamine(OrderInfo updateInfo) {
        return !ObjectUtils.isEmpty(orderInfoDao.scheduleExamine(updateInfo));
    }

    public boolean salespersonExamine(OrderInfo updateInfo) {
        return !ObjectUtils.isEmpty(orderInfoDao.salespersonExamine(updateInfo));
    }

    public List<OrderInfo> findPlayOrder(String time) {
        return orderInfoDao.findPlayOrder(time);
    }
    @Transactional
    public boolean updateConsume(OrderInfo order, String time) {
        int consumeDay = 0;
        if(order.getConsumeDay()==null){
            Date date1 = BaseUtils.parseDate(order.startTime, "yyyy-MM-dd");
            Date date2 = BaseUtils.parseDate(order.endTime, "yyyy-MM-dd");
            long betweenDays = (date2.getTime() - date1.getTime()) / (1000L*3600L*24L)+1;
            consumeDay = (int)betweenDays;
        }else{
            consumeDay = order.getConsumeDay();
        }
        OrderMonitor monitor = orderMonitorDao.queryShowByTime(order.getOrderId(),time);
        // 订单单日消耗 = 订单支付金额/订单投放日期
        BigDecimal money = new BigDecimal(order.getPayMoney()).divide(new BigDecimal(consumeDay+""),2,BigDecimal.ROUND_HALF_UP);
        //入库消耗记录表
        orderInfoDao.insertConsume(order.getOrderId(),monitor==null?0:monitor.getShowNumber(),money,time);
        //订单表,更新消耗金额
        orderInfoDao.updateConsume(order.getOrderId(),order.getConsumeMoney()==null?money:new BigDecimal(order.getConsumeMoney()).add(money));
        return true;
    }

    public  Long queryByCompanyId(String companyId){
        return orderInfoDao.queryByCompanyId(companyId);
    }

    public  List<OrderInfo> queryTest(List<OrderInfo> orderInfos){
        return orderInfoDao.queryTest(orderInfos);
    }

    public List<OrderInfo> queryTest1(){
        return orderInfoDao.queryTest1();
    }

    public static void main(String[] args) {
        while (true){
            Random random = new Random();
            String id = "1"+(random.nextInt(900000000)+100000000);
            System.out.println(id);
        }
    }
}