package com.ifacebox.web.modules.transaction.order.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.resource.utils.POIReadUtils;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.model.OrderMonitor;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import com.ifacebox.web.modules.transaction.order.service.OrderMonitorService;
import com.ifacebox.web.modules.transaction.order.utils.ReadMonitorUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Controller
public class OrderMonitorController extends BaseViewController {
    @Resource
    public OrderInfoService orderInfoService;
    @Resource
    public OrderMonitorService orderMonitorService;
    @Resource
    public OsConfig config;

    @GetMapping("/views/transaction/monitor_upload.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/order/monitor_upload");
        return modelAndView;
    }

    @GetMapping("/views/transaction/poi_monitor_upload.html")
    public ModelAndView poiExamine(@UserAgentRequest UserAgent userAgent, HttpServletRequest request) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        String orderId = request.getParameter("orderId");
        OrderInfo orderInfo = orderInfoService.getOrderById(orderId);
        modelAndView.addObject("orderInfo",orderInfo);
        modelAndView.setViewName("views/transaction/order/poi_monitor_upload");
        return modelAndView;
    }

    @GetMapping("/views/transaction/monitor_report.html")
    public ModelAndView monitorReport(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/order/monitor_report.html");
        return modelAndView;
    }
    @GetMapping("/views/transaction/order_monitor_report.html")
    public ModelAndView orderMonitorReport(@UserAgentRequest UserAgent userAgent, HttpServletRequest request) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        String orderId = request.getParameter("orderId");
        OrderInfo orderInfo = orderInfoService.getOrderById(orderId);
        modelAndView.addObject("orderInfo",orderInfo);
        modelAndView.setViewName("views/transaction/order/order_monitor_report");
        return modelAndView;
    }

    @PostMapping("/transaction/poi_monitor_down.json")
    @ResponseBody
    public BaseResponse down(@UserAgentRequest UserAgent userAgent, OrderInfo orderInfo){
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return orderMonitorService.downManagePoi(orderInfo.getOrderId());
    }

    @PostMapping("/transaction/poi_monitor_upload.json")
    @ResponseBody
    public BaseResponse save(@RequestParam("file") MultipartFile multipartFile, @UserAgentRequest UserAgent userAgent,OrderMonitor monitor) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if (multipartFile.isEmpty()){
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
        List<OrderMonitor> list = ReadMonitorUtils.getPoiByExcel(filePath);
        if (list.size() == 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "导入文件中，无监播记录！");
        }
        for (OrderMonitor excelP : list) {
           if (!orderMonitorService.saveExcel(excelP,monitor)){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "导入异常！请重试！");
            }
        }
        System.out.println(monitor.getOrderId());
        System.out.println(monitor.getTime());
        orderMonitorService.updateShow(monitor);
        traceLoggerService.addTraceLogger(userAgent, "监播上传成功！" + filePath);
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @GetMapping("/transaction/poi_monitor_query.json")
    @ResponseBody
    public ModelResponse<List<OrderMonitor>> list(@UserAgentRequest UserAgent userAgent, PoiPrice poiQuery,HttpServletRequest request) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        poiQuery.setOrderId(request.getParameter("orderId"));
        poiQuery = PoiPrice.getCity(poiQuery);
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_MEDIA.getType())) {
            poiQuery.setUserId(userAgent.getMasterUser().getId()+"");
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, orderMonitorService.total(poiQuery), orderMonitorService.query(poiQuery));
    }

    @PostMapping("/transaction/poi_monitor_count.json")
    @ResponseBody
    public ModelResponse<OrderMonitor> monitorCount(@UserAgentRequest UserAgent userAgent, PoiPrice poiQuery,HttpServletRequest request) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        poiQuery.setOrderId(request.getParameter("orderId"));
        poiQuery = PoiPrice.getCity(poiQuery);
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_MEDIA.getType())) {
            poiQuery.setUserId(userAgent.getMasterUser().getId()+"");
        }
        return new ModelResponse<>(StatusResponse.SUCCESS,orderMonitorService.monitorCount(poiQuery));
    }

    @PostMapping("/transaction/poi/monitor/result_down.json")
    @ResponseBody
    public BaseResponse resultDown(@UserAgentRequest UserAgent userAgent, PoiPrice poiQuery,HttpServletRequest request){
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        poiQuery.setOrderId(request.getParameter("orderId"));
        poiQuery = PoiPrice.getCity(poiQuery);
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_MEDIA.getType())) {
            poiQuery.setUserId(userAgent.getMasterUser().getId()+"");
        }
        return orderMonitorService.downMonitorPoi(poiQuery);
    }
    //订单的进度统计
    @GetMapping("/transaction/order/progress/query.json")
    @ResponseBody
    public ModelResponse<List<OrderMonitor>> progress(@UserAgentRequest UserAgent userAgent,OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if(orderInfo.getOrderId()==null){
            return new ModelResponse<>(StatusResponse.SUCCESS, 0L, null);
        }
        OrderInfo dbInfo = orderInfoService.getOrderById(orderInfo.getOrderId());
        List<OrderMonitor> result = new ArrayList<OrderMonitor>();
        if(dbInfo==null||dbInfo.getPayStatus()!=2){

        }else{
            result.add(orderMonitorService.queryProgress(orderInfo.getOrderId()));
        }
        return new ModelResponse(StatusResponse.SUCCESS, (long)result.size(),result);
    }
}
