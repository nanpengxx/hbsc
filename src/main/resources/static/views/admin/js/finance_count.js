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
    const form = layui.form;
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
            });
        },
        format: function (num) {
            if (num == null) {
                num = '';
            }
            return (num + '').replace(/(\d{1,3})(?=(\d{3})+(?:$|\.))/g, '$1,');
        }
        , detail: function (items) {
            fn.detailInfo(items.orderId);
            admin.popup({
                type: 1
                , title: '交易详情'
                , area: '600px'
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
    };
    const tableRender = table.render({
        id: 'recharge-detail-table'
        , elem: '#recharge-detail-table'
        , toolbar: '#recharge-detail-toolbar'
        , url: '../../admin/finance/finance/count/queryAll.json'
        , page: true
        , where: {
            startTime: date.now('yyyy-MM-dd').date1
            , endTime:  date.now('yyyy-MM-dd').date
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
                {type: 'radio', title: ''}
                , {field: 'username', title: '用户名称', align: 'left'}
                , {field: 'rechargeTotal', align: 'right', title: '充值金额(元)', width: 160,templet:function(d){
                    return fn.format(d.rechargeTotal);
                }}
                , {field: 'rechargeUser', align: 'right', title: '充值用户', width: 160
                }
            ]
        ]
    });

    //绑定工具栏事件
    table.on('toolbar(recharge-detail-table)', function (obj) {
        const items = table.checkStatus('recharge-detail-table').data;
        if (obj.event === 'query-toolbar') {
            fn.query();
        } else if (obj.event === 'del-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                const ids = [];
                layui.each(items, function (index, item) {
                    ids.push(item.id);
                });
                fn.del(ids);
            }
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(recharge-detail-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'detail-tool') {
            fn.detail(item);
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
});