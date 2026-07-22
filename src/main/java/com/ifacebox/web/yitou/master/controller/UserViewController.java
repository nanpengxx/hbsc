package com.ifacebox.web.yitou.master.controller;

import cn.hutool.json.JSON;
import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.modules.transaction.material.model.MaterialInfo;
import com.ifacebox.web.modules.transaction.material.service.MaterialWebService;
import com.ifacebox.web.wexinpay.sdk.WXPay;
import com.ifacebox.web.yitou.master.service.MasterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.ModelAndView;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.UserAgent;

import javax.annotation.Resource;

@Controller
public class UserViewController extends BaseViewController {
    @Resource
    public MaterialWebService materialWebService;
    @Resource
    public MasterService masterService;
    @Autowired
    public WXPay wxPay;

    @GetMapping({"/yitou/","/yitou/login.html"})
    public ModelAndView login() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("platformProperties", platformManager.getPlatformProperties());
        modelAndView.setViewName("views/yitou/login");
        return modelAndView;
    }

    @GetMapping({"/yitou/mobile_login.html"})
    public ModelAndView mobileLogin() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("platformProperties", platformManager.getPlatformProperties());
        modelAndView.setViewName("views/yitou/mobile_login");
        return modelAndView;
    }

    @GetMapping({"/yitou/wx_bill.html"})
    public ModelAndView wxBill() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/yitou/wx_bill");
        return modelAndView;
    }

    @GetMapping({"/yitou/register.html"})
    public ModelAndView register(String recommendCode) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("platformProperties", platformManager.getPlatformProperties());
        modelAndView.addObject("recommendCode",recommendCode);
        modelAndView.setViewName("views/yitou/register");
        return modelAndView;
    }
    @GetMapping("/yitou/index.html")
    public ModelAndView index(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/yitou/index");
        return modelAndView;
    }
    //物料中心，查看自己物料，如果为空，则返回至上传界面。

    @GetMapping("/yitou/material.html")
    public ModelAndView material(@UserAgentRequest UserAgent userAgent,String poiId,String adTypeId) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        MaterialInfo materialInfo = new MaterialInfo();
        materialInfo.setCreateUser(userAgent.getMasterUser().getId());
        modelAndView.addObject("adTypeId",adTypeId);
        modelAndView.addObject("poiId",poiId);
        if(materialWebService.total(materialInfo)>0){
            modelAndView.setViewName("views/yitou/material");
        }else{
            modelAndView.setViewName("views/yitou/material_blank");
        }
        return modelAndView;
    }

    @GetMapping("/yitou/fileUpload.html")
    public ModelAndView fileUpload(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/yitou/fileUpload");
        return modelAndView;
    }

    @GetMapping("/yitou/launch.html")
    public ModelAndView launch(@UserAgentRequest UserAgent userAgent,Integer materialId) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("materialId",materialId);
        //记录广告id,
        modelAndView.setViewName("views/yitou/launch");
        return modelAndView;
    }

    @GetMapping("/yitou/launch_selection.html")
    public ModelAndView launch_selection(@UserAgentRequest UserAgent userAgent,Integer materialId) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("materialId",materialId);
        modelAndView.setViewName("views/yitou/launch_selection");
        return modelAndView;
    }

    @GetMapping("/yitou/launch_home.html")
    public ModelAndView launch_home(@UserAgentRequest UserAgent userAgent,Integer materialId,String adTypeId,String poiId) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("materialId",materialId);
        modelAndView.addObject("adTypeId",adTypeId);
        modelAndView.addObject("poiId",poiId);
        modelAndView.setViewName("views/yitou/launch_home");
        return modelAndView;
    }

    @GetMapping("/yitou/launch_result.html")
    public ModelAndView launch_result(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/yitou/launch_result");
        return modelAndView;
    }

    @GetMapping("/yitou/order.html")
    public ModelAndView order(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/yitou/order");
        return modelAndView;
    }

    @GetMapping("/yitou/order_terminal.html")
    public ModelAndView order_terminal(@UserAgentRequest UserAgent userAgent,String orderId) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("orderId",orderId);
        modelAndView.setViewName("views/yitou/order_terminal");
        return modelAndView;
    }

    @GetMapping("/yitou/mine.html")
    public ModelAndView mine(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        MasterUser user = userAgent.getMasterUser();
        user.setRecommendCode(masterService.getRecommendModelByName(user.getName()).getRecommendCode());
        modelAndView.addObject("user",user);
        modelAndView.setViewName("views/yitou/mine");
        return modelAndView;
    }

    @GetMapping("/yitou/finance.html")
    public ModelAndView finance(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/yitou/finance");
        return modelAndView;
    }

    @GetMapping("/yitou/invoice.html")
    public ModelAndView invoice(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/yitou/invoice");
        return modelAndView;
    }

    @GetMapping("/yitou/password.html")
    public ModelAndView password(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/yitou/password");
        return modelAndView;
    }

    @GetMapping("/yitou/income.html")
    public ModelAndView income(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/yitou/income");
        return modelAndView;
    }
    @GetMapping("/yitou/money.html")
    public ModelAndView money(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/yitou/money");
        return modelAndView;
    }

    @GetMapping("/yitou/charge_money.html")
    public ModelAndView chargeMoney(@UserAgentRequest UserAgent userAgent,String code) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("opendid",wxPay.getOpenId(code));
        modelAndView.setViewName("views/yitou/charge_money");
        return modelAndView;
    }

    @GetMapping("/yitou/tixian_result.html")
    public ModelAndView tixianResult(@UserAgentRequest UserAgent userAgent,String code) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/yitou/tixian_result");
        return modelAndView;
    }

    @GetMapping("/yitou/clause.html")
    public ModelAndView clause(@UserAgentRequest UserAgent userAgent,String code) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/yitou/clause");
        return modelAndView;
    }

    @GetMapping("/yitou/pay_bill.html")
    public ModelAndView payBill(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/yitou/pay_bill");
        return modelAndView;
    }

    @GetMapping("/yitou/upload_aptitude.html")
    public ModelAndView aptitude(@UserAgentRequest UserAgent userAgent,String materialId) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("platformProperties", platformManager.getPlatformProperties());
        modelAndView.addObject("materialId",materialId);
        modelAndView.setViewName("views/yitou/upload_aptitude");
        return modelAndView;
    }

    @GetMapping("/yitou/qualification.html")
    public ModelAndView qualification(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("platformProperties", platformManager.getPlatformProperties());
        modelAndView.setViewName("views/yitou/qualification");
        return modelAndView;
    }
}