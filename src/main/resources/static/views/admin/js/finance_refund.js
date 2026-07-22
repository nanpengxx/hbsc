layui.config({
    base: '../../layui-admin/'
}).extend({
    index: 'lib/index'
}).use(['index', 'table', 'laydate'], function () {
    const $ = layui.$;
    const form = layui.form;
    const admin = layui.admin;
    const layer = layui.layer;
    const table = layui.table;
    const laydate = layui.laydate;
    const util = layui.util;
    const date = {
        //获取当前时间段
        now: function (fmt) {
            const now = new Date();
            const date1 = util.toDateString(now, fmt);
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
    const fn = {

        dump: function (item) {
            if (item) {
                form.val('recharge-form', {
                    'userName': item.userName,
                    'userId': item.userId
                });
            } else {
                $('#recharge-form')[0].reset();//清空表单
            }
        },
        edit: function (item) {
            fn.dump(item);
            admin.popup({
                type: 1
                , title: item.type == 1 ? '退款' : '充值'
                , area: '100'
                , content: $('#recharge-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    $('#type').val(item.type);
                    form.on('submit(recharge-submit)', function (data) {
                        fn.save(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#recharge-submit').trigger('click');
                }
            });
        },
        //查询
        query: function () {
            tableRender.reload({
                where: {
                    userName: $('#s_username').val()
                }
                , page: {
                    curr: 1
                }
            });
        }
        //删除
        , cancel: function (items) {
            layer.confirm('是否撤退款申请？', {
                title: '撤销'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {

                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../admin/finance/recharge/cancel.json'
                    , contentType: "application/json;charset=UTF-8"
                    , dataType: 'json'
                    , type: 'POST'
                    , data: JSON.stringify(items)
                    , success: function (data) {
                        layer.msg(data.message);
                        layer.close(load);
                        if (data.success) {
                            tableRender.reload();
                        }
                    }
                });
            });
        },
        save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../admin/finance/recharge/refund.json'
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
    };
    const tableRender = table.render({
        id: 'logger-table'
        , elem: '#logger-table'
        , toolbar: '#logger-toolbar'
        , url: '../../admin/finance/recharge/list.json'
        , page: true
        , where: {
            userName: $('#s_username').val()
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
                , {field: 'userName', title: '用户名称'}
                , {field: 'totalBalance', align: 'right', title: '账户余额(元)'}
                , {field: 'frozenAmount', align: 'right', title: '冻结金额'}
                , {field: 'lastTime', title: '最后一次冲值时间',width:120}
                , {field: 'rechargeNumbers', align: 'right', title: '累计充值次数', width: 114}
                ,{field:'consumeAmount',align: 'right',title: '累计消费金额',width:114}
                , {field: 'totalAmount', align: 'right', title: '累计充值金额(元)', width: 140}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(logger-table)', function (obj) {
        const items = table.checkStatus('logger-table').data;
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
    table.on('tool(logger-table)', function (obj) {
        const item = obj.data;
        if (obj.event == 'refund-tool') {
            item.type = 1;
            $('#recharge-form')[0].reset();
            fn.edit(item);
        }
        if (obj.event == 'cancel-tool') {
            fn.cancel(item);
        }
    });
    laydate.render({
        elem: '#createTime'
        , range: '~'
        , format: 'yyyy-MM-dd'
        , btns: ['confirm']
        , value: date.now('yyyy-MM-dd').date1 + ' ~ ' + date.now('yyyy-MM-dd').date2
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