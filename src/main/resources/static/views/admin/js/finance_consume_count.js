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
        elem: '#createTimeDetail'
        , range: '~'
        , format: 'yyyy-MM-dd'
        , btns: ['confirm']
        , value: date.now('yyyy-MM-dd').date1 + ' ~ ' + date.now('yyyy-MM-dd').date2
    });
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
                    startTime: date.range('#createTimeDetail').date1
                    , endTime: date.range('#createTimeDetail').date2
                    , userName: $('#s_name_detail').val()
                }
                , page: {
                    curr: 1
                }
            });
        },
        queryCount: function () {
            tableCountRender.reload({
                where: {
                    startTime: date.range('#createTime').date1
                    , endTime: date.range('#createTime').date2
                    , userName: $('#s_name').val()
                }
                , page: {
                    curr: 1
                }
            });
        }
        , down: function () {
            const load = layer.load();
            admin.req({
                url: '../../admin/finance/consume/count/down.json'
                , type: 'post'
                , data: {
                    startTime: date.range('#createTimeDetail').date1
                    , endTime: date.range('#createTimeDetail').date2
                    , userName: $('#s_name_detail').val()
                }
                , success: function (data) {
                    if (data.success) {
                        window.location.href = encodeURI("../../report/download.json?fileName=" + data.message);
                    } else {
                        layer.msg(data.message);
                    }
                    layer.close(load);
                }
            });
        }, countDown: function () {
            const load = layer.load();
            admin.req({
                url: '../../admin/finance/consume/count/down1.json'
                , type: 'post'
                , data: {
                    startTime: date.range('#createTime').date1
                    , endTime: date.range('#createTime').date2
                    ,userName: $('#s_name').val()
                }
                , success: function (data) {
                    if (data.success) {
                        window.location.href = encodeURI("../../report/download.json?fileName=" + data.message);
                    } else {
                        layer.msg(data.message);
                    }
                    layer.close(load);
                }
            });
        }

    };
    const tableRender = table.render({
        id: 'consume-count-detail-table'
        , elem: '#consume-count-detail-table'
        , toolbar: '#consume-count-detail-toolbar'
        , url: '../../admin/finance/consume/count/list.json'
        , page: true
        , where: {
            startTime: date.now('yyyy-MM-dd').date1
            , endTime: date.now('yyyy-MM-dd').date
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
                , {field: 'username', title: '用户名称',minWidth:105, align: 'left'}
                , {field: 'userType', title: '用户类型', width: 90, templet: '#type-detail-tpl'}
                , {field: 'rechargeAmount', title: '消费金额(元)', align: 'right', width: 120}
                , {field: 'orderId', title: '订单编号', align: 'left', width: 210}
                , {field: 'orderName', title: '订单名称', align: 'left'}
                , {field: 'createTime', title: '交易时间', align: 'center', width: 163}
            ]
        ]
    });

    //绑定工具栏事件
    table.on('toolbar(consume-count-detail-table)', function (obj) {
        const items = table.checkStatus('consume-count-detail-table').data;
        if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
    });
    if ($("div[name='fieldBoxQuery']").length > 0) {
        $('#fieldQuery').show(function () {
            $('#fieldQuery').on('click', function () {
                $("div[name='fieldBoxQuery']").toggle();
            });
        });
    }
    $('#query-field-detail').on('click', function () {
        fn.query();
    });
    $('#down-field-detail').on('click', function () {
        fn.down();
    });
    //消费统计类信息
    const tableCountRender = table.render({
        id: 'consume-count-table'
        , elem: '#consume-count-table'
        , toolbar: '#consume-count-toolbar'
        , url: '../../admin/finance/consume/count/list1.json'
        , page: true
        , where: {
            startTime: date.now('yyyy-MM-dd').date1
            , endTime: date.now('yyyy-MM-dd').date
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
                , {field: 'userType', title: '用户类型', width: 90, templet: '#type-tpl'}
                , {field: 'rechargeAmount', title: '消费金额(元)', align: 'right', width: 120}
                , {field: 'orderNumber', title: '订单数量', align: 'right', width: 100}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(consume-count-table)', function (obj) {
        const items = table.checkStatus('consume-count-table').data;
        if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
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
        fn.queryCount();
    });
    $('#down-field').on('click', function () {
        fn.countDown();
    });

});