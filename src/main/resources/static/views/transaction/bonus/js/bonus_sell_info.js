layui.config({
    base: '../../../../layui-admin/'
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
            $('#id').val(0);
            if (item) {
                form.val('bonus-form', item);//表单赋值
            } else {
                $('#bonus')[0].reset();//清空表单
            }
        },
        openPassword: function (item) {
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
                            fn.save(item,function(){
                                tableRender.reload();
                            });
                        });
                    });
                    $('#password-submit').trigger('click');
                }
            });
        },
        passWordYZ: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../../transaction/order/password.json'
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
        //打开编辑窗口
        edit: function (item) {
            fn.dump(item);
            fn.commissionRate(item.nextUser, status);
            admin.popup({
                type: 1
                , title: '分配'
                , area: '100'
                , id: 'bonus_sell_id'
                , content: $('#bonus-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    item.distributeBonus=$('#distributeBonus').val();
                    form.on('submit(bonus-submit)', function (data) {
                        layer.close(index);
                        fn.openPassword(item);
                    });
                     $('#bonus-submit').trigger('click');
                }
            });
        },
        format: function (num) {
            return (num + '').replace(/(\d{1,3})(?=(\d{3})+(?:$|\.))/g, '$1,');
        },
        save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../../transaction/bonus/sellSave.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'POST'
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
        //查询
        query: function () {
            tableRender.reload({
                where: {
                    orderId: $('#s_orderId').val(),
                    orderName: $('#s_orderName').val(),
                    rootUser: $('#s_rootUser').val()
                }
                , page: {
                    curr: 1
                }
            });
        },
        commissionRate: function (userName, status) {
            admin.req({
                url: '../../../../admin/user/queryByUserName.json?username=' + userName
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    if(data.data.commissionRate!=null){
                        form.val('bonus-form', {
                            'commissionRate': data.data.commissionRate
                        });
                    }
                    if ($('#distributeBonus').val() <= 0) {
                        var distributeBonus = $('#bonus').val() * $('#commissionRate').val();
                        $('#distributeBonus').val(distributeBonus);
                    }
                    $("#orderId").attr("disabled", true).addClass('layui-disabled');
                    $('#bonus').attr("disabled", true).addClass('layui-disabled');
                    $('#orderName').attr("disabled", true).addClass('layui-disabled');
                    $('#payMoney').attr("disabled", true).addClass('layui-disabled');
                    $('#commissionRate').attr("disabled", true).addClass('layui-disabled');
                    $('#nextUser').attr("disabled", true).addClass('layui-disabled');
                }
            });
        }
    };
    const tableRender = table.render({
        id: 'bonus-table'
        , elem: '#bonus-table'
        , toolbar: '#bonus-toolbar'
        , url: '../../../../transaction/bonus/sellList.json'
        , page: true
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
                , {field: 'orderName', title: '订单名称', minWidth:105,align: 'left'}
                , {field: 'orderId', title: '订单编号', align: 'center', width: 280, hide: true}
                , {
                field: 'payMoney', title: '订单金额', align: 'right', width: 120, templet: function (d) {
                    return fn.format(d.payMoney)
                }
            }
                , {
                field: 'bonus', title: '分利金额(元)', align: 'right', width: 120, templet: function (d) {
                    return fn.format(d.bonus)
                }
            }
                , {field: 'createUser', title: '投放用户', minWidth:105,align: 'left', hide: true}
                , {field: 'channelAgentUser', title: '渠道代理', minWidth:105,align: 'left'}
                , {
                field: 'status', title: '分配状态', align: 'center', width: 90, templet: function (d) {
                    return d.status == 1 ? '已分配' : '未分配';
                }
            }
                , {field: 'bonusTime', title: '分利时间', width: 120}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(bonus-table)', function (obj) {
        const items = table.checkStatus('bonus-table').data;
        if (obj.event === 'query-toolbar') {
            fn.query();
        } else if (obj.event === 'edit-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                if (obj.event === 'edit-toolbar') {
                    if (item[0].status == 1) {
                        layer.msg("该订单已经分配提成!", {time: 30000});
                        return false;
                    }
                    fn.edit(items[0]);
                }
            }
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(bonus-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'edit-tool') {
            if (item.status == 1) {
                layer.msg("该订单已经分配提成!", {time: 30000});
                return false;
            }
            fn.edit(item);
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