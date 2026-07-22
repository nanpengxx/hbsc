layui.config({
    base: '../../layui-admin/'
}).extend({
    index: 'lib/index'
}).use(['index', 'table', 'laydate'], function () {
    const $ = layui.$;
    const admin = layui.admin;
    const layer = layui.layer;
    const table = layui.table;
    const laydate = layui.laydate;
    const util = layui.util;
    const form=layui.form;
    const date = {
        //获取当前时间段
        now: function (fmt) {
            const now = new Date();
            const now1 = new Date();
            now1.setDate(now.getDate() - 30);
            const date1 = util.toDateString(now1, fmt);
            now.setDate(now.getDate() + 1);
            const date2 = util.toDateString(now, fmt);
            return {date1: date1, date2: date2};
        }
        //获取要查询的时间范围
        , range: function (item) {
            const date = $(item).val().split("~");
            if (date.length === 2) {
                return {date1: date[0].trim(), date2: date[1].trim()};
            } else if (date.length === 1) {
                return {date1: date[0].trim(), date2: null};
            }
            return {date1: null, date2: null};
        }
    }
    laydate.render({
        elem: '#createTime'
        , range: '~'
        , format: 'yyyy-MM-dd'
        , btns: ['confirm']
        , value: date.now('yyyy-MM-dd').date1 + ' ~ ' + date.now('yyyy-MM-dd').date2
    });
    const fn = {
        //查询
        query: function () {
            tableRender.reload({
                where: {
                    startTime: date.range('#createTime').date1
                    , endTime: date.range('#createTime').date2
                    , userName: $('#s_username').val()
                }
                , page: {
                    curr: 1
                }
            });
        }
        , type: function () {
            admin.req({
                url: '../../admin/user/type.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        layui.each(data.data, function (index, item) {
                            $('#type').append(fn.option(item.typeExplain, item.type));
                        });
                        form.render("select");
                    }
                }
            });
        }
        , detail: function (items) {
            fn.detailInfo(items.orderId);
            admin.popup({
                type: 1
                , title: '交易详情'
                ,area: '600px'
                , content: $('#order-info-form')
                , yes: function (index) {
                    layer.closeAll();
                }
            });
        },
        detailInfo: function (orderId) {
            admin.req({
                url: '../../transaction/order/query.json?orderId=' + orderId
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    form.val('order-info-form', data.data);
                    $("#orderId").attr("disabled", true).addClass('layui-disabled');
                    $('#orderName').attr("disabled", true).addClass('layui-disabled');
                    $('#payMoney').attr("disabled", true).addClass('layui-disabled');
                }
            });
        }
        ,down:function(){
            const load = layer.load();
            admin.req({
                url: '../../admin/finance/apply/bill/down.json'
                , type: 'post'
                , data: {   startTime: date.range('#createTime').date1
                    , endTime: date.range('#createTime').date2
                    , userName: $('#s_username').val()
                }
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
        ,applyInfo:function(item){
            admin.popup({
                type: 1
                , title: '申请开票信息'
                , area: '100'
                , content: $('#apply-bill-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(apply-bill-submit)', function (data) {
                        fn.save(item, function () {
                            layer.close(index);
                        });
                    });
                    $('#apply-bill-submit').trigger('click');
                }
            });
        }
        , save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: "../../admin/finance/apply/bill/apply.json"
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
        },
    };
    const tableRender = table.render({
        id: 'recharge-detail-table'
        , elem: '#recharge-detail-table'
        , toolbar: '#recharge-detail-toolbar'
        , url: '../../admin/finance/recharge/detail/bill_list.json'
        , page: true
        , where: {
            startTime: date.now('yyyy-MM-dd').date1
            , endTime: date.now('yyyy-MM-dd').date2
            , userName: $('#s_username').val()
        }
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
                , {field: 'userName', title: '用户名称',align: 'left',width:120}
                ,{field: 'company',align:'left',title:'公司名称',width:150,hide:true}
                ,{field: 'userType',align:'left',title:'用户类型',width:96,templet: '#userType-tpl'}
                , {field: 'rechargeAmount', align: 'right', title: '交易金额(元)',width:120}
                ,{
                field: 'billType', title: '是否开票', width: 100, align: 'center', templet: function (d) {
                    if(d.billType=='1'){
                        return '已开票';
                    }
                    return '未开票';
                }
            } ,{field: 'content',align:'left',title:'交易内容'}
                , {field: 'createTime', align: 'center', title: '交易时间',width:167}
                , {title: '操作', align: 'center', toolbar: '#recharge-detail-tool', width: 80}
            ]
        ]
    });

    //绑定工具栏事件
    table.on('toolbar(recharge-detail-table)', function (obj) {
        const items = table.checkStatus('recharge-detail-table').data;
        if (obj.event === 'query-toolbar') {
            fn.query();
        } else if (obj.event === 'reset-toolbar') {
            $('#s_username').val("");
            $('#s_type').val("");
            form.render("select");
            layer.msg("查询条件重置成功！");
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }else if(obj.event==='apply-toolbar'){
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
                return;
            }
            const orderItems = {billAmount:0,orderIds: []};
            layui.each(items, function (index, item) {
                orderItems.orderIds.push(item.orderId);
                orderItems.billAmount+=Math.abs(item.rechargeAmount);
            })
            $('#billAmount').val(orderItems.billAmount);
            fn.applyInfo(orderItems);
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(recharge-detail-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'detail-tool') {
            fn.detail(item);
        }else if(obj.event === 'exchange-tool'){
            $('#s_username').val(item.userName);
            fn.query();
        }
    });
    if ($("div[name='fieldBoxQuery']").length > 0) {
        $('#fieldQuery').show(function () {
            $('#fieldQuery').on('click', function () {
                $("div[name='fieldBoxQuery']").toggle();
            });
        });
    }
    $('#query-field').on('click', function () {
        fn.query();
    });
    $('#down-field').on('click',function(){
        fn.down();
    });
});