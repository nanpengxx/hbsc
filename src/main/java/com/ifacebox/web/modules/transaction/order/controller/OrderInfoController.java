package com.ifacebox.web.modules.transaction.order.controller;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.media.service.MediaOrderService;
import com.ifacebox.web.modules.finance.service.FinanceRechargeInfoService;
import com.ifacebox.web.modules.resource.adtype.model.AdsTypeInfo;
import com.ifacebox.web.modules.resource.adtype.service.AdsTypeInfoService;
import com.ifacebox.web.modules.resource.poi.model.PoiInfo;
import com.ifacebox.web.modules.resource.price.model.PoiPrice;
import com.ifacebox.web.modules.resource.progress.model.Progress;
import com.ifacebox.web.modules.resource.progress.service.ProgressService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.resource.utils.POIReadUtils;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import com.ifacebox.web.modules.transaction.order.service.PushOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.naming.event.ObjectChangeListener;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.List;
import java.util.Map;

@Controller
public class OrderInfoController extends BaseViewController {
    @Resource
    public OrderInfoService orderInfoService;
    @Resource
    public FinanceRechargeInfoService payService;
    @Resource
    public ProgressService progressService;
    @Resource
    public MediaOrderService mediaOrderService;
    @Resource
    public AdsTypeInfoService adsTypeInfoService;
    @Resource
    public PushOrderService pushOrderService;
    @Resource
    public OsConfig config;

    @GetMapping("/views/transaction/order_info.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent){
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/order/order_info");
        return modelAndView;
    }

    @GetMapping("/views/transaction/order_examine.html")
    public ModelAndView orderExamine(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/order/order_examine");
        return modelAndView;
    }

    @GetMapping("/views/transaction/salesperson_examine.html")
    public ModelAndView salespersonExamine(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/order/salesperson_examine");
        return modelAndView;
    }


    @GetMapping("/views/transaction/schedule_examine.html")
    public ModelAndView scheduleExamine(@UserAgentRequest UserAgent userAgent){
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/order/schedule_examine");
        return modelAndView;
    }

    @GetMapping("/views/transaction/order_poi.html")
    public ModelAndView orderPoi(@UserAgentRequest UserAgent userAgent,HttpServletRequest request) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        String orderId = request.getParameter("orderId");
        OrderInfo orderInfo = orderInfoService.getOrderById(orderId);
        modelAndView.addObject("orderInfo",orderInfo);
        modelAndView.setViewName("views/transaction/order/order_poi");
        return modelAndView;
    }

    @GetMapping("/views/transaction/poi_examine.html")
    public ModelAndView poiExamine(@UserAgentRequest UserAgent userAgent,HttpServletRequest request) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        String orderId = request.getParameter("orderId");
        OrderInfo orderInfo = orderInfoService.getOrderById(orderId);
        modelAndView.addObject("orderInfo",orderInfo);
        modelAndView.setViewName("views/transaction/order/poi_examine");
        return modelAndView;
    }

    @GetMapping("/views/transaction/add_poi.html")
    public ModelAndView addPoi(@UserAgentRequest UserAgent userAgent,HttpServletRequest request) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        String orderId = request.getParameter("orderId");
        OrderInfo orderInfo = orderInfoService.getOrderById(orderId);
        modelAndView.addObject("orderInfo",orderInfo);
        modelAndView.setViewName("views/transaction/order/add_poi");
        return modelAndView;
    }

    @GetMapping("/transaction/order/examine_list.json")
    @ResponseBody
    public ModelResponse<List<OrderInfo>> examineList(@UserAgentRequest UserAgent userAgent,OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        orderInfo.setOperateUser(userAgent.getMasterUser().getUsername());
        return new ModelResponse<>(StatusResponse.SUCCESS, orderInfoService.queryExamineTotal(orderInfo), orderInfoService.queryExamineList(orderInfo));
    }

    //管理审核
    @PutMapping("/transaction/order/examine.json")
    @ResponseBody
    public BaseResponse examine(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated OrderInfo updateInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (updateInfo.getExamineStatus()==null){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "请选择审核状态");
        }
        OrderInfo orderInfo =  orderInfoService.getOrderById(updateInfo.getOrderId());
        if (ObjectUtils.isEmpty(orderInfo)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "订单不存在！");
        }
        if (orderInfo.getSalespersonStatus()==0) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "请先进行销售审核!");
        }
        if (orderInfo.getSalespersonStatus()==2) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "销售审核未通过!");
        }
        if (orderInfoService.examine(updateInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "订单审核成功【{}】", updateInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    //销售员审核
    @PutMapping("/transaction/order/salesperson_examine.json")
    @ResponseBody
    public BaseResponse salespersonExamine(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated OrderInfo updateInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (updateInfo.getSalespersonStatus()==null){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "请选择审核状态");
        }
        OrderInfo orderInfo =  orderInfoService.getOrderById(updateInfo.getOrderId());
        if (ObjectUtils.isEmpty(orderInfo)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "订单不存在！");
        }
        if (orderInfo.getScheduleStatus()==0) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "请先进行排期审核!");
        }
        if (orderInfo.getScheduleStatus()==2) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "排期审核未通过!");
        }
        if (orderInfoService.salespersonExamine(updateInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "销售审核成功【{}】", updateInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @PutMapping("/transaction/order/schedule_examine.json")
    @ResponseBody
    public BaseResponse schedule_examine(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated OrderInfo updateInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (updateInfo.getScheduleStatus()==null){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "请选择审核状态");
        }
        OrderInfo orderInfo =  orderInfoService.getOrderById(updateInfo.getOrderId());
        if (ObjectUtils.isEmpty(orderInfo)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "订单不存在！");
        }
        if (orderInfoService.scheduleExamine(updateInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "排期审核成功【{}】", updateInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @PostMapping("/transaction/order/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (orderInfoService.save(orderInfo,userAgent)) {
            traceLoggerService.addTraceLogger(userAgent, "创建订单成功！【{}】", orderInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PutMapping("/transaction/order/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if(orderInfoService.isPay(orderInfo.getOrderId())){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "订单已支付！不可修改");
        }
        if (orderInfoService.edit(orderInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "修改订单成功！【{}】", orderInfo.toString());
            orderInfoService.updateTheoryMoney(orderInfo.getOrderId());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @DeleteMapping("/transaction/order/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam String orderId) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if(orderInfoService.isPay(orderId)){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "订单已支付！不可删除");
        }
        OrderInfo oldOrder = orderInfoService.getOrderById(orderId);
        if (ObjectUtils.isEmpty(oldOrder)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "删除的订单不存在！");
        }
        if (orderInfoService.delete(orderId)) {
            if (!orderInfoService.deletePoi(orderId)){
                return new BaseResponse(StatusResponse.DELETE_FAIL, "删除的订单点位失败！");
            }
            traceLoggerService.addTraceLogger(userAgent, "删除订单成功！【{}】", oldOrder.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @GetMapping("/transaction/order/list.json")
    @ResponseBody
    public ModelResponse<List<OrderInfo>> list(@UserAgentRequest UserAgent userAgent, OrderInfo orderInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //是否为媒体角色
        if (userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_MEDIA.getType())){
            orderInfo.setOperateUser(userAgent.getMasterUser().getUsername());
            return new ModelResponse<>(StatusResponse.SUCCESS, mediaOrderService.queryTotal(orderInfo,userAgent.getMasterUser()), mediaOrderService.queryList(orderInfo,userAgent.getMasterUser()));
        }else{
            orderInfo.setCreateUser(userAgent.getMasterUser().getUsername());
            return new ModelResponse<>(StatusResponse.SUCCESS, orderInfoService.total(orderInfo), orderInfoService.query(orderInfo));
        }
    }

    /**
     *
     * @return 可投放该类型广告的poi全点位，并显示价格
     */
    @GetMapping("/transaction/order/all_poi.json")
    @ResponseBody
    public ModelResponse<List<PoiPrice>> poiList(@UserAgentRequest UserAgent userAgent, PoiPrice p,HttpServletRequest request) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        OrderInfo info = orderInfoService.getOrderById(request.getParameter("orderId"));
        //如果订单有广告类型的限制,查询的点位只能是该类型下的
        if (info!=null&&!ObjectUtils.isEmpty(info.getAdsType())){
            p.setAdslotId(orderInfoService.getAdsLot(info.getAdsType()));
            //该广告类型下，未有广告位创建。
            if (ObjectUtils.isEmpty(p.getAdslotId())){
                return  new ModelResponse<>(StatusResponse.SUCCESS, (long)0, null);
            }
        }else{
            p.setAdslotId(orderInfoService.getAdsLot(p.getAdsTypeId()));
        }
        p = PoiPrice.getCity(p);
        return  new ModelResponse<>(StatusResponse.SUCCESS, orderInfoService.getAllPoiTotal(p), orderInfoService.getAllOrderPoi(p));
    }
    /**
     *
     * @return 查询该订单的poi点位，并显示价格
     */
    @GetMapping("/transaction/order/manage_poi.json")
    @ResponseBody
    public ModelResponse<List<PoiPrice>> managePoiList(@UserAgentRequest UserAgent userAgent, PoiPrice p,HttpServletRequest request) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        p.setOrderId(request.getParameter("orderId"));
        p.setUserId(userAgent.getMasterUser().getId()+"");
        p = PoiPrice.getCity(p);
        if(userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_MEDIA.getType())){
            return new ModelResponse<>(StatusResponse.SUCCESS, orderInfoService.getMediaManagePoiTotal(p), orderInfoService.getMediaManagePoi(p));
        }else{
            return new ModelResponse<>(StatusResponse.SUCCESS, orderInfoService.getManagePoiTotal(p), orderInfoService.getManagePoi(p));
        }
    }

    @PostMapping("/transaction/order/add_poi.json")
    @ResponseBody
    public BaseResponse addPoi(@UserAgentRequest UserAgent userAgent, @RequestBody List<PoiPrice> pois,HttpServletRequest request) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        OrderInfo orderInfo =  orderInfoService.getOrderById(request.getParameter("orderId"));
        if (ObjectUtils.isEmpty(orderInfo)) {
            return new BaseResponse(StatusResponse.PAY_FAIL, "订单不存在！");
        }
        if(orderInfo.getExamineStatus()==1){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单已审核！不可进行点位的变更！");
        }
        if(orderInfoService.isPay(request.getParameter("orderId"))){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单已支付！不可进行点位的变更！");
        }
        if (!orderInfoService.addPoi(request.getParameter("orderId"),pois)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
        orderInfoService.updateTheoryMoney(request.getParameter("orderId"));
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @PostMapping("/transaction/order/password.json")
    @ResponseBody
    public BaseResponse password(@UserAgentRequest UserAgent userAgent, @RequestParam String passWord) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterUser masterUser = masterUserService.queryById(userAgent.getMasterUser().getId());
        if (ObjectUtils.isEmpty(masterUser)) {
            return new BaseResponse(StatusResponse.PAY_FAIL, "用户不存在！");
        }
        if (!masterUser.getPassword().equals(permissionManager.hasPassword(passWord))) {
            return new BaseResponse(StatusResponse.PAY_FAIL, "密码输入不正确！");
        }
        return new BaseResponse(StatusResponse.SUCCESS,"密码验证通过！");
    }

    @PostMapping("/transaction/order/bulkpoi_save.json")
    @ResponseBody
    public BaseResponse addPoi(@UserAgentRequest UserAgent userAgent, @RequestBody PoiPrice p) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        OrderInfo orderInfo =  orderInfoService.getOrderById(p.getOrderId());
        if (ObjectUtils.isEmpty(orderInfo)) {
            progressService.jobLog(new Progress(p.getJobId(), Progress.STATUS_FAIL,"100%","订单不存在！"));
            return new BaseResponse(StatusResponse.PAY_FAIL, "订单不存在！");
        }
        if(orderInfo.getExamineStatus()==1){
            progressService.jobLog(new Progress(p.getJobId(), Progress.STATUS_FAIL,"100%","订单已审核！不可进行点位的变更！"));
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单已审核！不可进行点位的变更！");
        }
        if(orderInfoService.isPay(p.getOrderId())){
            progressService.jobLog(new Progress(p.getJobId(), Progress.STATUS_FAIL,"100%","订单已支付！不可进行点位的变更！"));
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单已支付！不可进行点位的变更！");
        }
        if (orderInfoService.bulkpoiSave(p.getOrderId(),p)){
            orderInfoService.updateTheoryMoney(p.getOrderId());
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            progressService.jobLog(new Progress(p.getJobId(), Progress.STATUS_FAIL,"100%","定向选点失败！"));
            return new BaseResponse(StatusResponse.SAVE_FAIL, "定向选点失败！");
        }
    }

    @PostMapping("/transaction/order/template_save.json")
    @ResponseBody
    public BaseResponse save(@RequestParam("file") MultipartFile multipartFile, @UserAgentRequest UserAgent userAgent, PoiInfo fromP) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        OrderInfo orderInfo =  orderInfoService.getOrderById(fromP.getOrderId());
        if (ObjectUtils.isEmpty(orderInfo)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单不存在！");
        }
        if(orderInfoService.isPay(fromP.getOrderId())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单已支付！不可进行点位的变更！");
        }
        if(orderInfo.getExamineStatus()==1){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "订单已审核！不可进行点位的变更！");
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
        String titles[] = {"点位编号","设备编号","行业","场景","点位名称","点位地址","省","市","区","经度","纬度","屏幕数量","标签&属性","投放形式","投放标识","定价(单屏/天)","点位状态"};
        if(!POIReadUtils.isQualified(titles,filePath)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "请使用正确模板进行选点！");
        }
        List<PoiPrice> list = POIReadUtils.getOrderPoiByExcel(filePath);
        if (list.size() == 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "导入文件中，无点位信息！");
        }
        //验证模板广告类型
        AdsTypeInfo adsTypeInfo = adsTypeInfoService.queryById(orderInfo.getAdsType());
        if (ObjectUtils.isEmpty(adsTypeInfo)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "广告类型不存在！");
        }
        String adsType = adsTypeInfo.getTitle();
        for(PoiPrice p:list){
            if(!adsType.equals(p.getAdsTypeName())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "该订单投放仅支持【"+adsType+"】！模板存在【"+p.getAdsTypeName()+"】！");
            }
        }
        try {
            orderInfoService.addPoi(fromP.getOrderId(),list);
            orderInfoService.updateTheoryMoney(fromP.getOrderId());
        }catch (Exception e){
            orderInfoService.updateTheoryMoney(fromP.getOrderId());
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
        traceLoggerService.addTraceLogger(userAgent, "订单:"+fromP.getOrderId()+"批量选点成功！" + filePath);
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @PostMapping("/transaction/order/del_poi.json")
    @ResponseBody
    public BaseResponse delPoi(@UserAgentRequest UserAgent userAgent, @RequestBody List<PoiPrice> pois,HttpServletRequest request) {
        try {
            if (!permissionManager.hasPermission(userAgent)) {
                return new BaseResponse(StatusResponse.LOGOUT);
            }
            OrderInfo orderInfo =  orderInfoService.getOrderById(request.getParameter("orderId"));
            if (ObjectUtils.isEmpty(orderInfo)) {
                return new BaseResponse(StatusResponse.DELETE_FAIL, "订单不存在！");
            }
            if(orderInfo.getExamineStatus()==1){
                return new BaseResponse(StatusResponse.DELETE_FAIL, "订单已审核！不可进行点位的变更！");
            }
            if(orderInfoService.isPay(request.getParameter("orderId"))){
                return new BaseResponse(StatusResponse.DELETE_FAIL, "订单已支付！不可进行点位的变更！");
            }
            if (!orderInfoService.delPoi(request.getParameter("orderId"),pois)) {
                return new BaseResponse(StatusResponse.DELETE_FAIL);
            }
            orderInfoService.updateTheoryMoney(request.getParameter("orderId"));
            return new BaseResponse(StatusResponse.SUCCESS);
        } catch (Exception e) {
            e.printStackTrace();
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @GetMapping("/transaction/order/query.json")
    @ResponseBody
    public ModelResponse<OrderInfo> query(@UserAgentRequest UserAgent userAgent,String orderId) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        OrderInfo orderInfo=orderInfoService.getOrderById(orderId);
        return new ModelResponse<>(StatusResponse.SUCCESS,orderInfo);
    }

    /**
     * 查询订单表或者信息流订单表
     * @param userAgent
     * @param orderId
     * @return
     */
    @GetMapping("/transaction/order/or/push/query.json")
    @ResponseBody
    public ModelResponse<OrderInfo> queryPushAndOrderInfo(@UserAgentRequest UserAgent userAgent,String orderId) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //首先查询订单表
        OrderInfo orderInfo=orderInfoService.getOrderById(orderId);
        //订单表为空，则查询信息流订单
        if(ObjectUtil.isEmpty(orderInfo)){
            OrderInfo pushOrderInfo=pushOrderService.queryByOrderId(orderId);
            return new ModelResponse<>(StatusResponse.SUCCESS,pushOrderInfo);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS,orderInfo);
    }

    @PutMapping("/transaction/order/pay.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, String orderId) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        OrderInfo orderInfo =  orderInfoService.getOrderById(orderId);
        if (ObjectUtils.isEmpty(orderInfo)) {
            return new BaseResponse(StatusResponse.PAY_FAIL, "订单不存在！");
        }
        if (orderInfo.getPayStatus()==2){
            return new BaseResponse(StatusResponse.PAY_FAIL, "订单已支付！");
        }
        if (orderInfo.getExamineStatus()!=1){
            return new BaseResponse(StatusResponse.PAY_FAIL, "订单未通过审核！不可支付！");
        }
        BaseResponse response = payService.payOrder(userAgent.getMasterUser().getId()+"",userAgent.getMasterUser().getUsername(),OrderInfo.getPayMoney(orderInfo)+"",orderId);
        if (response.getCode()==0){
            //更新订单支付状态
            if (orderInfoService.updatePayStatus(orderInfo)){
                traceLoggerService.addTraceLogger(userAgent, "订单支付状态更新成功【{}】", orderInfo.toString());
            }
            //插入分利表
            if (orderInfoService.insertBonus(orderInfo)){
                traceLoggerService.addTraceLogger(userAgent, "订单分利记录添加成功【{}】", orderInfo.toString());
            }
            traceLoggerService.addTraceLogger(userAgent, "订单支付成功【{}】", orderInfo.toString());
        }
        return response;
    }

    @PostMapping ("/transaction/order/poi_down.json")
    @ResponseBody
    public BaseResponse down(@UserAgentRequest UserAgent userAgent, PoiPrice poiQuery){
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return orderInfoService.downManagePoi(poiQuery,userAgent.getMasterUser());
    }

    @PostMapping ("/transaction/order/can/poi_down.json")
    @ResponseBody
    public BaseResponse downAllOrderPoi(@UserAgentRequest UserAgent userAgent, PoiPrice poiQuery){
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        poiQuery.setAdslotId(orderInfoService.getAdsLot(poiQuery.getAdsTypeId()));
        return orderInfoService.downAllOrderPoi(poiQuery,userAgent.getMasterUser());
    }
}
