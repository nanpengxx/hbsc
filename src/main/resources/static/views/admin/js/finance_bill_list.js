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
    const fn = {
        query: function () {
            tableRender.reload({
                where: {
                    userName:$('#s_name').val(),
                    billNo:$('#s_billNo').val(),
                    bankName:$('#s_bankName').val(),
                    company:$('#s_company').val()
                }
                , page: {
                    curr: 1
                }
            });
        },
        edit: function (item) {
            form.val('finance-detail-form',item);
            admin.popup({
                type: 1
                , title: '详情'
                , area: '100'
                , content: $('#finance-detail-form')
                , yes: function (index) {
                }
            });
        }
    };
    const tableRender = table.render({
        id: 'finance-table'
        , elem: '#finance-table'
        , toolbar: '#finance-toolbar'
        , url: '../../admin/finance/list.json'
        , page: true
        , where: {}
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
                ,{field: 'userType',align:'left',title:'用户类型',width:96,templet: '#userType-tpl'}
                , {field: 'billType', title: '抬头类型', align:'center',width: 86}
                , {field: 'billNo', title: '税号', width: 177}
                , {field: 'billRate', title: '税率', hide: true}
                , {field: 'billBankName', title: '开户银行', hide: true}
                , {field: 'billBankNo', title: '银行账户', hide: true}
                , {field: 'company', title: '名称'}
                , {field: 'companyAddr', title: '地址'}
                , {field: 'companyTelephone', title: '电话'}
                , {title: '操作', align: 'center', toolbar: '#finance-bill-list-tool', width: 80}
            ]
        ]
    });
    //绑定表格数据行操作事件
    table.on('tool(finance-table)', function (obj) {
        const item = obj.data;
        if (obj.event == 'bill-detail-tool') {
            fn.edit(item);
        }
    });
    //绑定工具栏事件
    table.on('toolbar(finance-table)', function (obj) {
        const items = table.checkStatus('finance-table').data;
        if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
        if(obj.event==='detail-toolbar'){
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                fn.edit(items[0]);
            }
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