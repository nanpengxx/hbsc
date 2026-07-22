package com.ifacebox.web.modules.advertiser.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.UserAgent;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class QualificationViewController  extends BaseViewController {

    @GetMapping("/views/ad/qualification_list.html")
    public ModelAndView qualification(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/ad/qualification_list.html");
        return modelAndView;
    }
    @GetMapping("/views/ad/qualification_info.html")
    public ModelAndView qualificationInfo(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/ad/qualification_info.html");
        return modelAndView;
    }
}
