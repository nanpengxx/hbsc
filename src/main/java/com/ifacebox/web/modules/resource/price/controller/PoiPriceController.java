package com.ifacebox.web.modules.resource.price.controller;

import ch.qos.logback.core.net.SyslogOutputStream;
import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.adtype.service.AdsTypeInfoService;
import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import com.ifacebox.web.modules.resource.media.service.MediaResourceService;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.poi.service.PoiResourceService;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.resource.price.service.PoiPriceService;
import com.ifacebox.web.modules.resource.progress.model.Progress;
import com.ifacebox.web.modules.resource.progress.service.ProgressService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class PoiPriceController extends BaseViewController{
    @Resource
    public PoiPriceService poiPriceService;
    @Resource
    public PoiResourceService poiResourceService;
    @Resource
    public AdsTypeInfoService adsTypeInfoService;
    @Resource
    public ProgressService progressService;
    @Resource
    public MediaResourceService mediaResourceService;
    @Resource
    public OsConfig config;

    @GetMapping("/views/resource/price_info.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/resource/price_info");
        return modelAndView;
    }

    @GetMapping("/resource/price/list.json")
    @ResponseBody
    public ModelResponse<List<PoiPrice>> list(@UserAgentRequest UserAgent userAgent, PoiPrice poiPriceQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        poiPriceQuery = PoiPrice.getCity(poiPriceQuery);
        return new ModelResponse<>(StatusResponse.SUCCESS, poiPriceService.total(poiPriceQuery), poiPriceService.queryPrice(poiPriceQuery));
    }

    @PostMapping ("/resource/price/down.json")
    @ResponseBody
    public BaseResponse down(@UserAgentRequest UserAgent userAgent, PoiPrice poiQuery, HttpServletResponse response){
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        poiQuery = PoiPrice.getCity(poiQuery);
        int total = poiPriceService.excelTotal(poiQuery);
        int success = 0;
        List<PoiPrice> dataList = new ArrayList<PoiPrice>();
        //查询有哪些媒体广告位，旗的广告位
        List<MediaInfo> mediaList =  mediaResourceService.queryNode();
        List<AdsTypeInfo> adsTypeInfoList = adsTypeInfoService.queryByParentId(AdsTypeInfo.INIT_PARENT_ID);
        Map<String,String> adsTypeMap = new HashMap<>();
        for (AdsTypeInfo adsType:adsTypeInfoList){
            adsTypeMap.put(adsType.getId(),adsType.getTitle());
        }
        //全部广告类型集合
        Map<String,List<AdsTypeInfo>> adslotMap = new HashMap<>();
        for (MediaInfo mediaInfo:mediaList){
            List<AdsTypeInfo> adslotType = adsTypeInfoService.queryByMedia(mediaInfo.getMediaId());
            adslotMap.put(mediaInfo.getMediaId(),adslotType);
        }
        //点位表
        List<PoiPrice> list = poiResourceService.downPriceData(poiQuery);
        //遍历点位点位
        for (PoiPrice poi:list){
            //该点位的媒体是否创建广告位
            if (adslotMap.containsKey(poi.getMediaId())){
                List<AdsTypeInfo> adslotList = adslotMap.get(poi.getMediaId());
                for (AdsTypeInfo adslot:adslotList){
                    //是否存在
                    PoiPrice initPrice = new PoiPrice(poi,adslot.getParentId(),adsTypeMap.get(adslot.getParentId()),adslot.getId(),adslot.getTitle(),null);
                    //是否存在定价
                    PoiPrice priceInfo = poiPriceService.queryById(poi.getPoiId(),adslot.getId());
                    if (!ObjectUtils.isEmpty(priceInfo)){
                        initPrice.setPrice(priceInfo.getPrice());
                        initPrice.setUpdateUser(priceInfo.getUpdateUser());
                        initPrice.setUpdateTime(priceInfo.getUpdateTime());
                    }
                    dataList.add(initPrice);
                    success++;
                    progressService.jobLog(new Progress(poiQuery.getJobId(), Progress.STATUS_ING,BaseUtils.getProgress(success,total),"点位定价导出中"));
                }
            }else{
                dataList.add(poi);
                progressService.jobLog(new Progress(poiQuery.getJobId(), Progress.STATUS_ING,BaseUtils.getProgress(success,total),"点位定价导出中"));
            }
        }
        //创建工作簿
        XSSFWorkbook workBook = new XSSFWorkbook();
        //创建sheet
        XSSFSheet sheet = workBook.createSheet();
        workBook.setSheetName(0,"POI定价");
        XSSFRow titleRow = sheet.createRow(0);
        String [] cellTitle = {"点位编号","设备编号","媒体方","行业","场景","点位名称","点位地址","省","市","区","经度","纬度","屏幕数量","标签&属性","广告类型","广告位","定价(单屏/天)"};
        for(int i=0;i<cellTitle.length;i++){
            titleRow.createCell(i).setCellValue(cellTitle[i]);
        }
        for (int i=0;i<dataList.size();i++){
            XSSFRow row = sheet.createRow(i+1);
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
            row.createCell(13).setCellValue(dataList.get(i).getPoiLabel());
            row.createCell(14).setCellValue(dataList.get(i).getAdsTypeName());
            row.createCell(15).setCellValue(dataList.get(i).getAdslotName());
            row.createCell(16).setCellValue(dataList.get(i).getPrice()==null?"":dataList.get(i).getPrice()+"");
        }
        String fileName = "POI点位定价表-"+ BaseUtils.getUUID()+".xlsx";
        String floder = config.rootPath+config.reportPath;
        BaseUtils.createFolder(floder);
        String filePath = floder+fileName;
        try {
            FileOutputStream outStream = new FileOutputStream(new File(filePath));
            workBook.write(outStream);
            outStream.flush();
            outStream.close();
        }catch (Exception e){
            progressService.jobLog(new Progress(poiQuery.getJobId(), Progress.STATUS_FAIL,BaseUtils.getProgress(success,total),"文件导出异常！"));
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        progressService.jobLog(new Progress(poiQuery.getJobId(), Progress.STATUS_SUCCESS,BaseUtils.getProgress(success,total),fileName));
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }

    //点位定价
    @PutMapping("/resource/price/save.josn")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated PoiPrice poiPrice) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //点位是否存在
        if (ObjectUtils.isEmpty(poiResourceService.queryByPoiId(poiPrice.getPoiId()))){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "点位不存在！");
        }
        //广告位是否存在
        if (ObjectUtils.isEmpty(adsTypeInfoService.queryById(poiPrice.getAdslotId()))){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "广告位不存在！");
        }
        poiPrice.setUpdateUser(userAgent.getMasterUser().getUsername());
        if (poiPriceService.save(poiPrice)){
            traceLoggerService.addTraceLogger(userAgent, "定价成功！【{}】", poiPrice.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PutMapping("/resource/price/bulkPricingSave.josn")
    @ResponseBody
    public BaseResponse bulkPricingSave(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated PoiPrice poiPrice) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //广告类型是否存在
        if (ObjectUtils.isEmpty(adsTypeInfoService.queryById(poiPrice.getAdsTypeId()))){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "广告类型不存在！");
        }
        //该广告类型下没有创建广告位
        List<AdsTypeInfo> adslotList = adsTypeInfoService.queryByParentId(poiPrice.getAdsTypeId());
        if (ObjectUtils.isEmpty(adslotList)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "广告类型下未创建媒体广告位！");
        }
        poiPrice = PoiPrice.getCity(poiPrice);
        //获取总批量操作的total
        int total = poiPriceService.getBulkPricingTotal(adslotList,poiPrice);
        int success = 0;
        //是否选择了单个广告位进行设置
        if (ObjectUtils.isEmpty(poiPrice.getAdslotId())){
            for (AdsTypeInfo adslot : adslotList) {
                poiPrice.setMediaId(adslot.getMediaId());
                List<PoiPrice> poiList = poiResourceService.bulkPricingList(poiPrice);
                for (PoiPrice poi : poiList) {
                    if (!poiPriceService.save(new PoiPrice(poi.getPoiId(), adslot.getId(), poiPrice.getPrice(), userAgent.getMasterUser().getUsername()))) {
                        progressService.jobLog(new Progress(poiPrice.getJobId(), Progress.STATUS_FAIL,BaseUtils.getProgress(success,total),"定价操作失败！"));
                        return new BaseResponse(StatusResponse.SAVE_FAIL, "定价失败！");
                    } else {
                        success++;
                        progressService.jobLog(new Progress(poiPrice.getJobId(), Progress.STATUS_ING, BaseUtils.getProgress(success,total),"定价中"));
                    }
                }
            }
        }else{
            AdsTypeInfo adslotInfo = adsTypeInfoService.queryById(poiPrice.getAdslotId());
            poiPrice.setMediaId(adslotInfo.getMediaId());
            List<PoiPrice> poiList = poiResourceService.bulkPricingList(poiPrice);
            for (PoiPrice poi:poiList){
                if(!poiPriceService.save(new PoiPrice(poi.getPoiId(), poiPrice.getAdslotId(), poiPrice.getPrice(), userAgent.getMasterUser().getUsername()))){
                    progressService.jobLog(new Progress(poiPrice.getJobId(),Progress.STATUS_FAIL,BaseUtils.getProgress(success,total),"定价中"));
                    return new BaseResponse(StatusResponse.SAVE_FAIL, "定价失败！");
                }else{
                    success++;
                    progressService.jobLog(new Progress(poiPrice.getJobId(),Progress.STATUS_ING,BaseUtils.getProgress(success,total),"定价中"));
                }
            }
        }
        progressService.jobLog(new Progress(poiPrice.getJobId(),Progress.STATUS_SUCCESS,BaseUtils.getProgress(success,total),"批量定价操作成功！"));
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    public static void main(String[] args) {
        int i = 1002;
        int totla = 45244;
        System.out.println((double)i/totla);
    }
}
