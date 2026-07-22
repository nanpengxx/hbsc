var contentDiv = "<div id='qr_div' align='center' style = 'margin: auto'></div>"
$('#qr_button').on('click', function() {
    weui.dialog({
        title: '好友邀请',
        content: contentDiv,
        buttons: [{
            label: '确认',
            type: 'primary'
        }]
    });
    var url = window.location.href;
    url = url.substr(0,url.lastIndexOf('/'))+"/register.html?recommendCode="+($('#recommendCode').html()).split("：")[1];
    var qrcode = new QRCode("qr_div", {
        text: url,
        width: 128,
        height: 128
    });
});
$('#logout').on('click', function() {
    weui.dialog({
        title: '退出确认',
        content: '是否退出系统？',
        className: 'custom-classname',
        buttons: [{
            label: '取消',
            type: 'default',
            onClick: function (){  }
        }, {
            label: '退出',
            type: 'primary',
            onClick: function (){
                logout();
            }
        }]
    });
});

$('#bdWx').on('click', function() {
    Ajax('../yitou/wx/getbind.json','post',{},'加载中',function (result){
        if (result.data){
            $('#nickname').html(result.data.nickname)
            weui.dialog({
                title: '解除绑定',
                content: '确定解除账号与微信的绑定吗？',
                className: 'custom-classname',
                buttons: [{
                    label: '取消',
                    type: 'default',
                    onClick: function (){  }
                }, {
                    label: '解除绑定',
                    type: 'primary',
                    onClick: function (){
                        Ajax('../yitou/wx/delbind.json','post',{},'解除中',function (result){
                            if (result.success){
                                weui.toast('解除成功', {
                                    duration: 3000,
                                    callback: function(){ location.reload();}
                                });
                            }else {
                                weui.topTips('错误码：'+result.code+","+result.message, 3000);
                            }
                        });
                    }
                }]
            });

        }else {
            window.location.href = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=wxedf023398aac1dc6&redirect_uri="+encodeURI(wxBaseUrl+"yitou/wx/bind.json")+"&response_type=code&scope=snsapi_userinfo&state=DEFAULT&connect_redirect=1#wechat_redirect";
        }
    });
});

Ajax('../yitou/wx/getbind.json','post',{},'加载中',function (result){
    if (result.data){
        $('#headimgurl').attr("src", result.data.headimgurl);
        $('#nickname').html(result.data.nickname)
    }
});