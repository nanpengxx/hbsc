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
        refundUrl:'../../admin/finance/recharge/refund.json',
        withdrawalUrl:'../../admin/finance/withdrawal/withdrawal.json',
        openPassword: function (item,url) {
            $('#password-form')[0].reset();//清空表单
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
                            fn.save(item,url, function () {
                                fn.balanceInfo();
                            });
                        });
                    });
                    $('#password-submit').trigger('click');
                }
            });
        }, openCanclePassword: function () {
            $('#password-form')[0].reset();//清空表单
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
                            fn.cancelJson(function () {
                                fn.balanceInfo();
                            });
                        });
                    });
                    $('#password-submit').trigger('click');
                }
            });
        }, passWordYZ: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../transaction/order/password.json'
                , dataType: 'json'
                , type: 'post'
                , data: {passWord: $('#passWord').val()}
                , success: function (data) {
                    layer.msg(data.message);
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
        edit: function (url) {
            $('#balance-supply-form')[0].reset();//清空表单
            admin.popup({
                type: 1
                , title: '申请退款'
                , area: '100'
                , id: 'refund_id'
                , content: $('#balance-supply-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    var item = {totalAmount: $('#s_totalAmount').val()};
                    if($('#s_totalAmount').val()<=0){
                        layer.msg("退款金额必须大于0");
                        return false;
                    }
                    form.on('submit(supply-submit)', function (data) {
                        layer.close(index);
                        fn.openPassword(item,url);
                    });
                    $('#supply-submit').trigger('click');
                }
            });
        },withdrawal: function (url,) {
            $('#balance-withdrawal-form')[0].reset();
            admin.popup({
                type: 1
                , title: '申请提现'
                , area: '100'
                , id: 'withdrawal_id'
                , content: $('#balance-withdrawal-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    var item = {totalAmount: $('#s_withdrawalAmount').val(),
                        bankNo:$('#bankNo').val(),
                        bankName:$('#bankName').val(),
                        financeCompany:$('#financeCompany').val()
                    };
                    if($('#bankName').val()==''){
                        layer.msg("请在账号信息功能完善信息!");
                        return ;
                    }
                    form.on('submit(withdrawal-submit)', function (data) {
                        layer.close(index);
                        fn.openPassword(item,url);
                    });
                    $('#withdrawal-submit').trigger('click');
                }
            });
        }, cancelJson: function (fn) {
            admin.req({
                url: '../../admin/finance/recharge/cancel.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'POST'
                , success: function (data) {
                    layer.msg(data.message);
                    if (data.success) {
                        typeof fn === 'function' && fn();
                    }
                }
            });
        },
        cancel: function () {
            layer.confirm('是否撤销退款申请？', {
                title: '撤销'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                fn.openCanclePassword();
            });
        },
        format: function (num) {
            if (num == null) {
                num = '';
            }
            return (num + '').replace(/(\d{1,3})(?=(\d{3})+(?:$|\.))/g, '$1,');
        },
        save: function (data,url, fn) {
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
        balanceInfo: function () {
            admin.req({
                url: '../../admin/finance/recharge/queryByUserId.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    if(data.data!=undefined){
                        form.val('finance-balance-form', {
                            "totalBalance": fn.format(data.data.totalBalance),
                            "creditAmount":fn.format(data.data.creditAmount),
                            "frozenAmount": fn.format(data.data.frozenAmount),
                            "lastTime": data.data.lastTime,
                            "rechargeNumbers": data.data.rechargeNumbers,
                            "consumeAmount": fn.format(data.data.consumeAmount),
                            "totalAmount": fn.format(data.data.totalAmount),
                            "bonusAmount":fn.format(data.data.bonusAmount)
                        });
                    }
                }
            });
        },
        accountFinanceInfo:function(){
            admin.req({
                url: '../../admin/finance/queryByUserId.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    if(data.data!=undefined){
                        form.val('balance-withdrawal-form', {
                            "bankNo": data.data.bankNo,
                            "bankName":data.data.bankName,
                            "financeCompany": data.data.financeCompany
                        });
                    }
                }
            });
        }
    };
    fn.balanceInfo();
    //申请退款
    $('#bnt-supply-refund').on('click', function () {
        if($('#totalBalance').val()<=0&&$('#creditAmount').val()<=0){
            layer.msg("账户余额不足，不可发起退款申请!");
            return ;
        }
        if($('#frozenAmount').val()>0){
            layer.msg("您有一笔申请退款待处理!");
            return ;
        }
        fn.edit(fn.refundUrl);
    });
    $('#bnt-refund').on('click', function () {
        if($('#frozenAmount').val()<=0){
            layer.msg("冻结金额为0,不可进行撤销");
            return ;
        }
        fn.cancel();
    });
    //申请提现
    $('#bnt-supply-withdrawal').on('click',function(){
        fn.accountFinanceInfo();
        fn.withdrawal(fn.withdrawalUrl);
    });
    $('#bnt-refresh').on('click',function () {
        fn.balanceInfo();
        layer.msg('刷新成功!');
    });
});