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
    }
    ,login(){
        if($("#checkStatus").prop("checked")==false){
            weui.topTips("请阅读并同意相关条款", 3000);
            return;
        }
        weui.form.validate('#loginFrom', function(error) {
            if(!error) {
                Ajax('../yitou/admin/login.json','post',getFormData("loginFrom"),'登录中',function (result){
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
$('#mobileLogin').on('click', function () {
    location.href = './mobile_login.html';
});