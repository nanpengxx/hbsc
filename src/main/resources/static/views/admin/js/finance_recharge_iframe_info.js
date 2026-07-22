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

    const tableRender = table.render({
        id: 'recharge-detail-table'
        , elem: '#recharge-detail-table'
        , toolbar: '#recharge-detail-toolbar'
        , url: '../../admin/finance/apply/bill/detail_list.json'
        , page: true
        , where: {
            billId:$('#billId').val()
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
            ]
        ]
    });



});