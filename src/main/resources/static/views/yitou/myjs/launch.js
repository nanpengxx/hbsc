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
                    var levelData = {
                        label: result.data[i].title,
                        value: result.data[i].id
                    };
                    level1.push(levelData);
                })
            }
            $('#select1').on('click', function() {
                weui.picker(level1, {
                    onConfirm: function(result) {
                        $('#select1').val(result[0].label);
                        $('#adsType').val(result[0].value);
                    }
                });
            });
        });
    }
    ,areaInit:function (){
        $('#area_input').on('click', function() {
            weui.picker(areaJson, {
                //此处编写各种属性和事件
                onConfirm: function(result) {
                    $('#area_input').val(result[0].label+"-"+result[1].label+"-"+result[2].label);
                    $('#province').val(result[0].label);
                    $('#city').val(result[1].label);
                    $('#county').val(result[2].label);
                }
            });
        });
    }
    ,sceneInit(level1,val){
        Ajax('../resource/industry/scene.json?parentId='+val,'get',{},'加载中',function (result){
            if(result.success){
                $.each(result.data,function (i){
                    var level2 = {
                        label: result.data[i].title,
                        value: result.data[i].id,
                    };
                    level1.children.push(level2);
                })
            }
        });
    }
    ,industryInit:function (){
        Ajax('../../resource/industry/root.json','get',{},'加载中',function (result){
            const label = [];
            if(result.success){
                $.each(result.data,function (i){
                    var level1 = {
                        label: result.data[i].title,
                        value: result.data[i].id,
                        children: []
                    };
                    fn.sceneInit(level1,result.data[i].id);
                    label.push(level1);
                })
                $('#select2').on('click', function() {
                    weui.picker(label, {
                        onConfirm: function(result) {
                            $('#select2').val(result[0].label+"-"+result[1].label);
                            $('#industryId').val(result[0].value);
                            $('#sceneId').val(result[1].value);
                        }
                    });
                });
            }
        });
    }
    ,launch:function (){
        $('#launch-btn').on('click', function() {
            weui.form.validate('#order_info', function(error) {
                if(!error) {
                    Ajax('../yitou/order/launch.json','post',getFormData("order_info"),'投放中',function (result){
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
    ,launch_selection:function (){
        window.location.href="launch_selection.html?materialId="+$("#materialId").val();
    }
    ,load:function (){
        fn.areaInit();
        fn.dateInit();
        fn.industryInit();
        fn.adTypeInit();
        fn.launch();
    }
}
function back(){
    window.history.back();
}
fn.load();