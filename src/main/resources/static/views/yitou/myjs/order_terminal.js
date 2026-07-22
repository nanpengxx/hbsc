weui.tab('#tab', {defaultIndex: 0});
weui.searchBar('#searchBar');
var page = 1;
var limit = 10;
var fn = {
    orderTerminal:function (title){
        Ajax('../../transaction/order/manage_poi.json','get',{poiName:$('#search').val(),page:page,limit:limit,orderId:$("#orderId").val()},'加载中',function (result){
            if(result.success){
                if(result.data.length>0){
                    $('#more').css('display','');
                    $('#noData').css('display','none');
                    $.each(result.data,function (i){
                        var poi = result.data[i];
                        $("#terminal_list").append(fn.getContent(poi));
                    })
                }else{
                    $('#more').css('display','none');
                    $('#noData').css('display','');
                    $('#noDataHtml').html(title);
                }
            }else{
                weui.topTips('错误码：'+result.code+","+result.message, 3000);
            }
        });
    }
    ,getContent:function (data){
        const t = [];
        t.push('<div class="weui-cell">');
        t.push('    <div class="weui-cell__hd">');
        t.push('        <img src="../../views/yitou/images/poi.png" alt="" style="width:20px;margin-right:5px;display:block"/>');
        t.push('    </div>');
        t.push('    <div class="weui-cell__bd">');
        t.push('        <p>'+data.poiName+'</p>');
        t.push('        <div class="weui-cell__desc">'+data.poiAddress+'</div>');
        t.push('    </div>');
        t.push('    <span class="weui-cell__ft" id="js_cell_itl2_ft" aria-hidden="true">'+data.screenNum+'</span>');
        t.push('</div>');
        return t.join(' ');
    }
    ,moreData:function (){
        page+=1;
        fn.orderTerminal("已全部加载");
    }
    ,searchTool:function (){
        page=1;
        $("#terminal_list").html("");
        fn.orderTerminal("无匹配结果");
    }
    ,load:function (){
        fn.orderTerminal("暂无数据");
        $('#more').on('click', function() { fn.moreData()});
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
    }
}
fn.load();