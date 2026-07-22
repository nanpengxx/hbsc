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
    const fn = {
        openPassword: function (fromData) {
            $('#password-form')[0].reset();//清空表单
            if($('#userType').val()=='1'){
                admin.popup({
                    type: 1
                    , title: '输入密码'
                    , area: '100'
                    , content: $('#password-form')
                    , btn: ['确定', '取消']
                    , yes: function (index) {
                        //绑定用户编辑数据提交
                        form.on('submit(password-submit)', function (data) {
                            fn.passWordYZ(data.field, function () {
                                layer.close(index);
                                fn.save(fromData);
                                tableRender.reload();
                            });
                        });
                        $('#password-submit').trigger('click');
                    }
                });
            }else{
                fn.save(fromData);
            }
        },
        passWordYZ: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../transaction/order/password.json'
                , dataType: 'json'
                , type: 'post'
                , data: {passWord: $('#passWord').val()}
                , success: function (data) {
                    layer.close(load);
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
        dump: function (item) {
            $('#table-form')[0].reset();
            if (item) {
                if($('#userType').val()=='1'){
                    form.val('table-form', item);
                }else{
                    form.val('table-form', {id:item.id,examineStatus:item.salespersonStatus,examineMsg:item.salespersonMsg});
                }
            }
        },
        edit: function (item) {
            fn.dump(item);
            admin.popup({
                type: 1
                , title: '充值审核'
                , area: '100'
                , id: 'LAY_EDIT'
                , content: $('#table-form')
                , btn: ['确定', '取消']
                , yes: function (index, layero) {
                    //绑定用户编辑数据提交
                    form.on('submit(table-submit)', function (data) {
                        layer.close(index);
                        fn.openPassword(data.field);
                    });
                    $('#table-submit').trigger('click');
                }
            });
        },
        //查询
        query: function () {
            tableRender.reload({
                where: {
                    userName:$('#q_userName').val(),
                    examineStatus:$('#q_examineStatus').val(),
                    company:$('#q_company').val(),
                    bankName:$('#q_bankName').val(),
                    bankNo:$('#q_bankNo').val()
                }
                , page: {
                    curr: 1
                }
            });
        },
        save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../admin/finance/apply/examine.json'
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
        id: 'finance-table'
        , elem: '#finance-table'
        , toolbar: '#finance-toolbar'
        , url: '../../admin/finance/apply_all.json'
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
                {type: 'radio'}
                , {field: 'userName', title: '申请用户',width: 150}
                , {field: 'financeCompany', title: '打款人',width: 150}
                , {field: 'bankName', title: '打款银行',width: 150}
                , {field: 'bankNo', title: '打款账户',width: 200}
                , {field: 'applyMoney', title: '打款金额',align:'right',width: 120}
                , {field: 'remarks', title: '备注信息',width: 150}
                , {field: 'createTime', title: '申请时间',hide:true,width: 170}
                , {field: 'salespersonStatus', title: '销售审核',align:'center',width: 100,templet: '#salesperson-status-tpl'}
                , {field: 'salespersonMsg', title: '销售意见',width: 150,hide:true}
                , {field: 'examineStatus', title: '财务审核',align:'center',width: 100,templet: '#examine-status-tpl'}
                , {field: 'examineMsg', title: '财务意见',width: 150,hide:true}
                , {title: '操作', align: 'center', toolbar: '#table-tool',width: 120,fixed:'right'}
            ]
        ]
    });

    //绑定工具栏事件
    table.on('toolbar(finance-table)', function (obj) {
        const items = table.checkStatus('finance-table').data;
        if (obj.event === 'query-toolbar') {
            fn.query();
        } else if (obj.event === 'examine-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                fn.edit(items[0]);
            }
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(finance-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'examine-tool') {
            fn.edit(item);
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