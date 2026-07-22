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
    const fn = {
        //查询
        query: function () {
            tableRender.reload({
                where: {
                    startTime: date.range('#createTime').date1
                    , endTime: date.range('#createTime').date2
                    , userName: $('#s_username').val()
                }
                , page: {
                    curr: 1
                }
            });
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
        , detail: function (billId) {
            admin.popup({
                type: 2
                , anim: -1
                , id: 'agent-icon'
                , skin: 'layadmin-note layui-anim layui-anim-upbit'
                , title: '交易详情'
                , area: ['80%','60%']
                , content: '../../views/finance/recharge_detail_iframe.html?billId='+billId
            });
        }
        ,down:function(){
            const load = layer.load();
            admin.req({
                url: '../../admin/finance/apply/bill/down.json'
                , type: 'post'
                , data: { startTime: date.range('#createTime').date1
                    , endTime: date.range('#createTime').date2
                    , userName: $('#s_username').val()}
                , success: function (data) {
                    if (data.success){
                        window.location.href=encodeURI("../../report/download.json?fileName="+data.message);
                    }else{
                        layer.msg(data.message);
                    }
                    layer.close(load);
                }
            });
        }
    };
    const tableRender = table.render({
        id: 'bill-record-table'
        , elem: '#bill-record-table'
        , toolbar: '#bill-record-toolbar'
        , url: '../../admin/finance/apply/bill/list.json'
        , page: true
        , where: {
            startTime: date.now('yyyy-MM-dd').date1
            , endTime: date.now('yyyy-MM-dd').date2
            , userName: $('#s_username').val()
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
                ,{field: 'username', title: '用户名称',align: 'left',width:120}
                ,{field: 'billAmount', title: '开票金额',align: 'right',width:120}
                ,{field: 'company',align:'left',title:'名称'}
                ,{field: 'billNo',align:'left',title:'税号',width:188}
                ,{field: 'companyAddr',align:'left',title:'公司地址'}
                ,{field: 'createTime',align:'center',title:'创建时间',width:175}
                , {title: '交易详情', align: 'center', toolbar: '#bill-record-tool', width: 170}
            ]
        ]
    });

    //绑定工具栏事件
    table.on('toolbar(bill-record-table)', function (obj) {
        const items = table.checkStatus('bill-record-table').data;
        if (obj.event === 'query-toolbar') {
            fn.query();
        } else if (obj.event === 'reset-toolbar') {
            $('#s_username').val("");
            $('#s_type').val("");
            form.render("select");
            layer.msg("查询条件重置成功！");
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(bill-record-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'detail-tool') {
            fn.detail(item.id);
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
});