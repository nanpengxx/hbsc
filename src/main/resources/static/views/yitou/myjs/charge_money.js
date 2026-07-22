function back(){
    window.history.back();
}
var fn = {
    apply:function (data){
        Ajax("../../yitou/finance/apply_money.json",'post',data,'申请中',function(result){
            if(result.success){
                weui.toast("申请成功");
            }else{
                weui.topTips('错误码：'+result.code+","+result.message, 3000);
            }
        })
    }
    ,getChargeMoney:function (){
        return $('#apply_money').html();
    }
    ,wxPay:function (){
        window.location.href = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=wxedf023398aac1dc6&redirect_uri="+encodeURI(wxBaseUrl+"yitou/wxpay.json?applyMoney="+fn.getChargeMoney())+"&response_type=code&scope=snsapi_base&state=DEFAULT&connect_redirect=1#wechat_redirect";
    }
    ,queren:function (){
        Ajax("../../admin/finance/queryByUserId.json",'get',{},'加载中',function(result){
            if(result.data){
                const t = [];
                t.push('<div style="text-align:left"><strong>打款户名:</strong><span>'+result.data.financeCompany+'</span></div>');
                t.push('<div style="text-align:left"><strong style="t">打款银行:</strong><span>'+result.data.bankName+'</span></div>');
                t.push('<div style="text-align:left"><strong>打款账户:</strong><span>'+result.data.bankNo+'</span></div>');
                var html = t.join(' ');
                //确认自己的账户信息，如果不对，应该去修改的。
                weui.dialog({
                    title: '打款确认',
                    content: html,
                    className: 'custom-classname',
                    buttons: [{
                        label: '修改',
                        type: 'default',
                        onClick: function (){
                            location.href = './finance.html';
                        }
                    }, {
                        label: '确认',
                        type: 'primary',
                        onClick: function (){
                            fn.apply({financeCompany:result.data.financeCompany,bankName:result.data.bankName,bankNo:result.data.bankNo,applyMoney:fn.getChargeMoney()});
                        }
                    }]
                });
            }else{
                weui.dialog({
                    title: '提示',
                    content: "请先补充财务信息",
                    className: 'custom-classname',
                    buttons: [{
                        label: '取消',
                        type: 'default',
                        onClick: function (){

                        }
                    },{
                        label: '确认',
                        type: 'primary',
                        onClick: function (){
                            location.href = './finance.html';
                        }
                    }]
                });
            }
        })
    }
    ,scFinance:function (){
        Ajax("../../admin/finance/queryByType.json",'get',{},'加载中',function(result){
            if(result.data){
                $("#financeCompany").html(result.data.financeCompany);
                $("#bankNo").html(result.data.bankNo);
                $("#bankName").html(result.data.bankName);
            }
        })
    },
    load:function (){
        fn.scFinance();
        $('#js_wrap_btn').on('click', function() {
            $('.js_close').click();
            fn.queren();
        });
    }
}

$('.js_close').on('click', function() {
    const $jsDialogWrap = $(this).parents('.js_dialog_wrap');
    $jsDialogWrap.attr('aria-hidden','true').attr('aria-modal','false').removeAttr('tabindex');
    $jsDialogWrap.fadeOut(300);
    $jsDialogWrap.find('.js_dialog').removeClass('weui-half-screen-dialog_show');
    setTimeout(function(){
        $('#' + $jsDialogWrap.attr('ref')).trigger('focus');
    }, 300);
});

$('#button').on('click', function() {
    if($('#wx_pay_status').hasClass('active')){
        fn.wxPay();
    }
    if($('#yl_pay_status').hasClass('active')){
        const $dialogWrap2 = $('#dialogWrap2');
        const $dialog2 = $('#js_dialog_2');
        const wrapBtn = document.getElementById('js_wrap_btn');
        const wrapPage = document.getElementById('js_wrap_wrp');
        const wrapArea = document.getElementById('js_wrap_btn_area');

        $dialogWrap2.fadeIn(200);
        $dialog2.addClass('weui-half-screen-dialog_show');
        wrapPage.style.visibility = 'hidden';
        setTimeout(function(){
            if(wrapBtn.offsetHeight > 48){
                wrapPage.classList.add('weui-bottom-fixed-opr-page_btn-wrap');
            }
            wrapPage.style.visibility = 'visible';
        },100);
        setTimeout(function(){
            $dialogWrap2.attr('aria-hidden','false');
            $dialogWrap2.attr('aria-modal','true');
            $dialogWrap2.attr('tabindex','0');
            $dialogWrap2.trigger('focus');
        },200)
    }
});
// 快捷支付
$('.quick-pay ul li').click(function(){
    var money = $(this).find('span').text()
    $(this).addClass('active').siblings().removeClass('active')
    $('.money').find('i').text(money)
})
// 其他金额
$('.other-pay input').bind('input propertychange',function(){
    if(!/^[0-9]*$/.test($(this).val()) || $(this).val()==0){
        $(this).val("")
        weui.alert('请输入正确金额!');
        return
    }
    $('.quick-pay ul li').removeClass('active')
    var money = $(this).val()
    $('.money').find('i').text(money)
})
// 支付方式选择
$('.pay-type ul li').click(function(){
    $(this).addClass('active').siblings().removeClass('active')
})
// 查看更多
$('.pay-type .more').click(function(){
    $(this).css('visibility','hidden')
    $('.pay-type ul li').removeClass('hidden')
})
fn.load();