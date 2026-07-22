layui.config({
    base: '../../layui-admin/'
}).extend({
    index: 'lib/index'
}).use(['index', 'table'], function () {
    const $ = layui.$;
    const admin = layui.admin;
    const layer = layui.layer;
    const table = layui.table;
    const util = layui.util;
    const form = layui.form;
    const cityPicker = $("#city-picker").citypicker();
    const fn = {
        dump: function (item) {
            if (item) {
                form.val('poi_from', item);//表单赋值
                if (item.filePath){
                    $("#img").attr("src","../../"+item.filePath)
                }else{
                    $("#img").attr("src",'')
                }
            } else {
                $('#poi_from')[0].reset();//清空表单
            }
        }
        //打开编辑窗口
        , edit: function (item) {
            fn.scene(item.industryId,'sceneId_import2');
            fn.dump(item);
            //如有照片
            admin.popup({
                type: 1
                , title: (item) ? '点位编辑' : '点位添加'
                , area: '100'
                , content: $('#poi_from')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(poi-submit)', function (data) {
                        fn.save(new FormData(document.getElementById("poi_from")), function () {
                            layer.close(index);
                        });
                    });
                    $('#poi-submit').trigger('click');
                }
            });
        }
        , save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../resource/poi/' + ((data.poiId === '') ? 'save.json' : 'edit.json')
                , type: 'post'
                , data: data
                , cache : false
                , processData: false
                , contentType: false
                , success: function (data) {
                    layer.msg(data.message);
                    layer.close(load);
                    tableRender.reload();
                    if (data.success) {
                        typeof fn === 'function' && fn();
                    }
                }
                , error: function () {
                    layer.msg('请求异常，请重试！');
                    layer.close(load);
                }
            });
        }
        ,getValue:function (item) {
            return $(item).val();
        }
        ,getLabelQuery:function (){
            if(fn.getValue('#label_parent_query')&&fn.getValue('#label_name_query')){
                return fn.getValue('#label_parent_query')+":"+fn.getValue('#label_name_query');
            }
            return null;
        }
        ,query: function () {
            tableRender.reload({
                where: {
                     cityPicker:fn.getValue('#city-picker')
                    ,poiName:fn.getValue('#poiName')
                    ,industryId:fn.getValue('#industryId_query')
                    ,sceneId:fn.getValue('#sceneId_query')
                    ,mediaId:fn.getValue('#mediaId_query')
                    ,poiLabel:fn.getLabelQuery()
                    ,poiStatus:fn.getValue('#poi_status_query')
                }
                , page: {
                    curr: 1
                }
            });
        }
        ,report:function (val){
            const load = layer.load();
            admin.req({
                url: '../../resource/poi/down.json'
                , type: 'post'
                , data: val
                , success: function (data) {
                    if (data.success){
                        window.location.href=encodeURI("../../report/download.json?fileName="+data.message);
                    }else{
                        layer.msg(data.message);
                    }
                    layer.close(load);
                }
            });
        }
        //删除
        , del: function (items) {
            layer.confirm('是否删除【' + items.length + '】个点位？', {
                title: '删除'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../resource/poi/delete.json'
                    , contentType: "application/json;charset=UTF-8"
                    , dataType: 'json'
                    , type: 'delete'
                    , data: JSON.stringify(items)
                    , success: function (data) {
                        layer.msg(data.message);
                        layer.close(load);
                        tableRender.reload();
                    }
                    , error: function () {
                        layer.msg('请求异常，请重试！');
                        layer.close(load);
                    }
                });
            });
        }
        ,plDel:function (){
            $('#del_from')[0].reset();//清空表单
            admin.popup({
                type: 1
                , title: '批量删除'
                , area: '100'
                , content: $('#del_from')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(del-submit)', function (data) {
                        fn.plDelSave(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#del-submit').trigger('click');
                }
            });
        }
        ,plDelSave:function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../resource/poi/pl_delete.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'post'
                , data: JSON.stringify(data)
                , success: function (data) {
                    layer.msg(data.message);
                    layer.close(load);
                    tableRender.reload();
                    if (data.success) {
                        typeof fn === 'function' && fn();
                    }
                }
                , error: function () {
                    layer.msg('请求异常，请重试！');
                    layer.close(load);
                }
            });
        }
        ,improtSave: function (data, fn) {
            const load = layer.load();
            admin.req({
                  url: '../../resource/poi/save.json'
                , type: 'post'
                , data: data
                , cache : false
                , processData: false
                , contentType: false
                , success: function (data) {
                    layer.msg(data.message);
                    layer.close(load);
                    tableRender.reload();
                    if (data.success) {
                        typeof fn === 'function' && fn();
                    }
                }
                , error: function () {
                    layer.msg('请求异常，请重试！');
                    layer.close(load);
                }
            });
        }
        ,importOpen:function (){
            $('#import_from')[0].reset();//清空表单
            admin.popup({
                type: 1
                , title: '导入点位'
                , area: '100'
                , content: $('#import_from')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    form.on('submit(import-submit)', function (data) {
                        fn.improtSave(new FormData(document.getElementById("import_from")),function () {
                            tableRender.reload();
                            layer.close(index);
                        });
                    });
                    $('#import-submit').trigger('click');
                }
            });
        }
        , media: function () {
            admin.req({
                url: '../../resource/media/node.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        $('#mediaId').empty().append(new Option('请选择', ''));
                        $('#mediaId2').empty().append(new Option('请选择', ''));
                        $('#mediaId3').empty().append(new Option('请选择', ''));
                        $('#mediaId_query').empty().append(new Option('请选择', ''));
                        layui.each(data.data, function (index, item) {
                            $('#mediaId').append(new Option(item.mediaName, item.mediaId));
                            $('#mediaId2').append(new Option(item.mediaName, item.mediaId));
                            $('#mediaId3').append(new Option(item.mediaName, item.mediaId));
                            $('#mediaId_query').append(new Option(item.mediaName, item.mediaId));
                        });
                        form.render("select");
                    }
                }
            });
        }

        ,parentLabel: function () {
            admin.req({
                url: '../../resource/poi/label/root.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        $('#label_parent_query').empty().append(new Option('请选择', ''));
                        layui.each(data.data, function (index, item) {
                            $('#label_parent_query').append(new Option(item.poiLabel, item.poiLabel));
                        });
                        form.render("select");
                    }
                }
            });
        }
        ,label:function (val,id){
            if (val){
                admin.req({
                    url: '../../resource/poi/label/list.json?parentId='+val
                    , dataType: 'json'
                    , type: 'get'
                    , async: false
                    , success: function (data) {
                        if (data.success) {
                            $('#'+id).empty().append(new Option('请选择', ''));
                            layui.each(data.data, function (index, item) {
                                $('#'+id).append(new Option(item.poiLabel, item.poiLabel));
                            });
                            form.render("select");
                        }
                    }
                });
            }else{
                $('#'+id).empty();
                form.render("select");
            }
        }
        ,industry: function () {
            admin.req({
                url: '../../resource/industry/root.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        $('#industry').empty().append(new Option('请选择', ''));
                        $('#industry2').empty().append(new Option('请选择', ''));
                        $('#industry3').empty().append(new Option('请选择', ''));
                        $('#industryId_query').empty().append(new Option('请选择', ''));
                        layui.each(data.data, function (index, item) {
                            $('#industry').append(new Option(item.title, item.id));
                            $('#industry2').append(new Option(item.title, item.id));
                            $('#industry3').append(new Option(item.title, item.id));
                            $('#industryId_query').append(new Option(item.title, item.id));
                        });
                        form.render("select");
                    }
                }
            });
        }
        ,scene:function (val,id){
            if (val){
                admin.req({
                    url: '../../resource/industry/scene.json?parentId='+val
                    , dataType: 'json'
                    , type: 'get'
                    , async: false
                    , success: function (data) {
                        if (data.success) {
                            $('#'+id).empty().append(new Option('请选择', ''));
                            layui.each(data.data, function (index, item) {
                                $('#'+id).append(new Option(item.title, item.id));
                            });
                            form.render("select");
                        }
                    }
                });
            }else{
                $('#'+id).empty();
                form.render("select");
            }
        }
        ,down:function (){
            window.open(encodeURI("http://file.hebsckj-hotel.com/excel/PoiTemplate.xlsx"));
        }
        ,reset:function (){
            $("#city-picker").citypicker("reset");
            $('#poiName').val('');
            const select = 'dd[lay-value=""]';
            $('#industryId_query').siblings("div.layui-form-select").find('dl').find(select).click();
            $('#sceneId_query').siblings("div.layui-form-select").find('dl').find(select).click();
            $('#mediaId_query').siblings("div.layui-form-select").find('dl').find(select).click();

            $('#label_parent_query').siblings("div.layui-form-select").find('dl').find(select).click();
            $('#label_name_query').siblings("div.layui-form-select").find('dl').find(select).click();
        }
        , option: function (text, value) {
            const option = new Option();
            option.text = text;
            option.value = value;
            option.disabled = value === 0;
            return option;
        }
        , load: function () {
            fn.media();
            fn.industry();
            fn.parentLabel();
        }
    };
    const tableRender = table.render({
        id: 'user-table'
        , elem: '#user-table'
        , toolbar: '#user-toolbar'
        , url: '../../resource/poi/info.json'
        , page: true
        , response: {
            statusName: 'code'
            , statusCode: 0
            , msgName: 'message'
            , countName: 'total'
            , dataName: 'data'
        }
        , cols: [
            [
                {type: 'checkbox', title: ''}
                , {field: 'poiId', title: '点位编号',width: 120,hide: true}
                , {field: 'deviceId', title: '设备编号',width: 120,hide: true}
                , {field: 'mediaName', title: '媒体方', width: 150,hide: true}
                , {field: 'poiName', title: '点位名称',minWidth: 200}
                , {field: 'materialUrl', title: '预览',align: 'center', width: 100, templet: '#url-tpl'}
                , {field: 'province', title: '省', width: 80}
                , {field: 'city', title: '市', width: 80}
                , {field: 'county', title: '区/县', width: 80}
                , {field: 'poiAddress', title: '点位地址',width: 300,hide: true}
                , {field: 'poiX', title: '经度', width: 100,hide: true}
                , {field: 'poiY', title: '纬度', width: 100,hide: true}
                , {field: 'industryName', title: '使用场景', width: 100}
                , {field: 'sceneName', title: '屏幕类型', width: 100}
                , {field: 'screenNum', title: '屏幕数量',align:'right',width: 100}
                , {field: 'remarks', title: '备注', width: 120,hide: true}
                , {field: 'poiLabel', title: '标签&属性', width: 150,hide: true}
                , {field: 'poiStatus', title: '点位状态',align:'center', width: 120}
                , {field: 'createTime', title: '创建时间', width: 120,hide: true}
                , {field: 'updateTime', title: '修改时间', width: 120,hide: true}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(user-table)', function (obj) {
        const items = table.checkStatus('user-table').data
        if (obj.event === 'del-toolbar'||obj.event === 'update-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                if (obj.event === 'del-toolbar'){
                    const ids = [];
                    layui.each(items, function (index, item) {
                        ids.push(item.id);
                    });
                    fn.del(ids);
                }
                if (obj.event === 'update-toolbar'){
                    if (items.length > 1){
                        layer.msg("选择多个记录！");
                    }else{
                        fn.edit(items[0]);
                    }
                }
            }
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        } else if (obj.event === 'import-toolbar') {
            fn.importOpen();
        } else if(obj.event === 'down-toolbar'){
            fn.down();
        } else if(obj.event === 'reset-toolbar'){
            fn.reset();
        } else if(obj.event === 'plDel-toolbar'){
            fn.plDel();
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(user-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'edit-tool') {
            fn.edit(item);
        } else if (obj.event === 'del-tool') {
            fn.del(item);
        }else if (obj.event === 'show-img') {
            showImg(this.src, false, 1);
        }
    });
    $('#query-field').on('click', function () {
        fn.query();
    });
/*    $('#query-reset').on('click', function () {
        fn.reset();
    });*/
    $('#query-report').on('click', function () {
        fn.report({
            cityPicker:fn.getValue('#city-picker')
            ,poiName:fn.getValue('#poiName')
            ,industryId:fn.getValue('#industryId_query')
            ,sceneId:fn.getValue('#sceneId_query')
            ,mediaId:fn.getValue('#mediaId_query')
            ,poiLabel:fn.getLabelQuery()
            ,poiStatus:fn.getValue('#poi_status_query')
        });
    });

    form.on('select(industry)', function(data){
        fn.scene(data.value,'sceneId_import');
    });
    form.on('select(industry2)', function(data){
        fn.scene(data.value,'sceneId_import2');
    });
    form.on('select(industry3)', function(data){
        fn.scene(data.value,'sceneId_import3');
    });
    form.on('select(industryId_query)', function(data){
        fn.scene(data.value,'sceneId_query');
    });

    form.on('select(label_parent_query)', function(data){
        fn.label(data.value,'label_name_query');
    });

    if ($("div[name='fieldBoxQuery']").length > 0) {
        $('#fieldQuery').show(function () {
            $('#fieldQuery').on('click', function () {
                $("div[name='fieldBoxQuery']").toggle();
            });
        });
    }
    document.getElementById('file2').onchange=function(){
        //1 创建文件读取对象
        var reader=new FileReader();
        //文件存储在file表单元素的files属性中，它是一个数组
        //没有返回值，但是读取完毕后，将读取结果存储在对象的result中
        var fil=document.getElementById('file2').files;
        reader.readAsDataURL(fil[0]);
        //当读取成功后触发
        reader.onload=function(){
            document.getElementById('img').src=reader.result;
        };
    };
    fn.load();
});