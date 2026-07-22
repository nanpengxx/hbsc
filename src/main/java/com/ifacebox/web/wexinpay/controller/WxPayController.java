package com.ifacebox.web.wexinpay.controller;

import com.alibaba.fastjson.JSONObject;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.finance.service.FinanceRechargeInfoService;
import com.ifacebox.web.wexinpay.model.PayNotice;
import com.ifacebox.web.wexinpay.sdk.MyPayConfig;
import com.ifacebox.web.wexinpay.sdk.WXPay;
import com.ifacebox.web.wexinpay.sdk.WXPayConstants;
import com.ifacebox.web.wexinpay.sdk.WXPayUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Controller
public class WxPayController {
    @Autowired
    public WXPay wxPay;
    @Autowired
    public FinanceRechargeInfoService financeRechargeInfoService;
    @Autowired
    public OsConfig osConfig;

    @GetMapping("/yitou/wxpay.json")
    public ModelAndView payTest(@UserAgentRequest UserAgent userAgent, String code,Integer applyMoney) throws Exception {
        Map<String,String> requestParam = new HashMap<>();
        String orderId = UUID.randomUUID().toString().replace("-","");
        MyPayConfig config = new MyPayConfig();
        requestParam.put("sub_mch_id",config.getSubMchId());//商户号
        requestParam.put("out_trade_no",orderId);//订单号
        requestParam.put("body", "账户余额充值");//订单描述
        requestParam.put("fee_type", "CNY");//人民币
        requestParam.put("total_fee", (applyMoney*100)+""); //金额
        requestParam.put("spbill_create_ip", String.valueOf(userAgent.getMasterUser().getLoginIp()));//客户端ip
        requestParam.put("notify_url", osConfig.moticeUrl+"yitou/wxpay_query/"+userAgent.getMasterUser().getId()+"/"+orderId);//微信异步通知支付结果接口，暂时不用
        requestParam.put("trade_type", "JSAPI");
        requestParam.put("openid",wxPay.getOpenId(code));
        //调用统一下单接口
        Map<String, String> resp = wxPay.unifiedOrder(requestParam);
        //System.out.println(resp);
        //返回页面元素
        ModelAndView modelAndView = new ModelAndView();
        Map<String,String> jsapiPayParam = new HashMap<>();
        jsapiPayParam.put("appId",config.getAppID());
        jsapiPayParam.put("timeStamp",System.currentTimeMillis()/1000+"");
        jsapiPayParam.put("nonceStr", UUID.randomUUID().toString());//随机字符串
        jsapiPayParam.put("package","prepay_id="+resp.get("prepay_id"));
        jsapiPayParam.put("signType","HMAC-SHA256");
        jsapiPayParam.put("paySign", WXPayUtil.generateSignature(jsapiPayParam,new MyPayConfig().getKey(),WXPayConstants.SignType.HMACSHA256));
        modelAndView.addObject("wxpay",jsapiPayParam);
        modelAndView.addObject("orderId",orderId);
        modelAndView.setViewName("views/yitou/pay_conduct.html");
        return modelAndView;
    }

    @RequestMapping("/yitou/wxpay_query/{userId}/{tradeNo}")
    @ResponseBody
    public String wxpay_query(@PathVariable String userId,@PathVariable String tradeNo) throws Exception {
        try {
            MyPayConfig config = new MyPayConfig();
            Map<String,String> requestParam = new HashMap<>();
            requestParam.put("sub_mch_id",config.getSubMchId());//商户号
            requestParam.put("mch_id",config.getMchID());//商户号
            requestParam.put("out_trade_no", tradeNo);//订单号
            System.out.println(requestParam.toString());
            //订单查询接口
            Map<String, String> resp = wxPay.orderQuery(requestParam);
            if(resp.get("result_code").equals("SUCCESS")&&resp.get("trade_state_desc").equals("支付成功")){
                //获取订单号，用户ID，判断是否已经充值成功了
                if(financeRechargeInfoService.WxCharge(userId,tradeNo,resp.get("total_fee"))){
                    return PayNotice.NOTIFY_SUCCESS;
                }else {
                    return PayNotice.NOTIFY_FAIL;
                }
            }
            //订单未支付成功，不需要在通知，正常情况不会出现
            //因为该接口，是支付成功后，微信服务器调用，通知商家。
            return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
        }catch (Exception e){
            e.printStackTrace();
            return PayNotice.NOTIFY_FAIL;
        }
    }

    @RequestMapping("/yitou/orderQuery/{subMchId}/{tradeNo}")
    @ResponseBody
    public BaseResponse orderQuery(@PathVariable String subMchId, @PathVariable String tradeNo) throws Exception {
        try {
            MyPayConfig config = new MyPayConfig();
            Map<String,String> requestParam = new HashMap<>();
            requestParam.put("sub_mch_id",subMchId);
            requestParam.put("mch_id",config.getMchID());//商户号
            requestParam.put("out_trade_no", tradeNo);//订单号
            //订单查询接口
            Map<String, String> resp = wxPay.orderQuery(requestParam);
            return new BaseResponse(StatusResponse.SUCCESS,resp);
        }catch (Exception e){
            return new BaseResponse(StatusResponse.EXCEPTION,null);
        }
    }
}
