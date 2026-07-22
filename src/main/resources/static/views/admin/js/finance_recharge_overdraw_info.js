layui.config({
    base: '../../layui-admin/'
}).extend({
    index: 'lib/index'
}).use(['index','element','table', 'laydate'], function () {
    const $ = layui.$;
    const form = layui.form;
    const admin = layui.admin;
    const element = layui.element;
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
        openPassword: function (item,type) {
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
                            if(type=='recharge'){
                                fn.save(item,'','../../admin/finance/recharge/save.json');
                            }
                            if(type=='draft'){
                                fn.save(item,'','../../admin/finance/recharge/overdraft.json');
                            }
                        });
                    });
                    $('#password-submit').trigger('click');
                }
            });
        },
        type: function () {
            admin.req({
                url: '../../admin/user/type.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        layui.each(data.data, function (index, item) {
                            $('#s_user_type').append(fn.option(item.typeExplain, item.type));
                        });
                        form.render("select");
                    }
                }
            });
        },
        openPassword1: function (item) {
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
                            fn.refundMoney(item);
                        });
                    });
                    $('#password-submit').trigger('click');
                }
            });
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
                    } else {
                        layer.msg(data.message);
                    }
                }
                , error: function () {
                    layer.msg('请求异常，请重试！');
                    layer.close(load);
                }
            });
        },
        dump: function (item) {
            if (item) {
                form.val('recharge-form', {
                    'userName': item.userName,
                    'userId': item.userId
                });
            } else {
                $('#recharge-form')[0].reset();//清空表单
            }
        }
        ,overdraftDump: function (item) {
            if (item) {
                form.val('overdraft-form', {
                    'id': item.id,
                    'overdraftStatus':item.overdraftStatus,
                    'overdraftAmount':item.overdraftAmount,
                    'overdraftVerifyStatus':item.overdraftVerifyStatus,
                    'overdraftType':item.overdraftType
                });
            }
        }
        , format: function (num) {
            if (num == null) {
                num = '';
            }
            return (num + '').replace(/(\d{1,3})(?=(\d{3})+(?:$|\.))/g, '$1,');
        },
        edit: function (item) {
            fn.dump(item);
            admin.popup({
                type: 1
                , title: item.type == 1 ? '退款' : '充值'
                , area: '100'
                , id: 'LAY_EDIT'
                , content: $('#recharge-form')
                , btn: ['确定', '取消']
                , yes: function (index, layero) {
                    //绑定用户编辑数据提交
                    $('#type').val(item.type);
                    item.totalAmount = $('#totalAmount').val();
                    form.on('submit(recharge-submit)', function (data) {
                        layer.close(index);
                        fn.openPassword(item,'recharge');
                    });

                    $('#recharge-submit').trigger('click');
                }
            });
        },
        overdraft: function (item) {
            fn.overdraftDump(item);
            admin.popup({
                type: 1
                , title: "设置"
                , area: '100'
                , id: 'LAY_EDIT_OVERDRAFT'
                , content: $('#overdraft-form')
                , btn: ['确定', '取消']
                , yes: function (index, layero) {
                    item.overdraftStatus = $('#overdraftStatus').val();
                    item.overdraftAmount = $('#overdraftAmount').val();
                    item.overdraftVerifyStatus=$('#overdraftVerifyStatus').val();
                    form.on('submit(overdraft-submit)', function (data) {
                        layer.close(index);
                        fn.openPassword(item, 'draft');
                    });
                    $('#overdraft-submit').trigger('click');
                }
            });
        },
        //查询
        query: function () {
            tableRender.reload({
                where: {
                    userName: $('#s_username').val(),
                    userType: $('#s_user_type').val(),
                    overdraftStatus:$('#s_overdraft_status').val(),
                    overdraftVerifyStatus:$('#s_overdraft_verify_status').val()
                }
                , page: {
                    curr: 1
                }
            });
        },
        save: function (data, fn,url) {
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
        option: function (text, value) {
            const option = new Option();
            option.text = text;
            option.value = value;
            option.disabled = value === 0;
            return option;
        },
        queryInfo: function (item) {
            admin.req({
                url: '../../admin/finance/queryInfoByUserId.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , data: {userId: item.userId}
                , success: function (data) {
                    $('#finance-count-form')[0].reset();
                    if(data.data==null){

                    }
                    form.val('finance-count-form', data.data);
                }
            });
        },
        load: function () {
            fn.type();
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
                , {field: 'userName', title: '用户名称', width: 92}
                , {field: 'company', title: '公司名称', minWidth: 120}
                , {field: 'userType', title: '用户类型', width: 120, templet: '#userType-tpl'}
                , {
                field: 'totalBalance', align: 'right', width: 140, title: '账户余额(元)', templet: function (d) {
                    return fn.format(d.totalBalance)
                }
            }, {field: 'creditAmount', align: 'right', title: '授信额度', align: 'right', width: 114}
                , {field: 'usedCreditAmount', align: 'right', title: '已用授信额度', align: 'right', width: 114, hide: true}
                , {
                field: 'overdraftStatus',
                title: '透支状态',
                align: 'center',
                width: 90,
                templet: '#overdraft-status-tpl'
            }
                , {field: 'overdraftAmount', align: 'right', title: '透支额度', align: 'right', width: 114}
                , {field: 'usedCreditAmount', align: 'right', title: '已用授信额度', align: 'right', width: 114, hide: true}
                , {
                field: 'overdraftVerifyStatus',
                title: '审核状态',
                align: 'center',
                width: 90,
                templet: '#verify-status-tpl'
            }
                , {fixed: 'right', title: '操作', align: 'center', toolbar: '#logger-tool', width: 163}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(logger-table)', function (obj) {
        const items = table.checkStatus('logger-table').data;
        if (obj.event === 'query-toolbar') {
            fn.query();
        } else if (obj.event==='set-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                if(obj.event==='set-toolbar'){
                    $('#verifyStatusDiv').hide();
                    $('#overdraftAmount').attr('disabled',false);
                    $('#overdraftStatus').attr('disabled',false);
                    $('#overdraftVerifyStatus').attr('disabled',true);
                    items[0].overdraftType = 1;
                    fn.overdraft(items[0])
                }
            }
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(logger-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'verify-tool') {
            $('#verifyStatusDiv').show();
            $('#overdraftAmount').attr('disabled',true);
            $('#overdraftStatus').attr('disabled',true);
            $('#overdraftVerifyStatus').attr('disabled',false);
            item.overdraftType = 2;
            if(item.overdraftStatus==''||item.overdraftStatus==undefined){
                layer.msg("还未提交申请，不可进行审核！");
                return;
            }
            fn.overdraft(item)
        } else if (obj.event === 'info-tool') {
            admin.popup({
                type: 1,
                title: '账户信息',
                area: '500px',
                content: $('#finance-count-form'),
                fixed: false,
                btn: ['关闭'],
                btnAlign: 'rb',
                success: function (layero, index, that) {
                    fn.queryInfo(item);
                },
                btn1: function (index, layero, that) {
                    layer.closeAll();
                }
            });
        }
    });
    laydate.render({
        elem: '#createTime'
        , range: '~'
        , format: 'yyyy-MM-dd'
        , btns: ['confirm']
        , value: date.now('yyyy-MM-dd').date1 + ' ~ ' + date.now('yyyy-MM-dd').date2
    });
    fn.load();

    function formDisableStatus(status) {
        $('#userName').attr("disabled", status);
    }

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