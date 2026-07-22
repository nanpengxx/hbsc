layui.config({
    base: '../../layui-admin/'
}).extend({
    index: 'lib/index'
}).use(['index', 'table','tableMerge','element'], function () {
    const $ = layui.$;
    const element = layui.element;
    const admin = layui.admin;
    const layer = layui.layer;
    const table = layui.table;
    const util = layui.util;
    const form = layui.form;
    const cityPicker = $("#city-picker").citypicker();
    const tableMerge = layui.tableMerge;
    const fn = {
        getValue:function (item) {
            return $(item).val();
        }
        ,speed:function(val,type){
            layer.closeAll();
            element.progress('progress', '0%');
            const progressLayer = layer.open({
                type: 1,
                title: false,
                closeBtn: 0,
                btn: false,
                area: '50%',
                skin: 'shadows',
                content: $('#show')
            });
            const scanTime = 1000;
            var timer = setInterval(function (){
                admin.req({
                    url: '../../speed/progress/info.json?jobId='+val
                    , dataType: 'json'
                    , type: 'get'
                    , success: function (data) {
                        if (data.success) {
                            element.progress('progress', data.data.progress);
                        }
                        if (data.data.status!==1){
                            clearInterval(timer);
                            layer.closeAll();
                            if(type ==1){
                                layer.msg(data.data.msg)
                            }else{
                                window.location.href=encodeURI("../../report/download.json?fileName="+data.data.msg);
                            }
                        }
                    }
                });
            }, scanTime);
        }
        //加载顶级菜单
        , root: function () {
            admin.req({
                url: '../../resource/adsType/root.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        $('#adsTypeId').empty().append(new Option('请选择', ''));
                        layui.each(data.data, function (index, item) {
                            $('#adsTypeId').append(new Option(item.title, item.id));
                        });
                        form.render("select");
                    }
                }
            });
        }
        , query: function () {
            tableRender.reload({
                where: {
                    cityPicker:fn.getValue('#city-picker')
                    ,poiName:fn.getValue('#poiName')
                    ,industryId:fn.getValue('#industryId_query')
                    ,sceneId:fn.getValue('#sceneId_query')
                    ,mediaId:fn.getValue('#mediaId_query')
                    ,poiLabel:fn.getLabelQuery()
                }
                , page: {
                    curr: 1
                }
            });
        }
        ,report:function (val){
            val.jobId = this.uuid();
            this.speed(val.jobId,2);
            admin.req({
                url: '../../resource/price/down.json'
                , type: 'post'
                , data: val
            });
        }
        ,bulkPricingOpen: function (){
            $("#city-picker-from").citypicker("reset");
            $('#price_from').val('');
            const select = 'dd[lay-value=""]';
            $('#adsTypeId').siblings("div.layui-form-select").find('dl').find(select).click();
            $('#adslotId_from').siblings("div.layui-form-select").find('dl').find(select).click();
            $('#industry').siblings("div.layui-form-select").find('dl').find(select).click();
            $('#sceneId_import').siblings("div.layui-form-select").find('dl').find(select).click();
            $('#label_parent_query2').siblings("div.layui-form-select").find('dl').find(select).click();
            $('#label_name_query2').siblings("div.layui-form-select").find('dl').find(select).click();
            admin.popup({
                type: 1
                , title: '批量定价'
                , area: ['600px','100']
                , content: $('#bulkPricing-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(bulkPricing-submit)', function (data) {
                        fn.bulkPricingSave(data.field);
                    });
                    $('#bulkPricing-submit').trigger('click');
                }
            });
        }
        ,uuid:function (){
            var d = new Date().getTime();
            if (window.performance && typeof window.performance.now === "function") {
                d += performance.now();
            }
            var uuid = 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function (c) {
                var r = (d + Math.random() * 16) % 16 | 0;
                d = Math.floor(d / 16);
                return (c == 'x' ? r : (r & 0x3 | 0x8)).toString(16);
            });
            return uuid;
        }
        , bulkPricingSave: function (data, fn) {
            data.jobId = this.uuid();
            data.poiLabel = this.getLabelQuery2();
            this.speed(data.jobId,1);
            admin.req({
                url: '../../resource/price/bulkPricingSave.josn'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'put'
                , data: JSON.stringify(data)
            });
        }
        , edit: function (item) {
            form.val('price-form', item);//表单赋值
            admin.popup({
                type: 1
                , title: '点位定价'
                , area: '100'
                , content: $('#price-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(price-submit)', function (data) {
                        fn.save(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#price-submit').trigger('click');
                }
            });
        }
        //保存（POST：添加；PUT：修改）
        , save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../resource/price/save.josn'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'put'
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
        , media: function () {
            admin.req({
                url: '../../resource/media/node.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        $('#mediaId').empty().append(new Option('请选择', ''));
                        $('#mediaId_query').empty().append(new Option('请选择', ''));

                        layui.each(data.data, function (index, item) {
                            $('#mediaId').append(new Option(item.mediaName, item.mediaId));
                            $('#mediaId_query').append(new Option(item.mediaName, item.mediaId));
                        });
                        form.render("select");
                    }
                }
            });
        }
        ,industry: function () {
            admin.req({
                url: '../../resource/industry/root.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        $('#industry').empty().append(new Option('请选择', ''));
                        $('#industryId_query').empty().append(new Option('请选择', ''));
                        layui.each(data.data, function (index, item) {
                            $('#industry').append(new Option(item.title, item.id));
                            $('#industryId_query').append(new Option(item.title, item.id));
                        });
                        form.render("select");
                    }
                }
            });
        }
        ,adslot:function (val,id){
            if (val){
                admin.req({
                    url: '../../resource/adsType/adslot.json?parentId='+val
                    , dataType: 'json'
                    , type: 'get'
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
        ,scene:function (val,id){
            if (val){
                admin.req({
                    url: '../../resource/industry/scene.json?parentId='+val
                    , dataType: 'json'
                    , type: 'get'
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
        ,parentLabel: function () {
            admin.req({
                url: '../../resource/poi/label/root.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        $('#label_parent_query').empty().append(new Option('请选择', ''));
                        $('#label_parent_query2').empty().append(new Option('请选择', ''));
                        layui.each(data.data, function (index, item) {
                            $('#label_parent_query').append(new Option(item.poiLabel, item.poiLabel));
                            $('#label_parent_query2').append(new Option(item.poiLabel, item.poiLabel));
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
        ,getLabelQuery:function (){
            if(fn.getValue('#label_parent_query')&&fn.getValue('#label_name_query')){
                return fn.getValue('#label_parent_query')+":"+fn.getValue('#label_name_query');
            }
            return null;
        }
        ,getLabelQuery2:function (){
            if(fn.getValue('#label_parent_query2')&&fn.getValue('#label_name_query2')){
                return fn.getValue('#label_parent_query2')+":"+fn.getValue('#label_name_query2');
            }
            return null;
        }
        , load: function () {
            fn.media();
            fn.industry();
            fn.root();
            fn.parentLabel();
        }
    };
    const tableRender = table.render({
        id: 'price-table'
        , elem: '#price-table'
        , toolbar: '#price-toolbar'
        , url: '../../resource/price/list.json'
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
                  {type: 'radio',merge: ['poiId'],title: ''}
                , {field: 'poiId',merge: true,title: '点位编号',width: 120,hide: true}
                , {field: 'deviceId',merge: ['poiId','deviceId'],title: '设备编号',width: 120,hide: true}
                , {field: 'mediaName',merge: ['poiId','mediaName'],title: '媒体方', width: 150,hide: true}
                , {field: 'poiName',merge: ['poiId','poiName'],title: '点位名称',minWidth: 200}
                , {field: 'province',merge: ['poiId','province'], title: '省', width: 80}
                , {field: 'city', merge: ['poiId','city'],title: '市', width: 80}
                , {field: 'county',merge: ['poiId','county'], title: '区/县', width: 80}
                , {field: 'poiAddress',merge: ['poiId','poiAddress'], title: '点位地址', width: 300,hide: true}
                , {field: 'industryName',merge: ['poiId','industryName'],title: '使用场景', width: 100}
                , {field: 'sceneName', merge: ['poiId','sceneName'],title: '屏幕类型', width: 120,hide: true}
                , {field: 'screenNum',merge: ['poiId','screenNum'], title: '屏幕数量',align:'right',width: 90}
                , {field: 'poiLabel',merge: ['poiId','poiLabel'], title: '标签&属性', width: 150,hide: true}
                , {field: 'adsTypeName', title: '广告类型', width: 100}
                , {field: 'adslotName', title: '广告位', width: 130}
                , {field: 'price', title: '定价(单屏/天)',align:'right',width: 120}
                , {field: 'updateUser', title: '定价用户', width: 100,hide: true}
                , {field: 'updateTime', title: '定价时间', width: 180,hide: true}
                , {title: '操作', align: 'center', toolbar: '#price-tool',width: 80}
            ]
        ]
        ,done:function (){
            tableMerge.render(this);
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(price-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'price') {
            fn.edit(item);
        }
    });
    //绑定工具栏事件
    table.on('toolbar(price-table)', function (obj) {
        const items = table.checkStatus('price-table').data
        if (obj.event === 'bulkPricing-toolbar') {
            fn.bulkPricingOpen();
        } else if(obj.event === 'reset-toolbar'){
            fn.reset();
        }
    });

    $('#query-field').on('click', function () {
        fn.query();
    });

    $('#query-report').on('click', function () {
        fn.report({
            cityPicker:fn.getValue('#city-picker')
            ,poiName:fn.getValue('#poiName')
            ,industryId:fn.getValue('#industryId_query')
            ,sceneId:fn.getValue('#sceneId_query')
            ,mediaId:fn.getValue('#mediaId_query')
            ,poiLabel:fn.getLabelQuery()
        });
    });

    form.on('select(industry)', function(data){
        fn.scene(data.value,'sceneId_import');
    });

    form.on('select(industryId_query)', function(data){
        fn.scene(data.value,'sceneId_query');
    });

    form.on('select(adsTypeId)', function(data){
        fn.adslot(data.value,'adslotId_from');
    });

    form.on('select(label_parent_query)', function(data){
        fn.label(data.value,'label_name_query');
    });

    form.on('select(label_parent_query2)', function(data){
        fn.label(data.value,'label_name_query2');
    });
    if ($("div[name='fieldBoxQuery']").length > 0) {
        $('#fieldQuery').show(function () {
            $('#fieldQuery').on('click', function () {
                $("div[name='fieldBoxQuery']").toggle();
            });
        });
    }
    fn.load();
});