package com.ifacebox.web.modules.resource.poi.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.resource.adtype.service.AdsTypeInfoService;
import com.ifacebox.web.modules.resource.industry.model.IndustryInfo;
import com.ifacebox.web.modules.resource.industry.service.IndustryInfoService;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.poi.service.PoiResourceService;
import com.ifacebox.web.modules.resource.price.service.PoiPriceService;
import com.ifacebox.web.modules.resource.price.service.PriceRuleRunnable;
import com.ifacebox.web.modules.resource.price.service.PriceRuleService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.resource.utils.POIReadUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.List;

@Controller
public class PoiResourceController extends BaseViewController {

    @Resource
    public PoiResourceService poiResourceService;
    @Resource
    public PriceRuleService priceRuleService;
    @Resource
    public AdsTypeInfoService adsTypeInfoService;
    @Resource
    public PoiPriceService poiPriceService;
    @Resource
    public OsConfig config;

    @GetMapping("/views/resource/effective_poi.html")
    public ModelAndView effectivePoi(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/resource/effective_poi");
        return modelAndView;
    }

    @GetMapping("/views/resource/poi_info.html")
    public ModelAndView info(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/resource/poi_info");
        return modelAndView;
    }

    @GetMapping("/views/resource/poi_distribution.html")
    public ModelAndView distribution(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/resource/poi_distribution");
        return modelAndView;
    }

    @GetMapping("/resource/poi/info.json")
    @ResponseBody
    public ModelResponse<List<PoiInfo>> list(@UserAgentRequest UserAgent userAgent, PoiInfo poiQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        poiQuery = PoiInfo.getCity(poiQuery);
        return new ModelResponse<>(StatusResponse.SUCCESS, poiResourceService.total(poiQuery), poiResourceService.query(poiQuery));
    }

    @PostMapping ("/resource/poi/down.json")
    @ResponseBody
    public BaseResponse down(@UserAgentRequest UserAgent userAgent, PoiInfo poiQuery){
        String fileName = "POI点位表-"+BaseUtils.getUUID()+".xlsx";
        try {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        poiQuery = PoiInfo.getCity(poiQuery);
        List<PoiInfo> dataList = poiResourceService.downData(poiQuery);
        //创建工作簿
        XSSFWorkbook workBook = new XSSFWorkbook();
        //创建sheet
        XSSFSheet sheet = workBook.createSheet();
        workBook.setSheetName(0,"POI信息");
        XSSFRow titleRow = sheet.createRow(0);
        String [] cellTitle = {"点位编号","终端编号","媒体方","行业","场景","点位名称","点位地点","省份","城市","区/县","经度","纬度","屏幕数量","标签&属性","点位状态"};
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
            row.createCell(14).setCellValue(dataList.get(i).getPoiStatus());
        }
            String floder = config.rootPath+config.reportPath;
            BaseUtils.createFolder(floder);
            String filePath = floder+fileName;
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

    @RequestMapping(value = "/report/download.json", method = RequestMethod.GET)
    @ResponseBody
    public void download(HttpServletRequest request, HttpServletResponse response){
        String fileName = request.getParameter("fileName");
        String folder = config.rootPath+config.reportPath;
        BaseUtils.createFolder(folder);
        BufferedInputStream bis = null;
        BufferedOutputStream bos = null;
        try {
            File file = new File(folder+fileName);
            response.setContentType("application/octet-stream;charset=utf-8");
            response.setHeader("Content-disposition", "attachment; filename=" + new String(file.getName().getBytes("gbk"), "iso8859-1"));
            response.setHeader("Content-Length", String.valueOf(file.length()));
            bis = new BufferedInputStream(new FileInputStream(file));
            bos = new BufferedOutputStream(response.getOutputStream());
            byte[] buff = new byte[2048];
            int bytesRead;
            while (-1 != (bytesRead = bis.read(buff, 0, buff.length))){
                bos.write(buff, 0, bytesRead);
            }
        }catch (Exception ignored){

        }finally {
            if (bis != null) {
                try {
                    bis.close();
                } catch (Exception ignored) {

                }
            }
            if (bos != null) {
                try {
                    bos.close();
                } catch (Exception ignored) {

                }
            }
        }
    }
    @PostMapping("/resource/poi/save.json")
    @ResponseBody
    public BaseResponse save(@RequestParam("file") MultipartFile multipartFile, @UserAgentRequest UserAgent userAgent, PoiInfo fromP) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if (multipartFile.isEmpty()) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "请先上传文件！");
        }
        String fileName = multipartFile.getOriginalFilename();
        String fileExt = null;
        if (fileName!=null){
            fileExt = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
        }
        if (!".xlsx".equals(fileExt)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "上传格式错误！非.xlsx文件！");
        }
        fileName = BaseUtils.getUUID() + fileExt;
        //文件目录不存在
        String excelFolderPath = config.rootPath + config.poiPath + BaseUtils.getFolder();
        if (!BaseUtils.createFolder(excelFolderPath)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "创建文件夹异常！");
        }
        //转存文件
        String filePath = excelFolderPath + fileName;
        try {
            multipartFile.transferTo(new File(filePath));
        } catch (Exception e) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "转存文件异常！");
        }
        String titles[] = {"设备ID","点位名称(必填)","点位地址(必填)","省(必填)","市(必填)","区(必填)","经度","纬度","屏幕数(必填)","标签","点位状态(必填)"};
        if(!POIReadUtils.isQualified(titles,filePath)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "请使用正确模板进行选点！");
        }
        List<PoiInfo> list = POIReadUtils.getPoiByExcel(filePath);
        if (list.size() == 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "导入文件中，无点位信息！");
        }
        for (PoiInfo excelP : list) {
            if(ObjectUtils.isEmpty(excelP.getPoiName())
               ||ObjectUtils.isEmpty(excelP.getPoiAddress())
               ||ObjectUtils.isEmpty(excelP.getProvince())
               ||ObjectUtils.isEmpty(excelP.getCity())
               ||ObjectUtils.isEmpty(excelP.getCounty())
               ||ObjectUtils.isEmpty(excelP.getPoiStatus())
               ||ObjectUtils.isEmpty(excelP.getScreenNum())){
                continue;
            }
            if (!poiResourceService.saveExcel(excelP, fromP)){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "导入异常！请重试！");
            }
        }
        //更新标签库
        poiResourceService.updateLabel();
        //更新定价
        Thread thread = new Thread(new PriceRuleRunnable(priceRuleService,adsTypeInfoService,poiResourceService,poiPriceService));
        thread.start();
        traceLoggerService.addTraceLogger(userAgent, "导入点位成功！" + filePath);
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @PostMapping("/resource/poi/edit.json")
    @ResponseBody
    public BaseResponse edit(@RequestParam("file") MultipartFile multipartFile, @UserAgentRequest UserAgent userAgent, PoiInfo fromP) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if (!multipartFile.isEmpty()) {
            String fileName = multipartFile.getOriginalFilename();
            String fileExt = null;
            if (fileName!=null){
                fileExt = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
            }
            fileName = fromP.getPoiId() + fileExt;
            //文件目录不存在
            String excelFolderPath = "poiPhoto/" + BaseUtils.getFolder();
            if (!BaseUtils.createFolder(config.rootPath + excelFolderPath)) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "创建文件夹异常！");
            }
            //转存文件
            String filePath = excelFolderPath + fileName;
            try {
                multipartFile.transferTo(new File(config.rootPath +filePath));
            } catch (Exception e) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "转存文件异常！");
            }
            fromP.setFilePath(filePath);
            if (!poiResourceService.updatePoiPhoto(fromP)){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "点位照片异常！请重试！");
            }
        }
        PoiInfo info = poiResourceService.queryByPoiId(fromP.getPoiId());
        if (info==null) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "点位不存在！");
        }
        if (!poiResourceService.updatePoi(fromP)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "点位更新异常！请重试！");
        }
        traceLoggerService.addTraceLogger(userAgent, "更新点位成功！");
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @DeleteMapping("/resource/poi/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestBody Integer[] id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (!poiResourceService.delete(id)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @PostMapping("/resource/poi/pl_delete.json")
    @ResponseBody
    public BaseResponse plDelete(@UserAgentRequest UserAgent userAgent, @RequestBody PoiInfo poiInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (!poiResourceService.plDelete(poiInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @GetMapping("/resource/poi/label/root.json")
    @ResponseBody
    public ModelResponse<List<PoiInfo>> root(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, poiResourceService.queryLabelRoot());
    }

    @GetMapping("/resource/poi/label/list.json")
    @ResponseBody
    public ModelResponse<List<PoiInfo>> scene(@UserAgentRequest UserAgent userAgent, HttpServletRequest request) {
        String parentId = request.getParameter("parentId");
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS,poiResourceService.queryByLabelList(parentId));
    }
}
