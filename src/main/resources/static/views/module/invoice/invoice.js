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
        elem: '#s_create_time'
        , range: '~'
        , format: 'yyyy-MM-dd'
        , btns: ['confirm']
        , value: date.now('yyyy-MM-dd').date1 + ' ~ ' + date.now('yyyy-MM-dd').date2
    });
    const fn = {
        dump: function (item) {
            $('#id').val(0);
            if (item) {
                form.val('apply-form', item);//表单赋值
            } else {
                $('#apply-form')[0].reset();
            }
        },
        auditDump: function (item, formId, id) {
            if (item) {
                $('#' + id).val(item.id);
                form.val('' + formId + '-form', item);//表单赋值
            }
        },
        query: function () {
            tableRender.reload({
                where: {
                    startTime: date.range('#s_create_time').date1,
                    endTime: date.range('#s_create_time').date2,
                    applyUsername:$('#s_username').val(),
                    invoiceTitle:$('#s_invoice_title').val(),
                    taxNumber:$('#s_tax_number').val(),
                    auditStatus:$('#s_audit_status').val(),
                    invoicingStatus:$('#s_invocing_status').val()
                }
                , page: {
                    curr: 1
                }
            });
        },
        edit: function (item) {
            fn.dump(item);
            admin.popup({
                type: 1
                , title: (item) ? '开票编辑' : '开票申请'
                , area: '100'
                , content: $('#apply-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定编辑数据提交
                    form.on('submit(apply-submit)', function (data) {
                        fn.save(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#apply-submit').trigger('click');
                }
            });
        }
        //保存（POST：添加；PUT：修改）
        , save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../admin/invoice/' + ((data.id === '0') ? 'save.json' : 'edit.json')
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: (data.id === '0') ? 'post' : 'put'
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
        , audit: function (item, id, formId, url) {
            fn.auditDump(item, formId,id);
            admin.popup({
                type: 1
                , title: '审核'
                , area: '100'
                , content: $('#' + formId + '-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定编辑数据提交
                    form.on('submit(' + formId + '-submit)', function (data) {
                        fn.auditSave(data.field, url, function () {
                            layer.close(index);
                        });
                    });
                    $('#' + formId + '-submit').trigger('click');
                }
            });
        }
        , auditSave: function (data, url, fn) {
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
        del: function (item) {
            layer.confirm('是否删[' + item.invoiceTitle + ',发票金额:' + item.invoiceAmount + ']信息?', {
                title: '删除'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../admin/invoice/delete.json'
                    , dataType: 'json'
                    , type: 'delete'
                    , data: {id: item.id}
                    , success: function (data) {
                        layer.msg(data.message);
                        layer.close(load);
                        tableRender.reload();
                    }
                });
            });
        }
        , down: function () {
            const load = layer.load();
            admin.req({
                url: '../../admin/invoice/down.json'
                , type: 'post'
                , data: {
                    startTime: date.range('#s_create_time').date1,
                    endTime: date.range('#s_create_time').date2,
                    applyUsername: $('#s_username').val(),
                    invoiceTitle: $('#s_invoice_title').val(),
                    taxNumber: $('#s_tax_number').val(),
                    auditStatus: $('#s_audit_status').val(),
                    invoicingStatus: $('#s_invocing_status').val()
                }
                , success: function (data) {
                    if (data.success) {
                        window.location.href = encodeURI("../../report/download.json?fileName=" + data.message);
                    } else {
                        layer.msg(data.message);
                    }
                    layer.close(load);
                }
            });
        }
        , financeInfo: function () {
            admin.req({
                url: '../../admin/finance/queryByUserId.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    if (data.data == null) {
                        $('#audit-form')[0].reset();
                    } else {
                        form.val('apply-form', {
                            'invoiceType': data.data.billType,
                            'invoiceTitle': data.data.company,
                            'taxNumber': data.data.billNo,
                            'contactAddress': data.data.companyAddr,
                            'contactPhone': data.data.companyTelephone,
                            'bankName': data.data.billBankName,
                            'bankAccount': data.data.billBankNo,
                        });
                    }
                }
            });
        }
    };
    const tableRender = table.render({
        id: 'invoice-table'
        , elem: '#invoice-table'
        , toolbar: '#invoice-toolbar'
        , url: '../../admin/invoice/list.json'
        , page: true
        , where: {
            startTime: date.now('yyyy-MM-dd').date1
            , endTime: date.now('yyyy-MM-dd').date2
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
                , {field: 'businessNo', title: '业务编号',width:268,align:'left'}
                , {field: 'applyUsername', title: '用户名称',width:91}
                ,{field: 'userType',align:'left',title:'用户类型',width:96,templet: '#userType-tpl'}
                , {field: 'invoiceType', title: '发票类型',align:'center',width:90}
                , {field: 'invoiceTitle', title: '发票抬头',minWidth:90}
                , {field: 'taxNumber', title: '发票税号', width: 173}
                , {field: 'invoiceAmount', title: '开票金额',align: 'right', width:140}
                , {field: 'invoicedAmount', title: '已开金额', align: 'right', width: 140}
                , {field: 'invoiceNumber', title: '发票张数', align: 'right', width: 88}
                , {field: 'contactAddress', title: '联系地址', width: 130, hide: true}
                , {field: 'contactPhone', title: '联系电话', width: 130, hide: true}
                , {field: 'bankName', title: '开户银行', width: 120, hide: true}
                , {field: 'bankAccount', title: '银行账户', width: 120, hide: true}
                , {field: 'remarks', title: '备注信息',width:90,hide: true}
                , {filed: 'auditStatus', title: '审核状态', width: 87, align: 'center', templet: '#audit-status-tpl'}
                , {filed: 'invoicingStatus', title: '开票状态', width: 87, align: 'center', templet: '#invoicing-status-tpl'}
                , {field: 'createTime', title: '申请时间', align: 'center', width: 162}
                , {fixed: 'right',title: '操作', align: 'center', toolbar: '#invoice-tool', width: 200}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(invoice-table)', function (obj) {
        const items = table.checkStatus('invoice-table').data;
        if (obj.event === 'edit-toolbar' || obj.event === 'del-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
                return;
            }
            if (obj.event === 'edit-toolbar') {
                fn.edit(items[0])
            }
            if (obj.event === 'del-toolbar') {
                fn.del(items[0]);
            }
        } else if (obj.event === 'apply-toolbar') {
            fn.financeInfo();
            fn.edit();
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(invoice-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'audit-tool') {
            $('#audit-form')[0].reset();
            fn.audit(item, 'auditId', 'audit', '../../admin/invoice/auditSave.json');
        } else if (obj.event === 'invoicing-tool') {
            if(item.auditStatus=='1'){
                const url  = "../../views/invoice/invoice_record_upload.html?appId="+item.id;
                parent.layui.index.openTabsPage(url, "发票上传")
            }else{
                layer.msg('审核状态为通过才可进行开票');
            }
        }else if(obj.event==='invoicing-status-tool'){
            $('#invoicing-status-form')[0].reset();
            fn.audit(item, 'invoicingId', 'invoicing-status', '../../admin/invoice/invoiceStatusSave.json');
        }
    });
    $('#query-field').on('click', function () {
        fn.query();
    });
    $('#down-field').on('click',function(){
        fn.down();
    });
    if ($("div[name='fieldBoxQuery']").length > 0) {
        $('#fieldQuery').show(function () {
            $('#fieldQuery').on('click', function () {
                $("div[name='fieldBoxQuery']").toggle();
            });
        });
    }
});