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
        saveSellUrl:'../../admin/finance/withdrawal/saveSellVerify.json',
        savePayUrl:'../../admin/finance/withdrawal/savePayVerify.json',
        dump: function (item,formId) {
            $('#'+formId)[0].reset();
            if (item) {
                form.val(''+formId, item);
            } else {
                $('#'+formId)[0].reset();//清空表单
            }
            $('#username').val(item.username);
            $('#pay_username').val(item.username);
            $("input[name='id']").val(item.id);
            $("input[name='bonusAmount']").val(item.bonusAmount);
        },
        query: function () {
            tableRender.reload({
                where: {
                    username:$('#s_name').val(),
                    payStatus:$('#s_payStatus').val(),
                    sellStatus:$('#s_sellStatus').val()
                }
                , page: {
                    curr: 1
                }
            });
        },

        edit: function (item,formId, submitId, url) {
            fn.dump(item,formId);
            admin.popup({
                type: 1
                , title: '审核'
                , area: '100'
                , content: $('#' + formId + '')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    form.on('submit(' + submitId + ')', function (data) {
                        fn.save(data.field, url, function () {
                            layer.close(index);
                        });
                    });
                    $('#' + submitId + '').trigger('click');
                }
            });
        }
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
    };
    const tableRender = table.render({
        id: 'finance-withdrawal-table'
        , elem: '#finance-withdrawal-table'
        , toolbar: '#finance-withdrawal-toolbar'
        , url: '../../admin/finance/withdrawal/list.json'
        , page: true
        , where: {
            status:"1"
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
                , {field: 'username', title: '用户名称',minWidth:110}
                ,{field:'bonusAmount',title:'提现金额(元)',align:'right',minWidth:130}
                , {field: 'bankNo', title: '银行账户',minWidth:110}
                , {field: 'bankName', title: '开户行',minWidth:95}
                , {field: 'financeCompany', title: '公司名称',minWidth:110}
                , {field: 'billStatus', title: '发票状态', align: 'center', width: 90, templet: '#bill-status-tpl'}
                , {field: 'sellStatus', title: '审核状态', align: 'center', width: 114, templet: '#sell-status-tpl'}
                ,{field: 'sellRemarks', title: '销售审核意',minWidth:110,hide:true}
                , {field: 'sellUsername', title: '审核账户',minWidth:110}
                , {field: 'payStatus', title: '支付状态', align: 'center', width: 90, templet: '#pay-status-tpl'}
                ,{field: 'payRemarks', title: '财务审核意',minWidth:110,hide:true}
                , {fixed: 'right', title: '操作', align: 'center', toolbar: '#finance-withdrawal-tool', width: 196}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(finance-withdrawal-table)', function (obj) {
        const items = table.checkStatus('finance-withdrawal-table').data;
        if (obj.event === 'query-toolbar') {
            fn.query();
        } else if (obj.event === 'sell-verify-toolbar'||obj.event==='pay-verify-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                if(obj.event==='sell-verify-toolbar'){
                    if(items[0].payStatus!=0){
                        layer.msg("财务已进行审核，不可再进行审核！");
                        return false;
                    }
                    fn.edit(items[0],'finance-withdrawal-verify-form','sell-verify-submit',fn.saveSellUrl);
                }else if(obj.event==='pay-verify-toolbar'){
                    alert(items[0].sellStatus);
                    if(items[0].sellStatus!=1){
                        layer.msg("销售还未进行审核或已拒绝！");
                        return false;
                    }
                    fn.edit(items[0],'pay-verify-form','pay-verify-submit',fn.savePayUrl);
                }
            }
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(finance-withdrawal-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'pay-verify-tool') {
            if(item.sellStatus!=1){
                layer.msg("销售还未进行审核或已拒绝！");
                return false;
            }
            fn.edit(item,'pay-verify-form','pay-verify-submit',fn.savePayUrl);
        } else if(obj.event === 'sell-verify-tool'){
            if(item.payStatus!=0){
                layer.msg("财务已进行审核，不可再进行审核！");
                return false;
            }
            fn.edit(item,'finance-withdrawal-verify-form','sell-verify-submit',fn.saveSellUrl);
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