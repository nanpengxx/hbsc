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
        dump: function (item) {
            $('#table-form')[0].reset();
            if (item) {
                form.val('table-form', item);
            }else{
                //获取账户默认信息进行回填
                admin.req({
                    url: '../../admin/finance/queryByUserId.json'
                    , contentType: "application/x-www-form-urlencoded;charset=UTF-8"
                    , dataType: 'json'
                    , type: 'get'
                    , data: {}
                    , success: function (data) {
                        if(data.success){
                            form.val('table-form', {financeCompany:data.data.financeCompany,bankName:data.data.bankName,bankNo:data.data.bankNo});
                        }else{
                            layer.msg('获取默认账户信息失败，请手动填写！');
                        }
                    }
                    , error: function () {
                        layer.msg('获取默认账户信息失败，请手动填写！');
                    }
                });
            }
        },
        edit: function (item) {
            fn.dump(item);
            admin.popup({
                type: 1
                , title: item?'编辑申请':'添加申请'
                , area: '100'
                , content: $('#table-form')
                , btn: ['确定', '取消']
                , yes: function (index, layero) {
                    //绑定用户编辑数据提交
                    form.on('submit(table-submit)', function (data) {
                        fn.save((item?'../../../finance/apply_update.json':'../../../finance/apply_money.json'),data.field, function () {
                            layer.close(index);
                            tableRender.reload();
                        });
                    });
                    $('#table-submit').trigger('click');
                }
            });
        }
        , del: function (item) {
            layer.confirm('是否删除选择的充值申请？', {
                title: '删除'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../finance/apply/delete.json'
                    , dataType: 'json'
                    , type: 'delete'
                    , data: {id: item.id}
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
        //查询
        ,query: function () {
            tableRender.reload({
                where: {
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
        save: function (url,data, fn) {
            const load = layer.load();
            admin.req({
                url: url
                , contentType: "application/x-www-form-urlencoded;charset=UTF-8"
                , dataType: 'json'
                , type: 'post'
                , data: data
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
        , url: '../../admin/finance/apply.json'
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
                , {field: 'financeCompany', title: '打款人',width: 150}
                , {field: 'bankName', title: '打款银行',width: 150}
                , {field: 'bankNo', title: '打款账户',width: 200}
                , {field: 'applyMoney', title: '打款金额',align:'right',width: 120}
                , {field: 'remarks', title: '备注信息'}
                , {field: 'createTime', title: '申请时间',hide:true,width: 170}
                , {field: 'salespersonStatus', title: '销售审核',align:'center',width: 100,templet: '#salesperson-status-tpl'}
                , {field: 'salespersonMsg', title: '销售意见',width: 150,hide:true}
                , {field: 'examineStatus', title: '财务审核',align:'center',width: 100,templet: '#examine-status-tpl'}
                , {field: 'examineMsg', title: '财务意见',width: 150,hide:true}
                , {title: '操作', align: 'center', toolbar: '#table-tool',width: 170,fixed:'right'}
            ]
        ]
    });

    table.on('toolbar(finance-table)', function (obj) {
        const items = table.checkStatus('finance-table').data;
        if (obj.event === 'add-toolbar') {
            fn.edit();
        } else if (obj.event === 'edit-toolbar' || obj.event === 'del-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                if (obj.event === 'edit-toolbar') {
                    fn.edit(items[0]);
                } else if (obj.event === 'del-toolbar') {
                    fn.del(items[0]);
                }
            }
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(finance-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'edit-tool') {
            fn.edit(item);
        } else if (obj.event === 'del-tool') {
            fn.del(item);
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