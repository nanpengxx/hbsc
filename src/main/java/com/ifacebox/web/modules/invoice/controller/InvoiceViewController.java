package com.ifacebox.web.modules.invoice.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.invoice.model.InvoiceApplyInfo;
import com.ifacebox.web.modules.invoice.service.InvoiceApplyInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @Author : zyq
 * @Date: 2024-11-08
 */
@Controller
public class InvoiceViewController extends BaseViewController {

    @Resource
    private InvoiceApplyInfoService applyInfoService;

    @GetMapping("/views/invoice/invoice_list.html")
    public ModelAndView invoiceList(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("userType",Integer.toString(userAgent.getMasterUser().getType()));
        modelAndView.setViewName("views/module/invoice/invoice_list.html");
        return modelAndView;
    }
    @GetMapping("/views/invoice/invoice_record_list.html")
    public ModelAndView invoiceRecordList(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/module/invoice/invoice_record_list.html");
        return modelAndView;
    }

    @GetMapping("/views/invoice/invoice_record_upload.html")
    public ModelAndView invoiceRecordUpload(@UserAgentRequest UserAgent userAgent,HttpServletRequest request) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        String appId=request.getParameter("appId");
        InvoiceApplyInfo applyInfo=applyInfoService.queryById(Integer.parseInt(appId));
        modelAndView.addObject("applyInfo",applyInfo);
        modelAndView.setViewName("views/module/invoice/invoice_record_upload.html");
        return modelAndView;
    }


}
