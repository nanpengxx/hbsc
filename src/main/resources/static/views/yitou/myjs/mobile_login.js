new Swiper('.swiper-container', {
    pagination: '.swiper-pagination',
    nextButton: '.swiper-button-next',
    prevButton: '.swiper-button-prev',
    zoom: true,
    paginationClickable: true,
    centeredSlides: true,
    autoplay: 2500,
    autoplayDisableOnInteraction: false
})

var fn = {
    captcha:function (){
        $('#login-captcha').attr('src','../views/admin/captcha.jpg?t=' + (new Date).getTime());
    },
    iphoneYz:function (){
        //隐藏，触发
        document.getElementById('iphoneYz').style.display='none';
        document.getElementById('timeHtml').style.display='';
        Ajax('../yitou/login/goSms.json','post',{captcha:$("#captcha").val(),mobile:$("#mobile").val()},'发送中',function (result){
            if(result.success){
                //不可再次点击
                $("#iphoneYz").removeAttr("onclick");
                //设置定时任务
                var num = 60;
                var timer = setInterval(function(){
                    if(num==0){
                        $('#iphoneYz').html("重新获取");
                        document.getElementById('iphoneYz').style.display='';
                        document.getElementById('timeHtml').style.display='none';
                        clearInterval(timer);
                    }else{
                        num = num-1;
                        $('#timeHtml').html("已发送("+num+"s)");
                    }
                },"1000");
            }else{
                fn.captcha();
                $('#iphoneYz').html("重新获取");
                document.getElementById('iphoneYz').style.display='';
                document.getElementById('timeHtml').style.display='none';
                weui.topTips('错误码：'+result.code+","+result.message, 3000);

            }
        });
    },
    login(){
        if($("#checkStatus").prop("checked")==false){
            weui.topTips("请阅读并同意相关条款", 3000);
            return;
        }
        weui.form.validate('#loginFrom', function(error) {
            if(!error) {
                Ajax('../yitou/mobile/login.json','post',{iphoneCode:$("#iphoneCode").val(),mobile:$("#mobile").val()},'登录中',function (result){
                    if(result.success){
                        location.href = './index.html';
                    }else{
                        weui.topTips('错误码：'+result.code+","+result.message, 3000);
                        fn.captcha();
                    }
                });
            }
        });
    }
}
$('#login-captcha').on('click', function () {
    fn.captcha();
});
$('#loginBtn').on('click', function () {
    fn.login();
});
$('#wxLogin').on('click', function () {
    if($("#checkStatus").prop("checked")==false){
        weui.topTips("请阅读并同意相关条款", 3000);
        return;
    }
    window.location.href = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=wxedf023398aac1dc6&redirect_uri="+encodeURI(wxBaseUrl+"yitou/wx/login.json")+"&response_type=code&scope=snsapi_userinfo&state=DEFAULT&connect_redirect=1#wechat_redirect";
});
$('#baseLogin').on('click', function () {
    location.href = './login.html';
});
$('#iphoneYz').on('click', function () {
    fn.iphoneYz();
});