var wxBaseUrl = "http://3495f3881k.wicp.vip/"
var rows = 5;/*默认加载行数*/
var isAndroid = /(Android)/i.test(navigator.userAgent);
var isiOS = /(iPhone|iPad|iPod|iOS)/i.test(navigator.userAgent);
function isScroll(){
    event.stopPropagation();
    event.preventDefault();
}
if(!isiOS){
    $(window).resize(function(){
        var winHeight = $(window).height();
        if(winHeight<=550){
            //当软键盘弹出，在这里操作
            $(".weui-footer").hide();
            $(".weui-tabbar").hide();
            document.body.addEventListener("touchmove", isScroll, { passive:false });
        }else{
            //当软键盘收起，在此处操作
            $(".weui-footer").show();
            $(".weui-tabbar").show();
            document.body.removeEventListener("touchmove",isScroll);
        }
    });
}

/*表单序列化方法定义*/
$.fn.serializeObject = function() {
    var o = {};
    var a = this.serializeArray();
    $.each(a, function() {
        if (o[this.name]) {
            if (!o[this.name].push) {
                o[this.name] = [ o[this.name] ];
            }
            o[this.name].push(this.value || '');
        } else {
            o[this.name] = this.value || '';
        }
    });
    return o;
};

/*表单赋值方法定义*/
$.fn.setform = function(jsonValue) {
    var obj = this;
    $.each(jsonValue, function (name, ival) {
        var $input = obj.find("input:[name=" + name + "]");
        if ($input.attr("type") == "radio" || $input.attr("type") == "checkbox") {
            $input.each(function () {
                if (Object.prototype.toString.apply(ival) == '[object Array]') { // 是复选框，并且是数组
                    for (var i = 0; i < ival.length; i++) {
                        if ($(this).val() == ival[i])
                            $(this).attr("checked", "checked");
                    }
                } else {
                    if ($(this).val() == ival)
                        $(this).attr("checked", "checked");
                }
            });
        } else if ($input.attr("type") == "textarea") { // 多行文本框
            obj.find("[name=" + name + "]").html(ival);
        } else {
            obj.find("[name=" + name + "]").val(ival);
        }
    });
};

function getThousandNum(num) {
    return num.toString().replace(/\d+/, function (n) { // 先提取整数部分
        return n.replace(/(\d)(?=(\d{3})+$)/g, function ($1) { // 对整数部分添加分隔符
            return $1 + ",";
        });
    });
}
function getFormData(formId){
    return JSON.stringify($("#"+formId).serializeObject());
}
function getFormObj(formId){
    return $("#"+formId).serializeObject();
}
/*
后台请求的方法*/
function Ajax(url, type, data,loading,fn) {
    var loading = weui.loading(loading);
    var contentType = null;
    if (typeof data == "object") {
        contentType = "application/x-www-form-urlencoded;charset=UTF-8";
    }
    if (typeof data == "string") {
        contentType = "application/json;charset=UTF-8";
    }
    $.ajax({
        url : url,
        type : type,
        data : data,
        dataType : "json",
        contentType: contentType,
        success : function(result) {
            loading.hide();
            //登录超时
            if (result.code == 1001){
                location.href = "./index.html";
            }
            if (fn) {
                fn(result);
            }
        },
        complete : function() {
            loading.hide();
        },
        error:function(result){
            loading.hide();
            weui.topTips('数据接口请求异常！', 3000);
        }
    });
}

function AjaxDel(url, type, data,loading,fn) {
    var loading = weui.loading(loading);
    $.ajax({
        url : url,
        type : type,
        data : data,
        dataType : "json",
        success : function(result) {
            loading.hide();
            //登录超时
            if (result.code == 1001){
                location.href = "./index.html";
            }
            if (fn) {
                fn(result);
            }
        },
        complete : function() {
            loading.hide();
        },
        error:function(result){
            loading.hide();
            weui.topTips('数据接口请求异常！', 3000);
        }
    });
}

function fileAjax(url,data,loading,fn) {
    var loading = weui.loading(loading);
    $.ajax({
        url: url,
        type: 'post',
        data: data,
        cache: false,
        processData: false,
        contentType: false,
        complete : function() {
            loading.hide();
        },
        success : function(result) {
            loading.hide();
            //登录超时
            if (result.code == 1001){
                location.href = "./index.html";
            }
            if (fn) {
                fn(result);
            }
        },
        error:function(result){
            loading.hide();
            weui.topTips('数据接口请求异常！', 3000);
        }
    });
}

function logout(){
    Ajax('../..//admin/user/logout.json','get', {},'登出中',function (result){
        if(result.success){
            location.href = 'login.html';
        }else{
            weui.topTips('错误码：'+result.code+","+result.message, 3000);
        }
    });
}
