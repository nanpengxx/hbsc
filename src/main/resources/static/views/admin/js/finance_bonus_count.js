layui.config({
    base: '../../layui-admin/'
}).extend({
    index: 'lib/index'
}).use(['index', 'table','tableMerge','laydate'], function () {
    const $ = layui.$;
    const admin = layui.admin;
    const layer = layui.layer;
    const table = layui.table;
    const laydate = layui.laydate;
    const util = layui.util;
    const form = layui.form;
    const tableMerge = layui.tableMerge;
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
                    , userName: $('#s_name').val()
                }
            });
        }
        ,down:function(){
            const load = layer.load();
            admin.req({
                url: '../../admin/finance/bonus/count/down.json'
                , type: 'post'
                , data: { startTime: date.now('yyyy-MM-dd').date1
                    , endTime: date.now('yyyy-MM-dd').date2
                    , userName: $('#s_name').val()}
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
        id: 'bonus-count-table'
        , elem: '#bonus-count-table'
        , toolbar: '#bonus-count-toolbar'
        , url: '../../admin/finance/bonus/count/list.json'
        , page: true
        , where: {
            startTime: date.now('yyyy-MM-dd').date1
            , endTime:  date.now('yyyy-MM-dd').date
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
                {type: 'radio',merge: ['orderId'], title: ''}
                , {field: 'username',merge: ['orderId','username'], title: '用户名称', align: 'left',width:114}
                , {field: 'userType', merge: ['orderId','userType',],title: '用户类型', width: 90, templet: '#user-type-tpl'}
                , {field: 'rechargeAmount',merge: ['orderId','rechargeAmount'],  title: '消费金额(元)', align: 'right',width:120}
                , {field: 'orderId', merge:true,title: '订单编号',hide:true, align: 'left',width:210}
                , {field: 'orderName', merge: ['orderId','orderName'],title: '订单名称', align: 'left',width:100}
                , {field: 'createTime', merge: ['orderId','createTime'],title: '交易时间', align: 'center',width:163}
                , {field: 'bonus', title: '佣金分配', align: 'right',width:120}
                , {field: 'commissionRate', title: '分配系数', align: 'right',width:90}
                , {field: 'bonusStatus', title: '分配状态', align: 'center',width:120,templet: '#bonus-status-tpl'}
                , {field: 'channelAgentUser', title: '分配用户', align: 'left',width:120}
                , {field: 'bonusTime', title: '分配时间', align: 'center',width:163}
                , {field: 'bankName', title: '开户行', align: 'left',width:163}
                , {field: 'bankNo', title: '银行账户', align: 'left',width:163}
            ]
        ]
        ,done:function (){
            tableMerge.render(this);
        }
    });

    //绑定工具栏事件
    table.on('toolbar(bonus-count-table)', function (obj) {
        const items = table.checkStatus('bonus-count-table').data;
       if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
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