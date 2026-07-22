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
            const date1 = util.toDateString(now, fmt);
            now.setDate(now.getDate() + 1);
            const date2 = util.toDateString(now, fmt);
            return {date1: date1, date2: date2};
        }
    }
    const fn = {
        dump: function (item) {
            if (item) {
                form.val('finance-form', item);
            } else {
                $('#finance')[0].reset();//清空表单
            }
        },
        query: function () {
            tableRender.reload({
                where: {
                    username:$('#s_name').val(),
                    status:$('#s_status').val(),
                    payStatus:$('#s_payStatus').val()
                }
                , page: {
                    curr: 1
                }
            });
        },
        cancel: function (items) {
            const load = layer.load();
            admin.req({
                url: '../../admin/finance/withdrawal/cancel.json?id='+items.id
                , contentType: "application/json;charset=UTF-8"
                , type: 'post'
                , success: function (data) {
                    layer.msg(data.message);
                    layer.close(load);
                    if (data.success) {
                        tableRender.reload();
                    }
                }
            });
        }
    };
    const tableRender = table.render({
        id: 'finance-withdrawal-table'
        , elem: '#finance-withdrawal-table'
        , toolbar: '#finance-withdrawal-toolbar'
        , url: '../../admin/finance/withdrawal/list.json'
        , page: true
        , where: {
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
                , {field: 'username', title: '用户名称'}
                 ,{field:'bonusAmount',title:'提现金额(元)',align:'right'}
                , {field: 'bankNo', title: '银行账户'}
                , {field: 'bankName', title: '开户行'}
                , {field: 'financeCompany', title: '公司名称'}
                , {field: 'status', title: '状态', align: 'center', width: 68, templet: '#status-tpl'}
                , {field: 'payStatus', title: '支付状态', align: 'center', width: 90, templet: '#pay-status-tpl'}
                , {fixed: 'right', title: '操作', align: 'center', toolbar: '#finance-withdrawal-tool', width: 106}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(finance-withdrawal-table)', function (obj) {
        const items = table.checkStatus('finance-withdrawal-table').data;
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
    table.on('tool(finance-withdrawal-table)', function (obj) {
        const item = obj.data;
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