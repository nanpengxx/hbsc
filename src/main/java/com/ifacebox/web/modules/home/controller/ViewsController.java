package com.ifacebox.web.modules.home.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.UserAgent;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ViewsController extends BaseViewController {
    @GetMapping("/views/home/index.html")
    public ModelAndView qualification(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/home/index.html");
        return modelAndView;
    }

    @GetMapping("/views/home/resource.html")
    public ModelAndView resource(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/home/resource.html");
        return modelAndView;
    }

    @GetMapping("/views/home/audit.html")
    public ModelAndView audit(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/home/audit.html");
        return modelAndView;
    }

    @GetMapping({"/views/home/ad_serving.html","/views/home/put_in.html"})
    public ModelAndView adServing(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/home/ad_serving.html");
        return modelAndView;
    }
    @GetMapping("/views/home/finance.html")
    public ModelAndView finance(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/home/finance.html");
        return modelAndView;
    }

    @GetMapping("/views/home/policy.html")
    public ModelAndView policy(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/home/policy.html");
        return modelAndView;
    }
    @GetMapping("/views/home/login.html")
    public ModelAndView login(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/home/login.html");
        return modelAndView;
    }
}
