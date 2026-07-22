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
        del: function (id) {
            layer.confirm('是否删除发票及邮寄地址信息?', {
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
        financeInfo: function () {
            admin.req({
                url: '../../admin/finance/queryByUserId.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    if (data.data == null) {
                        $('#bill-form')[0].reset();
                        $('#bill-send-form')[0].reset();
                        $('#bill-edit-form')[0].reset();
                        $('#postal-edit-form')[0].reset();
                    } else {
                        form.val('bill-form', data.data);
                        form.val('bill-send-form', data.data);
                        form.val('bill-edit-form', data.data);
                        form.val('postal-edit-form', data.data);
                    }
                }
            });
        },
        scBillInfo: function (formId, title) {
            admin.req({
                url: '../../admin/finance/queryByType.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    if (data.data == null) {
                        layer.msg("三川发票信息暂未填写!");
                        return;
                    }
                    form.val(formId, data.data);
                    fn.scBillInfoEdit(formId, title);
                }
            });
        },
        scBillInfoEdit: function (formId, title) {
            admin.popup({
                type: 1
                , title: title
                , area: '100'
                , content: $('#' + formId + '')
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
        }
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
            contact: $('#s_contact').val()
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
                , {field: 'bankNo', title: '银行账户'}
                , {field: 'bankName', title: '开户行'}
                , {field: 'contact', title: '联系人', width: 100}
                , {field: 'telephone', title: '联系电话', width: 120}
                , {title: '操作', align: 'center', toolbar: '#finance-tool', width: 150}
            ]
        ]
    });
    //加载初始数据
    fn.financeInfo();
    //发票信息
    $('#bnt-bill').on('click', function () {
        formDisableStatus(false);
        $('#bill-edit-form')[0].reset();
        fn.financeInfo();
        fn.edit('bill-edit-form', 'bill-edit-submit', '../../admin/finance/saveBill.json');
        return false;
    });
    //发票地址信息
    $('#bnt-bill-postal').on('click', function () {
        formDisableStatus(false);
        $('#postal-edit-form')[0].reset();//清空表单
        fn.financeInfo();
        fn.edit('postal-edit-form', 'postal-edit-submit', '../../admin/finance/savePostal.json');
        return false;
    });
    //查看三川发票信息
    $('#bnt-sc-bill').on('click', function () {
        $('#bill-edit-form')[0].reset();
        formDisableStatus(true);
        fn.scBillInfo('bill-edit-form', '三川发票信息');
        return false;
    });
    //查看三川发票邮寄地址
    $('#bnt-sc-postal').on('click', function () {
        $('#postal-edit-form')[0].reset();
        formDisableStatus(true);
        fn.scBillInfo('postal-edit-form', '三川发票邮寄地址');
        return false;
    });
    //删除信息
    $('#bnt-del-bill').on('click', function () {
        const id = $('#id').val();
        const billType=$('#billType').val();
        if (billType == null || billType == '') {
            layer.msg("没有可删除信息!");
            return false;
        }
        if (id == null || id == '') {
            layer.msg("没有可删除信息!");
            return false;
        }
        fn.del(id);
        return false;
    });
    //表单不可用
    function formDisableStatus(status) {
        //发票信息表单
        $('#billTypeId').attr("disabled", status);
        $('#billBankNoId').attr("disabled", status);
        $('#billBankNameId').attr("disabled", status);
        $('#billNoId').attr("disabled", status);
        $('#billRateId').attr("disabled", status);
        $('#companyId').attr("disabled", status);
        $('#companyAddrId').attr("disabled", status);
        $('#companyTelephoneId').attr("disabled", status);
        //邮寄信息
        $('#contactId').attr("disabled", status);
        $('#telephoneId').attr("disabled", status);
        $('#postalCodeId').attr("disabled", status);
        $('#postalAddrId').attr("disabled", status);
    }
});