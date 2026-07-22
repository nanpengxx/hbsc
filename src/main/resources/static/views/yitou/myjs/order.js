weui.tab('#tab', {defaultIndex: 0});
weui.searchBar('#searchBar');
var orderStatus = 1;
var page = 1;
var limit = 5;
var fn = {
    payStatus:function (val){
        if (val==1){
            return "待支付"
        }else{
            return "已支付"
        }
    },
    getContent:function (data){
        const t = [];
        t.push('<a href="javascript:" class="weui-media-box weui-media-box_appmsg">')
        t.push(    '<div class="weui-media-box__hd">')
        if (data.materialType==1){
            t.push(        '<img class="weui-media-box__thumb" onClick="fn.openPreview(this.src,1)" src="../'+data.materialUrl+'">')
        }else{
            if (isiOS){
                t.push('    <video id = "material-'+data.orderId+'" poster="../../views/yitou/images/video_play.png" src="../'+data.materialUrl+'" style="background: #ccc" width="100%">');
            }else {
                t.push('    <video id = "material-'+data.orderId+'" poster="../../views/yitou/images/video_play.png" src="../'+data.materialUrl+'" style="background: #ccc" width="100%" onClick="fn.openPreview(this.src,'+data.materialType+')">');
            }
            t.push('        <source type="video/mp4">');
            t.push('    </video>');
            //    t.push('    <video id = "material-'+data.id+'" class="weui-media-box__thumb" onClick="fn.openPreview(this.src,'+data.materialType+')">');
        }
        t.push(    '</div>')
        t.push(    '<div class="weui-media-box__bd">')
        t.push(        '<strong class="weui-media-box__title">&yen; '+getThousandNum(data.payMoney)+'<span id = "paystatus-'+data.orderId+'"style="float:right">'+fn.payStatus(data.payStatus)+'</span></strong>');
        t.push(        '<p class="weui-media-box__desc">'+data.orderName+'</p>')
        t.push(        '<p class="weui-media-box__desc">'+data.adsTypeName+' '+data.startTime+'~'+data.endTime+'</p>')
        if(data.examineStatus==2){
            t.push('<p class="weui-media-box__desc">'+data.examineMsg+'</p>')
        }
        t.push(        '<ul class="weui-media-box__info" style="text-align: right">')
        t.push(           '<li href="javascript:;" id = "poi-'+data.orderId+'" class="weui-btn weui-btn_mini weui-btn_warn">点位 </li>')
        t.push(           '<li href="javascript:;" id = "pay-'+data.orderId+'" class="weui-btn weui-btn_mini weui-btn_default">支付 </li>')
        t.push(        '</ul>')
        t.push(    '</div>')
        t.push('</a>')
        return t.join(' ');
    }
    ,orderPoi:function (order){
        window.location.href="order_terminal.html?orderId="+order.orderId;
    }
    ,passwordYz:function (order){
        Ajax('../../transaction/order/password.json','post',{passWord: $("#password").val()},'验证中',function (result){
            if(result.success){
                fn.goPay(order);
            }else{
                weui.topTips('错误码：'+result.code+","+result.message, 3000);
            }
        });
    },
    goPay:function (order){
        Ajax('../../transaction/order/pay.json','put',{orderId: order.orderId},'支付中',function (result){
            if(result.success){
                weui.toast('支付成功', {
                    duration: 3000,
                    className: 'custom-classname',
                    callback: function(){
                        $("#paystatus-"+order.orderId).html("已支付")
                    }
                });
            }else{
                weui.topTips('错误码：'+result.code+","+result.message, 3000);
            }
        });
    }
    ,orderPay:function (order){
        weui.dialog({
            title: '订单金额：¥'+getThousandNum(order.payMoney),
            content: '<input id = "password" class="weui-input" type="password" placeholder="请输入账号密码">',
            className: 'custom-classname',
            buttons: [{
                label: '取消',
                type: 'default',
                onClick: function (){  }
            }, {
                label: '支付',
                type: 'primary',
                onClick: function (){
                    if ($("#password").val()){
                        fn.passwordYz(order);
                    }else{
                        weui.topTips('请输入密码进行验证！', 3000);
                    }
                }
            }]
        });
    }
    ,searchTool:function (){
        fn.divClear(orderStatus);
        fn.getListData(orderStatus,"无匹配结果");
    }
    //0:带审核，1：通过，2：拒绝
    ,getListData:function (val,title){
        Ajax('../../transaction/order/list.json','get',{orderName:$('#search').val(),page:page,limit:limit,examineStatus:val},'加载中',function (result){
            if(result.success){
                if(result.data.length>0){
                    $('#more'+val).css('display','');
                    $('#noData').css('display','none');
                    $.each(result.data,function (i){
                        var order = result.data[i];
                        $("#orderList"+val).append(fn.getContent(order));
                        //对新标签，绑定事件
                        $('#poi-'+order.orderId).on('click', function() { fn.orderPoi(order)});
                        $('#pay-'+order.orderId).on('click', function() { fn.orderPay(order)});
                        if (order.materialType==2&&isiOS){
                            $('#material-'+order.orderId).on('click',function() {
                                fn.videoView('material-'+order.orderId);
                            });
                        }
                    })
                }else{
                    $('#more'+val).css('display','none');
                    $('#noData').css('display','');
                    $('#noDataHtml').html(title);
                }
            }else{
                weui.topTips('错误码：'+result.code+","+result.message, 3000);
            }
        });
    }
    ,divClear:function (val){
        $('#orderList'+val).empty();
        page = 1;
        limit = 5;
    }
    ,videoView:function (id){
        var myVideo=document.getElementById(id);
        if (myVideo.paused){
            myVideo.play();
        }else {
            myVideo.pause();
        }
    }
    ,init:function (){
        $('#status1').on('click', function() { orderStatus = 1;fn.divClear(1);fn.getListData(1,'暂无数据')});
        $('#status0').on('click', function() { orderStatus = 0;fn.divClear(0);fn.getListData(0,'暂无数据')});
        $('#status2').on('click', function() { orderStatus = 2;fn.divClear(2);fn.getListData(2,'暂无数据')});
        $('#weui-icon-clear').on('click', function () {
            fn.searchTool();
        });
        $('#weui-search-bar__cancel-btn').on('click', function () {
            fn.searchTool();
        });
        $('#weui-search-bar__form').submit(function () {
            fn.searchTool();
            return false;
        });
        $('#more1').on('click', function () {
            page +=1;
            fn.getListData(1,'已全部加载');
        });
        $('#more0').on('click', function () {
            page +=1;
            fn.getListData(0,'已全部加载');
        });
        $('#more2').on('click', function () {
            page +=1;
            fn.getListData(2,'已全部加载');
        });
    }
    ,openPreview:function(src,type){
        document.getElementById('weuiTab').style.display='none';
        var img = document.getElementById('img');
        var video = document.getElementById('video');
        if(type==1){
            img.src = src;
            img.style.display="";
            video.style.display="none";
        }else{
            video.src = src;
            img.style.display="none";
            video.style.display="";
            video.play();
        }
        document.getElementById('preview-div').style.display='block';
        setTimeout(function (){
            var div1=document.getElementById('div1');
            div1.style.top =  (parseInt(window.innerHeight/2))+'px';
            div1.style.marginTop = -parseInt((div1.offsetHeight)/2)+'px';
        },100);
    }
    ,closePreview:function(){
        document.getElementById('weuiTab').style.display='';
        document.getElementById('preview-div').style.display='none';
        var myVideo=document.getElementById("video");
        myVideo.pause();
    }
    ,load:function(){
        fn.init();
        fn.getListData(1);
    }
}
fn.load();