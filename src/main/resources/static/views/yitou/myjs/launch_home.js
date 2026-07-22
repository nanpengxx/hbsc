var page = 1;
var limit = 5;
const fn = {
    dateInit:function (){
        $('#date1').on('click', function() {
            weui.datePicker({
                start: new Date(), // 从今天开始
                end: 2030,
                onConfirm: function(result){
                    $('#date1').val(result[0].label+"-"+result[1].label+"-"+result[2].label);
                }
            });
        });
        $('#date2').on('click', function() {
            weui.datePicker({
                start: new Date(), // 从今天开始
                end: 2030,
                onConfirm: function(result){
                    $('#date2').val(result[0].label+"-"+result[1].label+"-"+result[2].label);
                }
            });
        });
    }
    ,adTypeInit:function (){
        Ajax('../resource/adsType/root.json','get',{},'加载中',function (result){
            const level1 = []
            if(result.success){
                $.each(result.data,function (i){
                    if($("#adsType").val()==result.data[i].id){
                        $("#select1").val(result.data[i].title)
                        return;
                    }
                })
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
    ,poiList:function (){
        Ajax('../yitou/order/home_terminal.json','post',{page:page,limit:limit,poiId:$('#poiId').val()},'加载中',function (result){
            if(result.success){
                if(result.data.length>0){
                    $.each(result.data,function (i){
                        var poi = result.data[i];
                        $("#terminal_list").append(fn.getContent(poi));
                    })
                }else{
                    weui.topTips('暂无更多！', 3000);
                }
            }else{
                weui.topTips('错误码：'+result.code+","+result.message, 3000);
            }
        });
    }
    ,launch:function (){
        $('#launch-btn').on('click', function() {
            weui.form.validate('#order_info', function(error) {
                if(!error) {
                    Ajax('../yitou/order/launch_selection.json','post',getFormData("order_info"),'投放中',function (result){
                        if(result.success){
                            location.href = './launch_result.html';
                        }else{
                            weui.topTips('错误码：'+result.code+","+result.message, 3000);
                        }
                    });
                }
            });
        });
    }
    ,moreData:function (){
        page+=1;
        fn.poiList();
    }
    ,load:function (){
        fn.dateInit();
        fn.adTypeInit();
        fn.launch();
        fn.poiList();
        $('#more').on('click', function() { fn.moreData()});
    }
}
function back(){
    window.history.back();
}
fn.load();