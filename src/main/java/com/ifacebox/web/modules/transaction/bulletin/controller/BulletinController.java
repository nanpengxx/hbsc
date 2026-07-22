package com.ifacebox.web.modules.transaction.bulletin.controller;

import com.alibaba.excel.EasyExcel;
import com.ifacebox.web.admin.controller.BaseController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.transaction.bulletin.model.BulletinData;
import com.ifacebox.web.modules.transaction.bulletin.model.PoiInfoDown;
import com.ifacebox.web.modules.transaction.bulletin.service.BulletinService;
import com.ifacebox.web.modules.transaction.bulletin.utils.FileUtil;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Controller
public class BulletinController extends BaseController {
    @Resource
    public BulletinService bulletinService;
    @Resource
    public OrderInfoService orderInfoService;
    @Resource
    public OsConfig config;

    public static String specialCity = "北京,上海,天津,重庆";

    @GetMapping("/views/transaction/bulletin_order.html")
    public ModelAndView html(@UserAgentRequest UserAgent userAgent){
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/bulletin/bulletin_order");
        return modelAndView;
    }


    @GetMapping("/views/transaction/bulletin_index.html")
    public ModelAndView index(@UserAgentRequest UserAgent userAgent,@RequestParam String orderId){
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        OrderInfo orderInfo = orderInfoService.getOrderById(orderId);
        modelAndView.addObject("orderInfo",orderInfo);
        modelAndView.setViewName("views/transaction/bulletin/bulletin_index");
        return modelAndView;
    }

    @GetMapping("/views/transaction/operate_order.html")
    public ModelAndView operateOrder(@UserAgentRequest UserAgent userAgent){
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/bulletin/operate_order");
        return modelAndView;
    }

    @GetMapping("/views/transaction/operate_terminal.html")
    public ModelAndView operateTerminal(@UserAgentRequest UserAgent userAgent,@RequestParam String orderId){
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        OrderInfo orderInfo = orderInfoService.getOrderById(orderId);
        modelAndView.addObject("orderInfo",orderInfo);
        modelAndView.setViewName("views/transaction/bulletin/operate_terminal");
        return modelAndView;
    }

    @GetMapping("/views/transaction/photo_upload.html")
    public ModelAndView photoUpload(@UserAgentRequest UserAgent userAgent,@RequestParam String orderId,@RequestParam String poiId){
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        OrderInfo orderInfo = orderInfoService.getOrderById(orderId);
        modelAndView.addObject("orderInfo",orderInfo);
        modelAndView.addObject("poiId",poiId);
        modelAndView.addObject("platformProperties", platformManager.getPlatformProperties());
        modelAndView.setViewName("views/transaction/bulletin/photo_upload");
        return modelAndView;
    }

    @GetMapping("/transaction/bulletin/data.json")
    @ResponseBody
    public ModelResponse data(@UserAgentRequest UserAgent userAgent,BulletinData bulletinArg){
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //查询数据
        BulletinData result = bulletinService.getBulletinData(bulletinArg);
        return new ModelResponse<>(StatusResponse.SUCCESS,result);
    }

    @GetMapping("/transaction/bulletin/map_data.json")
    @ResponseBody
    public ModelResponse mapData(@UserAgentRequest UserAgent userAgent,BulletinData bulletinArg){
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //点击的省直辖,需要查询第三级城市,其他省份查二级城市
        if(Arrays.asList(specialCity.split(",")).contains(bulletinArg.getProvince())){
            return new ModelResponse<>(StatusResponse.SUCCESS,bulletinService.getMapData(bulletinArg,true));
        }else{
            return new ModelResponse<>(StatusResponse.SUCCESS,bulletinService.getMapData(bulletinArg,false));
        }
    }

    @GetMapping("/transaction/bulletin/all_order.json")
    @ResponseBody
    public ModelResponse<List<OrderInfo>> allOrder(OrderInfo orderInfo) {
        return new ModelResponse<>(StatusResponse.SUCCESS, bulletinService.getAllOrder(orderInfo));
    }

    @GetMapping("/transaction/bulletin/all_terminal.json")
    @ResponseBody
    public ModelResponse<List<PoiInfo>> allTerminal(PoiInfo poiInfo) {
        return new ModelResponse<>(StatusResponse.SUCCESS, bulletinService.getAllTerminal(poiInfo));
    }

    @PostMapping("/transaction/bulletin/file_upload.json")
    @ResponseBody
    public BaseResponse upload(@RequestParam("file") MultipartFile multipartFile,PoiInfo poiInfo) throws IOException {
        //转存文件
        try {
            String fileName = multipartFile.getOriginalFilename();
            String fileExt = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
            String folder = config.photoPath+poiInfo.getOrderId()+"/"+poiInfo.getPoiId()+"/";
            FileUtil.createFolder(config.rootPath+folder);
            multipartFile.transferTo(new File(config.rootPath+folder+poiInfo.getId()+fileExt));
            poiInfo.setFilePath(folder+poiInfo.getId()+fileExt);
        }catch (Exception e){
            return new BaseResponse(StatusResponse.EXCEPTION,e.getMessage());
        }
        //入库
        if(bulletinService.savePhoto(poiInfo)){
            return new BaseResponse(StatusResponse.SUCCESS,poiInfo.getId());
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @DeleteMapping("/transaction/bulletin/file_delete.json")
    @ResponseBody
    public BaseResponse photoDel(@RequestParam String id) {
        PoiInfo poiInfo = bulletinService.queryPhotoById(id);
        if(ObjectUtils.isEmpty(poiInfo)){
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            if(FileUtil.delFile(config.rootPath+poiInfo.getFilePath())){
                if(bulletinService.deletePhoto(id)){
                    return new BaseResponse(StatusResponse.SUCCESS);
                }else{
                    return new BaseResponse(StatusResponse.DELETE_FAIL,"数据库删除失败!");
                }
            }else{
                return new BaseResponse(StatusResponse.DELETE_FAIL,"文件删除失败!");
            }
        }
    }

    @PostMapping("/transaction/bulletin/file_list.json")
    @ResponseBody
    public ModelResponse photoList(PoiInfo poiInfo) {
        return new ModelResponse<>(StatusResponse.SUCCESS,bulletinService.queryPhoto(poiInfo));
    }

    @PostMapping("/transaction/bulletin/file_status.json")
    @ResponseBody
    public BaseResponse fileStatus(PoiInfo poiInfo) {
        if(bulletinService.photoStatus(poiInfo)){
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PostMapping("/transaction/bulletin/down.json")
    @ResponseBody
    public BaseResponse down(@UserAgentRequest UserAgent userAgent, BulletinData bulletinArg){
        String fileName = "点位-"+ BaseUtils.getUUID()+".xlsx";
        try {
            if (!permissionManager.hasPermission(userAgent)) {
                return new ModelResponse<>(StatusResponse.LOGOUT);
            }
            String floder = config.rootPath + config.reportPath;
            BaseUtils.createFolder(floder);
            String filePath = floder + fileName;
            List<PoiInfoDown> poiInfos=bulletinService.getPoiList(bulletinArg);
            EasyExcel.write(filePath, PoiInfoDown.class).sheet("点位").doWrite(poiInfos);
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse(StatusResponse.EXCEPTION,"文件导出异常！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,fileName);
    }
}
