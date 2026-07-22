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
                    userName:$('#s_name').val(),
                    billNo:$('#s_billNo').val(),
                    company:$('#s_company').val(),
                    bankNo:$('#s_bankNo').val(),
                    bankName:$('#s_bankName').val()
                }
                , page: {
                    curr: 1
                }
            });
        },
        edit: function (formId, submitId, url) {
            admin.popup({
                type: 1
                , title: '财务信息'
                , area: '100'
                , content: $('#' + formId + '')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    form.on('submit(' + submitId + ')', function (data) {
                        fn.save(data.field, url, function () {
                            layer.close(index);
                            fn.financeInfo();
                        });
                    });
                    $('#' + submitId + '').trigger('click');
                }
            });
        },
        financeInfo: function () {
            admin.req({
                url: '../../admin/finance/queryByUserId.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    if(data.data==null){
                        $('#finance-form')[0].reset();
                        $('#finance-edit-form')[0].reset();
                    }else{
                        form.val('finance-form', data.data);
                        form.val('finance-edit-form', data.data);
                    }
                }
            });
        },
        scFinanceInfo: function () {
            admin.req({
                url: '../../admin/finance/queryByType.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    if (data.data == null) {
                        layer.msg("三川财务信息暂未填写!");
                        return;
                    }
                    form.val('finance-edit-form', data.data);
                    fn.scFinanceInfoEdit();
                }
            });
        },
        scFinanceInfoEdit: function () {
            admin.popup({
                type: 1
                , title: '三川财务信息'
                , area: '190'
                , content: $('#finance-edit-form')
                , yes: function (index) {
                }
            });
        }
        //查询
        , save: function (data, url, fn) {
            const load = layer.load();
            admin.req({
                url: url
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
        del: function (id) {
            layer.confirm('是否删财务信息?', {
                title: '删除'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../admin/finance/delete.json?id=' + id
                    , contentType: "application/json;charset=UTF-8"
                    , dataType: 'json'
                    , type: 'delete'
                    , success: function (data) {
                        layer.msg(data.message);
                        layer.close(load);
                        fn.financeInfo();
                    }
                });
            });
        },
    };
    const tableRender = table.render({
        id: 'finance-table'
        , elem: '#finance-table'
        , toolbar: '#finance-toolbar'
        , url: '../../admin/finance/list.json'
        , page: true
        , where: {
            bankNo: $('#s_bankNo').val(),
            bankName: $('#s_bankName').val(),
            userName: $('#s_name').val(),
            company: $('#s_company').val()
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
                , {field: 'userType', title: '用户类型', width: 90, templet: '#user-type-tpl'}
                , {field: 'bankNo', title: '银行账户'}
                , {field: 'bankName', title: '开户行'}
                , {field: 'financeCompany', title: '公司名称'}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(finance-table)', function (obj) {
        const items = table.checkStatus('finance-table').data;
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
        } else if (obj.event === 'detail-toolbar') {
            fn.detailInfo();　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　　
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(finance-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'edit-tool') {
            $('#username-div').show();
            fn.edit(item);
        }
        if (obj.event == 'del-tool') {
            fn.del(item);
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
    //加载初始数据
    fn.financeInfo();
    $('#query-field').on('click', function () {
        fn.query();
    });
    $('#bnt-finance').on('click', function () {
        financeFormDisableStatus(false);
        fn.financeInfo();
        fn.edit('finance-edit-form', 'finance-edit-submit', '../../admin/finance/saveFinance.json');
        return false;
    });
    //查看三川财务信息
    $('#bnt-sc-finance').on('click', function () {
        financeFormDisableStatus(true);
        $('#finance-edit-form')[0].reset();
        fn.scFinanceInfo();
        return false;
    });

    $('#bnt-del-finance').on('click', function () {
        const  id=$('#id').val();
        const bankName=$('#bankName').val();
        if(bankName==null||bankName==''){
            layer.msg('无可删除数据');
            return false;
        }
        if(id==null||id==''){
            layer.msg('无可删除数据');
            return false;
        }
        fn.del(id);
        return false;
    });
    //表单不可用
    function financeFormDisableStatus(status) {
        //邮寄信息
        $('#bankNameId').attr("disabled", status);
        $('#bankNoId').attr("disabled", status);
        $('#financeCompanyId').attr("disabled", status);
    }
});