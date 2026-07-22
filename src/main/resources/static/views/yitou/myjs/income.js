var page = 1;
var limit = 5;
var fn = {
    cardInit:function (){
        Ajax("../../yitou/finance/income/card.json",'post',{},'加载中',function(result){
            if(result.data){
                $("#totalIncome").html(result.data.totalIncome);
                $("#registerNum").html(result.data.registerNum);
                $("#incomeNum").html(result.data.incomeNum);
            }
        })
    }
    ,getContent:function (data){
        const t = [];
        t.push('<div class="weui-cell">');
        switch (data.type){
            case "1":
                t.push('<div class="weui-cell__hd"><img src="../../views/yitou/images/shouyi.png" alt="" style="width:20px;margin-right:5px;display:block"></div>');
                break;
            case "2":
                t.push('<div class="weui-cell__hd"><img src="../../views/yitou/images/tuikuan.png" alt="" style="width:20px;margin-right:5px;display:block"></div>');
                break;
        }
        t.push('<div class="weui-cell__bd">');
        switch (data.type){
            case "1":
                t.push('<p>+'+getThousandNum(data.totalIncome)+'(元)</p>');
                break;
            case "2":
                t.push('<p>-'+getThousandNum(data.totalIncome)+'(元)</p>');
                break;
        }
        t.push('        <div class="weui-cell__desc">'+data.createUser+'</div>');
        t.push('    </div>');
        t.push('    <span class="weui-cell__ft" aria-hidden="true">'+data.createTime+'</span>');
        t.push('</div>');
        return t.join(' ');
    },
    divShow:function (data){
        $.each(data,function (i){
            var detail = data[i];
            $("#incomeList").append(fn.getContent(detail));
        })
    },
    moreData:function (){
        page+=1;
        fn.listLoad("已全部加载");
    },
    listLoad:function (title){
        Ajax("../../yitou/finance/income/list.json",'post',{page:page,limit:limit},'加载中',function(result){
            if(result.success){
                if (result.data.length==0){
                    $('#more').css('display','none');
                    $('#noData').css('display','');
                    $('#noDataHtml').html(title);
                }else{
                    $('#more').css('display','');
                    $('#noData').css('display','none');
                }
                fn.divShow(result.data);
            }else {
                weui.topTips('错误码：'+result.code+","+result.message, 3000);
            }
        })
    },
    tixianOpen:function (){
        var contentTxt = '<input id = "tixianMoney" class="weui-input" type="number" placeholder="请输入转换金额">'
        weui.dialog({
            title: '到余额',
            content: contentTxt,
            className: 'custom-classname',
            buttons: [{
                label: '取消',
                type: 'default',
                onClick: function (){  }
            }, {
                label: '确定',
                type: 'primary',
                onClick: function (){
                    fn.tixian();
                }
            }]
        });
    },
    tixian:function (){
        if(!$("#tixianMoney").val()){
            weui.topTips("请输入转换金额！", 3000);
            return;
        }
        Ajax("../../yitou/finance/income/balance.json",'post',JSON.stringify({totalAmount:$("#tixianMoney").val()}),'提现中',function(result){
            if(result.success){
                weui.toast('到余额成功', {
                    duration: 3000,
                    callback: function(){ window.location=document.referrer;}
                });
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
        $('#duihuan').on('click', function() {
            fn.tixianOpen();
        });
    }
}
fn.load();