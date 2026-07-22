package com.ifacebox.web.yitou.master.controller;

import com.ifacebox.web.modules.online.util.SmsUtil;
import com.ifacebox.web.wexinpay.model.WxUserInfo;
import com.ifacebox.web.wexinpay.sdk.WXPay;
import com.ifacebox.web.yitou.master.service.MasterService;

import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.admin.master.model.MasterUser;
import com.ifacebox.web.admin.master.model.MasterUserLogin;
import com.ifacebox.web.admin.master.model.MasterUserStatus;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;

@Controller
public class MasterController extends BaseBodyController {
    @Resource
    private WXPay wxPay;
    @Resource
    private MasterService masterService;
    @Resource
    private SmsUtil smsUtil;

    @PostMapping("/yitou/admin/login.json")
    @ResponseBody
    public ModelResponse<MasterUser> login(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated MasterUserLogin masterUserLogin) {
        if (!masterUserService.isCaptcha(userAgent.getSession(), masterUserLogin.getCaptcha())) {
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "验证码输入不正确！");
        }
        masterUserLogin.setPassword(permissionManager.hasPassword(masterUserLogin.getPassword()));
        MasterUser masterUser = masterUserService.login(masterUserLogin, userAgent);
        if (ObjectUtils.isEmpty(masterUser)) {
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "登陆失败，请检查用户名密码是否正确！");
        }
        if (!MasterUserStatus.ENABLE.getStatusId().equals(masterUser.getStatusId())) {
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "账号未启用，请联系管理员！");
        }
        traceLoggerService.addTraceLogger(userAgent, "用户登陆成功！【{}】", masterUser.toString());
        return new ModelResponse<>(StatusResponse.SUCCESS, masterUser);
    }

    @PostMapping("/yitou/admin/register.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent,@RequestBody @Validated MasterUser masterUser) {
        if(!masterUser.getPassword().equals(masterUser.getAgainPassword())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "两次输入密码不一致！");
        }
        masterUser.setPassword(permissionManager.hasPassword(masterUser.getPassword()));
        if (!ObjectUtils.isEmpty(masterUserService.queryByUsername(masterUser.getUsername()))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户名称已存在！");
        }
        if (!ObjectUtils.isEmpty(masterUserService.queryByMobile(masterUser.getMobile()))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户手机号码已存在！");
        }
        if (!ObjectUtils.isEmpty(masterUserService.queryByEmail(masterUser.getEmail()))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户邮箱地址已存在！");
        }
        if (!smsUtil.codeYz(masterUser.getMobile(),"yitou",masterUser.getCode())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "短信验证码错误！");
        }
        //判断推荐码，是否存在,不存在返回异常;
        if (!masterUser.getRecommendCode().isEmpty()){
            MasterUser recommendInfo = masterService.getRecommendModel(masterUser.getRecommendCode());
            if (ObjectUtils.isEmpty(recommendInfo)) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "邀请码不存在！请确认后在填写！");
            }
            masterUser.setCreateUser(recommendInfo.getUsername());
        }else{
            masterUser.setCreateUser("系统");
        }
        if (masterService.register(masterUser)) {
            traceLoggerService.addTraceLogger(userAgent, "易投用户注册成功！【{}】", masterUser.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PostMapping("/yitou/admin/goSms.json")
    @ResponseBody
    public BaseResponse goSms(@UserAgentRequest UserAgent userAgent,String captcha,String mobile) {
        if (!ObjectUtils.isEmpty(masterUserService.queryByMobile(mobile))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户手机号码已存在！");
        }
        if(captcha==null||captcha.isEmpty()){
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "请输入验证码！");
        }
        if(mobile==null||mobile.isEmpty()){
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "请输入手机号！");
        }
        if (!masterUserService.isCaptcha(userAgent.getSession(),captcha)) {
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "验证码输入不正确！");
        }
        return smsUtil.send2(mobile,"yitou");
    }

    @PostMapping("/yitou/login/goSms.json")
    @ResponseBody
    public BaseResponse loginGoSms(@UserAgentRequest UserAgent userAgent,String captcha,String mobile) {
        if (ObjectUtils.isEmpty(masterUserService.queryByMobile(mobile))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "手机号码未注册,请先注册！");
        }
        if(captcha==null||captcha.isEmpty()){
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "请输入验证码！");
        }
        if(mobile==null||mobile.isEmpty()){
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "请输入手机号！");
        }
        if (!masterUserService.isCaptcha(userAgent.getSession(),captcha)) {
            return new ModelResponse<>(StatusResponse.VALID_FAIL, "验证码输入不正确！");
        }
        return smsUtil.send2(mobile,"yitou");
    }


    @GetMapping("/yitou/wx/bind.json")
    public ModelAndView chargeMoney(@UserAgentRequest UserAgent userAgent,String code) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.yitouHasLogin(userAgent)) {
            modelAndView.setViewName(VIEWS_YITOU_LOGOUT);
            return modelAndView;
        }
        WxUserInfo wxUserInfo = new WxUserInfo();
        try {
             wxUserInfo = wxPay.getWxUser(code);
        }catch (Exception e){
            modelAndView.addObject("msg","绑定失败");
        }
        WxUserInfo bindInfo = masterService.getBindInfoByOppeId(wxUserInfo.getOpenid());
        if(ObjectUtils.isEmpty(bindInfo)){
            wxUserInfo.setUserId(userAgent.getMasterUser().getId());
            if (masterService.bindWx(wxUserInfo)){
                modelAndView.addObject("msg","绑定成功");
            }else {
                modelAndView.addObject("msg","绑定失败");
            }
        }else{
            modelAndView.addObject("msg","该微信 ”"+wxUserInfo.getNickname()+"” 已绑定其他账号，请更换微信账号！");
        }
        modelAndView.setViewName("views/yitou/wx_bind_result");
        return modelAndView;
    }

    @PostMapping("/yitou/wx/getbind.json")
    @ResponseBody
    public ModelResponse<WxUserInfo> getBindUser(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse(StatusResponse.SUCCESS,masterService.getWxBindUser(userAgent.getMasterUser().getId()));
    }
    @PostMapping("/yitou/wx/delbind.json")
    @ResponseBody
    public BaseResponse delbind(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if (masterService.delBind(userAgent.getMasterUser().getId())) {
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL,"解除绑定失败！");
        }
    }

    @PostMapping("/yitou/mobile/login.json")
    @ResponseBody
    public BaseResponse mobileLogin(@UserAgentRequest UserAgent userAgent,String iphoneCode,String mobile) {
        if (!smsUtil.codeYz(mobile,"yitou",iphoneCode)) {
            return new BaseResponse(StatusResponse.VALID_FAIL, "短信验证码错误！");
        }else{
            MasterUser masterUser = masterUserService.queryByMobile(mobile);
            if (!MasterUserStatus.ENABLE.getStatusId().equals(masterUser.getStatusId())){
                return new BaseResponse(StatusResponse.VALID_FAIL, "账号未启用，请联系管理员！");
            }else {
                masterUserService.login(masterUser,userAgent);
            }
            return new BaseResponse(StatusResponse.SUCCESS);
        }
    }
    @GetMapping("/yitou/wx/login.json")
    public ModelAndView wxLogin(@UserAgentRequest UserAgent userAgent,String code){
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("views/yitou/wx_login_result");
        WxUserInfo wxUserInfo = new WxUserInfo();
        boolean status = false;
        String msg = null;
        try {
            wxUserInfo = wxPay.getWxUser(code);
        }catch (Exception e){
            msg = "获取微信用户失败！";
            modelAndView.addObject("status",status);
            modelAndView.addObject("msg",msg);
            return modelAndView;
        }
        WxUserInfo bindInfo = masterService.getBindInfoByOppeId(wxUserInfo.getOpenid());
        if(ObjectUtils.isEmpty(bindInfo)){
            msg = "未找到与"+wxUserInfo.getNickname()+"所绑定账号！请先进行绑定！";
        }else{
            MasterUser masterUser = masterUserService.queryById(bindInfo.getUserId());
            if(!ObjectUtils.isEmpty(masterUser)){
                if (!MasterUserStatus.ENABLE.getStatusId().equals(masterUser.getStatusId())){
                    msg = "账号未启用，请联系管理员！";
                }else {
                    status = true;
                    msg = "微信登录成功！";
                    masterUserService.login(masterUser, userAgent);
                }
            }else{
                msg = "未找到绑定用户！,请联系管理员！";
            }
        }
        modelAndView.addObject("status",status);
        modelAndView.addObject("msg",msg);
        return modelAndView;
    }
}