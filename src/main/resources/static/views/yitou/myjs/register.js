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
    iphoneYz:function (){
        //隐藏，触发
        document.getElementById('iphoneYz').style.display='none';
        document.getElementById('timeHtml').style.display='';
        Ajax('../yitou/admin/goSms.json','post',{captcha:$("#captcha").val(),mobile:$("#mobile").val()},'发送中',function (result){
            if(result.success){
                //不可再次点击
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
                $('#iphoneYz').html("重新获取");
                document.getElementById('iphoneYz').style.display='';
                document.getElementById('timeHtml').style.display='none';
                fn.captcha();
                weui.topTips('错误码：'+result.code+","+result.message, 3000);
            }
        });
    },
    register: function(){
        weui.form.validate('#registerFrom', function(error) {
            if(!error) {
                Ajax('../yitou/admin/register.json','post',getFormData("registerFrom"),'注册中',function (result){
                    if(result.success){
                        weui.toast('注册成功', {
                            duration: 3000,
                            callback: function(){ location.href = './login.html'; }
                        });

                    }else{
                        weui.topTips('错误码：'+result.code+","+result.message, 3000);
                        fn.captcha();
                    }
                });
            }
        });
    }
    ,captcha:function (){
        $('#login-captcha').attr('src','../views/admin/captcha.jpg?t=' + (new Date).getTime());
    }
}
$('#login-captcha').on('click', function () {
    $('#login-captcha').attr('src','../views/admin/captcha.jpg?t=' + (new Date).getTime());
});

$('#iphoneYz').on('click', function () {
    fn.iphoneYz();
});

if($('#recommendCode').val()){
    $("#recommendCode").attr("readonly","readonly");
}