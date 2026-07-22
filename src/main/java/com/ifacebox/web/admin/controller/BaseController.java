package com.ifacebox.web.admin.controller;

import com.ifacebox.web.admin.logger.service.TraceLoggerService;
import com.ifacebox.web.admin.manager.PermissionManager;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.common.captcha.CalcMathCaptcha;
import com.ifacebox.web.common.manager.PlatformManager;
import com.ifacebox.web.common.model.UserAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;

/**
 * @author znn
 */
public class BaseController {
    protected static final Logger logger = LoggerFactory.getLogger(BaseController.class);
    protected static final String VIEWS_ADMIN_ERROR = "views/error/500";
    protected static final String VIEWS_ADMIN_LOGOUT = "views/error/403";
    protected static final String VIEWS_ADMIN_NOT_FOUND = "views/error/404";

    protected static final String VIEWS_YITOU_LOGOUT = "views/yitou/error/403";
    protected static final String VIEWS_YITOU_NOT_FOUND = "views/yitou/error/404";
    protected static final String VIEWS_YITOU_ERROR = "views/yitou/error/500";
    @Resource
    protected MasterUserService masterUserService;
    @Resource
    protected TraceLoggerService traceLoggerService;
    @Resource
    protected PlatformManager platformManager;
    @Resource
    protected PermissionManager permissionManager;
    @Resource
    protected CalcMathCaptcha calcMathCaptcha;

    public boolean isPC(UserAgent userAgent){
        String headerUser = userAgent.getMessage();
        //移动端访问
        if (headerUser.indexOf("Android")!=-1 || headerUser.indexOf("iPhone") != -1 || headerUser.indexOf("iPad") != -1){
            return false;
        }else {
            return true;
        }
    }


}
