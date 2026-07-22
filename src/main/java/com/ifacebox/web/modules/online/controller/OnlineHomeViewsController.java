package com.ifacebox.web.modules.online.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.UserAgent;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class OnlineHomeViewsController extends BaseViewController {

    @GetMapping("/online")
    public ModelAndView qualification(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/online/index.html");
        return modelAndView;
    }

    @GetMapping("/agent")
    public ModelAndView agent(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/online/agent.html");
        return modelAndView;
    }

    @GetMapping("/online/partner.html")
    public ModelAndView partner(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/online/partner.html");
        return modelAndView;
    }

}
