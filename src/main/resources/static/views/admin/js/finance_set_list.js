layui.config({
    base: '../../layui-admin/'
}).extend({
    index: 'lib/index',
    tableMerge: 'tableMerge'
}).use(['index', 'table', 'laydate','tableMerge'], function () {
    const $ = layui.$;
    const admin = layui.admin;
    const layer = layui.layer;
    const table = layui.table;
    const laydate = layui.laydate;
    const tableMerge = layui.tableMerge;
    const util = layui.util;
    const form=layui.form;
    const date = {
        //获取当前时间段
        now: function (fmt) {
            const now = new Date();
            const now1 = new Date();
            now1.setDate(now.getDate() - 30);
            const date1 = util.toDateString(now1, fmt);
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
    laydate.render({
        elem: '#createTime'
        , range: '~'
        , format: 'yyyy-MM-dd'
        , btns: ['confirm']
        , value: date.now('yyyy-MM-dd').date1 + ' ~ ' + date.now('yyyy-MM-dd').date2
    });
    laydate.render({
        elem: '#setCreateTime',
        type: 'datetime',
    });
    const fn = {
        dump: function (item,number) {
            $('#setCreateTime').val('');
            if (item) {
                form.val('finance-set-form', {
                    'id': item.id,
                    "recordNumber":number,
                    'userName': item.userName,
                    'rechargeAmount': item.rechargeAmount,
                    'content':item.content,
                    'oldCreateTime':item.createTime
                });
            }
        },
        //查询
        query: function () {
            tableRender.reload({
                where: {
                    startTime: date.range('#createTime').date1
                    , endTime: date.range('#createTime').date2
                    , userName: $('#s_username').val()
                    , type: $('#s_type').val()
                }
                , page: {
                    curr: 1
                }
            });
        },
        orderQuery: function () {
            orderTableRender.reload({
                where: {
                    orderStatus:$('#s_order_status').val(),
                    orderName:$('#orderName_query').val(),
                    createUser:$('#createUser_query').val()
                }
                , page: {
                    curr: 1
                }
            });
        },
        getLaunchDate:function (item){
            return item.startTime +' ~ '+item.endTime;
        },
        format: function (num) {
            return (num+ '').replace(/(\d{1,3})(?=(\d{3})+(?:$|\.))/g,'$1,');
        },
        payMoney:function (item){
            //如果折扣未审核，支付金额为，订单金额
            if (item.discountStatus!==1){
                return this.format(item.theoryMoney);
            }else{
                return this.format(item.payMoney);
            }
        }
        , type: function () {
            admin.req({
                url: '../../admin/user/type.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        layui.each(data.data, function (index, item) {
                            $('#type').append(fn.option(item.typeExplain, item.type));
                        });
                        form.render("select");
                    }
                }
            });
        }
        , detail: function (items) {
            fn.detailInfo(items.orderId);
            admin.popup({
                type: 1
                , title: '交易详情'
                ,area: '600px'
                , content: $('#order-info-form')
                , yes: function (index) {
                    layer.closeAll();
                }
            });
        },
        detailInfo: function (orderId) {
            admin.req({
                url: '../../transaction/order/or/push/query.json?orderId=' + orderId
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    form.val('order-info-form', data.data);
                    $("#orderId").attr("disabled", true).addClass('layui-disabled');
                    $('#orderName').attr("disabled", true).addClass('layui-disabled');
                    $('#payMoney').attr("disabled", true).addClass('layui-disabled');
                }
            });
        }
        ,down:function(){
            const load = layer.load();
            admin.req({
                url: '../../admin/finance/recharge/detail/down.json'
                , type: 'post'
                , data: { startTime: date.range('#createTime').date1
                    , endTime: date.range('#createTime').date2
                    , userName: $('#s_username').val()
                    , type: $('#s_type').val()}
                , success: function (data) {
                    if (data.success){
                        window.location.href=encodeURI("../../report/download.json?fileName="+data.message);
                    }else{
                        layer.msg(data.message);
                    }
                    layer.close(load);
                }
            });
        },
        edit: function (item,number) {
            fn.dump(item,number);
            admin.popup({
                type: 1
                , title: '设置时间'
                , area: '100'
                , content: $('#finance-set-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定编辑数据提交
                    form.on('submit(finance-set-submit)', function (data) {
                        fn.save(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#finance-set-submit').trigger('click');
                }
            });
        },
        save: function (data, fn) {
            layer.confirm('是否设置时间【' + data.createTime + '】?', {
                title: '确认'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../admin/finance/setTime.json'
                    , contentType: "application/json;charset=UTF-8"
                    , dataType: 'json'
                    , type: 'put'
                    , data: JSON.stringify(data)
                    , success: function (data) {
                        layer.msg(data.message);
                        layer.close(load);
                        tableRender.reload();
                        orderTableRender.reload();
                        if (data.success) {
                            typeof fn === 'function' && fn();
                        }
                    }
                    , error: function () {
                        layer.msg('请求异常，请重试！');
                        layer.close(load);
                    }
                })
            });
        }
    };
    const tableRender = table.render({
        id: 'recharge-detail-table'
        , elem: '#recharge-detail-table'
        , toolbar: '#recharge-detail-toolbar'
        , url: '../../admin/finance/recharge/detail/list.json'
        , page: true
        , where: {
            startTime: date.now('yyyy-MM-dd').date1
            , endTime: date.now('yyyy-MM-dd').date2
            , userName: $('#s_username').val()
            , type: $('#s_type').val()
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
                {type: 'checkbox', title: ''}
                , {field: 'userName', title: '用户名称',align: 'left',width:120}
                ,{field: 'company',align:'left',title:'公司名称',width:150,hide:true}
                ,{field: 'userType',align:'left',title:'用户类型',width:96,templet: '#userType-tpl'}
                , {field: 'rechargeAmount', align: 'right', title: '交易金额(元)',width:120}
                , {
                field: 'type', title: '交易类型', width: 100, align: 'center', templet: function (d) {
                    if(d.type=='1'){
                        return '充值';
                    }
                    if(d.type=='2'){
                        return '退款';
                    }
                    return '消费';
                }
            },{
                field: 'payType', title: '支付类型', width: 100, align: 'center', templet: function (d) {
                    if(d.payType=='1'){
                        return '账户余额';
                    }
                    if(d.payType=='2'){
                        return '授信额度';
                    }
                    return '';
                }
            } ,{field: 'content',align:'left',title:'交易内容'}
                ,{field: 'rechargeUser',align:'left',title:'操作用户',hide:true,width:150}
                , {field: 'createTime', align: 'center', title: '交易时间',width:167}
                , {title: '操作', align: 'left', toolbar: '#recharge-detail-tool', width: 160}
            ]
        ]
    });
    const orderTableRender = table.render({
        id: 'order-table'
        , elem: '#order-table'
        , toolbar: '#order-setting-toolbar'
        , url: '../../admin/finance/settingTimeOrderInfo.json'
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
                {type: 'checkbox', title: ''}
                , {field: 'orderId', merge: true,title: '订单号', width: 120,hide: true}
                , {field: 'orderName',  merge: ['orderId', 'orderName'],title: '订单名称', minWidth: 100}
                , {field: 'createUser', merge: ['orderId', 'createUser'],title: '投放用户', width: 100}
                , {field: 'materialUrl',merge: ['orderId', 'materialUrl'], title: '物料内容',align: 'center',width: 200,templet:function (d) {
                    return rowShow(d);
                }}
                , {field: 'startTime',merge: ['orderId', 'startTime'],  title: '投放时间', width: 188, align: 'center',templet:function (d) {return fn.getLaunchDate(d)}}
                , {field: 'payMoney', title: '支付金额(元)',align:'right', width: 110}
                , {field: 'payStatus', merge: ['orderId', 'payStatus'],  align: 'center', title: '支付状态', width: 90,templet:'#pay-status-tpl',hide:true}
                , {field: 'orderStatus',merge: ['orderId', 'orderStatus'],  align: 'center', title: '订单状态', width: 86, templet: '#order-status-tpl'}
                , {field: 'username', title: '交易用户',align:'left',width:100}
                , {field: 'userType', title: '用户类型',width:100,templet:'#order-user-type-tpl'}
                , {field: 'rechargeAmount', title: '交易金额',align:'right',width:110}
                ,{
                    field: 'payType', title: '支付类型', width: 100, align: 'center', templet: function (d) {
                        if(d.payType=='1'){
                            return '账户余额';
                        }
                        if(d.payType=='2'){
                            return '授信额度';
                        }
                        return '';
                    }
                }
                , {field: 'content', title: '交易内容',width:577}
                , {fixed: 'right',field: 'createTime', title: '交易时间',width:164}
            ]
        ],
        done: function (res, curr, count) {
            tableMerge.render(this);
        },
    });

    //绑定工具栏事件
    table.on('toolbar(order-table)', function (obj) {
        const items = table.checkStatus('order-table').data;
        if (obj.event === 'query-toolbar') {
            fn.query();
        } else if (obj.event === 'order-reset-toolbar') {
            $('#orderName_query').val('');
            $('#s_order_status').val('');
            $('#createUser_query').val('');
            form.render("select");
            layer.msg("查询条件重置成功！");
        } else if (obj.event === 'order-refresh-toolbar') {
            orderTableRender.reload();
        } else if (obj.event==='order-set-toolbar'){
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
                return;
            }
            if(items.length==1){
                items[0].userName=items[0].username;
                fn.edit(items[0],items.length);
            }
            if(items.length>1){
                var ids = items.map(function(item){
                    return item.id; // 获取每个选中行的 ID
                });
                items.id=ids;
                fn.edit(items,items.length);
            }
        }
    });
    table.on('toolbar(recharge-detail-table)', function (obj) {
        const items = table.checkStatus('recharge-detail-table').data;
        if (obj.event === 'query-toolbar') {
            fn.query();
        } else if (obj.event === 'reset-toolbar') {
            $('#s_username').val("");
            $('#s_type').val("");
            laydate.render({
                elem: '#createTime'
                , range: '~'
                , format: 'yyyy-MM-dd'
                , btns: ['confirm']
                , value: date.now('yyyy-MM-dd').date1 + ' ~ ' + date.now('yyyy-MM-dd').date2
            });
            form.render("select");
            layer.msg("查询条件重置成功！");
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        } else if (obj.event==='time-set-toolbar'){
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
                return;
            }
            if(items.length==1){
                fn.edit(items[0],items.length);
            }
            if(items.length>1){
                var ids = items.map(function(item){
                    return item.id; // 获取每个选中行的 ID
                });
                items.id=ids;
                fn.edit(items,items.length);
            }

        }
    });
    //绑定表格数据行操作事件
    table.on('tool(recharge-detail-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'detail-tool') {
            fn.detail(item);
        }else if(obj.event === 'exchange-tool'){
            $('#s_username').val(item.userName);
            fn.query();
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
    $('#down-field').on('click',function(){
        fn.down();
    });
    $('#order-query-field').on('click', function () {
        fn.orderQuery();
    });
});