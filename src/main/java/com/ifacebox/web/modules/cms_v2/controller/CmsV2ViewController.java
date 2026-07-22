package com.ifacebox.web.modules.cms_v2.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.UserAgent;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class CmsV2ViewController extends BaseViewController {

    @GetMapping("/views/cms/cms_v2_model_list.html")
    public ModelAndView moduleList(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/cms/cms_v2_model_list.html");
        return modelAndView;
    }

    @GetMapping("/views/cms/v2/cms_module_list.html")
    public ModelAndView moduleV2List(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/cms/cms_v2_module_list.html");
        return modelAndView;
    }

    @GetMapping("/views/cms/v2/cms_v2_online_module_list.html")
    public ModelAndView OnlineModuleV2List(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/cms/cms_v2_online_module_list.html");
        return modelAndView;
    }
}
