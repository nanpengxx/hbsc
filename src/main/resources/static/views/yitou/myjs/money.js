var page = 1;
var limit = 5;
var fn = {
    cardInit:function (){
        Ajax("../../admin/finance/recharge/queryByUserId.json",'get',{},'加载中',function(result){
            if(result.data){
                $("#totalBalance").html(result.data.totalBalance);
                $("#frozenAmount").html("正在提现:¥"+result.data.frozenAmount+"");
                $("#consumeAmount").html(result.data.consumeAmount);
                $("#totalAmount").html(result.data.totalAmount);
            }
        })
    }
    ,getContent:function (data){
        const t = [];
        t.push('<div class="weui-cell">');
        t.push('    <div class="weui-cell__hd">');
        switch (data.type){
            case "1":
                t.push('<img src="../../views/yitou/images/chongzhi.png" alt="" style="width:20px;margin-right:5px;display:block"/>');
                break;
            case "2":
                t.push('<img src="../../views/yitou/images/tuikuan.png" alt="" style="width:20px;margin-right:5px;display:block"/>');
                break;
            case "3":
                t.push('<img src="../../views/yitou/images/xiaofei.png" alt="" style="width:20px;margin-right:5px;display:block"/>');
                break;
            case "4":
                t.push('<img src="../../views/yitou/images/daozhang.png" alt="" style="width:20px;margin-right:5px;display:block"/>');
                break;
        }
        t.push('    </div>');
        t.push('    <div class="weui-cell__bd">');
        if((data.rechargeAmount).substr(0, 1)=='-'){
            t.push('       <p>¥'+data.rechargeAmount+'</p>');
        }else {
            t.push('       <p>+¥'+data.rechargeAmount+'</p>');
        }
        switch (data.type){
            case "1":
                t.push('<div class="weui-cell__desc">充值');
                break;
            case "2":
                t.push('<div class="weui-cell__desc">提现');
                break;
            case "3":
                t.push('<div class="weui-cell__desc">订单支出');
                break;
            case "4":
                t.push('<div class="weui-cell__desc">佣金收益');
                break;
        }
        t.push('       </div>');
        t.push('   </div>');
        t.push('   <span class="weui-cell__ft" id="js_cell_itl2_ft" aria-hidden="true">'+data.createTime+'</span>');
        t.push('</div>');
        return t.join(' ');
    },
    divShow:function (data){
        $.each(data,function (i){
            var detail = data[i];
            $("#detailList").append(fn.getContent(detail));
        })
    },
    listLoad:function (title){
        //交易明细
        Ajax("../../admin/finance/recharge/detail/list.json",'get',{page:page,limit:limit},'加载中',function(result){
            if(result.success){
                if (result.data.length==0){
                    $('#more').css('display','none');
                    $('#noData').css('display','');
                    $('#noDataHtml').html(title);
                }else{
                    $('#more').css('display','');
                    $('#noData').css('display','none');
                }
                fn.divShow(result.data,title);
            }
        })
    },
    moreData:function (){
        page+=1;
        fn.listLoad("已全部加载");
    },
    tixianOpen:function (){
        var contentTxt = '<input id = "tixianMoney" class="weui-input" type="number" placeholder="请输入提现金额">'
        weui.dialog({
            title: '余额提现',
            content: contentTxt,
            className: 'custom-classname',
            buttons: [{
                label: '取消',
                type: 'default',
                onClick: function (){  }
            }, {
                label: '提现',
                type: 'primary',
                onClick: function (){
                    fn.tixian();
                }
            }]
        });
    },
    tixian:function (){
        Ajax("../../admin/finance/recharge/refund.json",'post',JSON.stringify({totalAmount:$("#tixianMoney").val()}),'提现中',function(result){
            if(result.success){
                window.location.href="tixian_result.html";
            }else{
                weui.topTips('错误码：'+result.code+","+result.message, 3000);
            }
        })
    },
    load:function (){
        fn.cardInit();
        fn.listLoad("暂无数据");
        $('#more').on('click', function() {
            fn.moreData();
        });
        $('#tixian').on('click', function() {
            fn.tixianOpen();
        });
        $('#charge').on('click', function() {
            window.location.href = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=wxedf023398aac1dc6&redirect_uri="+encodeURI(wxBaseUrl+"yitou/charge_money.html")+"&response_type=code&scope=snsapi_base&state=DEFAULT&connect_redirect=1#wechat_redirect";
        });
    }
}
fn.load();