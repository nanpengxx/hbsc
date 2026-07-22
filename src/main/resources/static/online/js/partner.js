layui.config({
    base: '../../layui-admin/'
}).extend({
    index: 'lib/index'
}).use(['index', 'table', 'laydate', 'upload'], function () {
    const $ = layui.$;
    const admin = layui.admin;
    const layer = layui.layer;
    const table = layui.table;
    const laydate = layui.laydate;
    const upload = layui.upload;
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
        elem: '#createTime'
        , range: '~'
        , format: 'yyyy-MM-dd'
        , btns: ['confirm']
        , value: date.now('yyyy-MM-dd').date1 + ' ~ ' + date.now('yyyy-MM-dd').date2
    });
    const fn = {
        status: function () {
            admin.req({
                url: '../../ad/qualification/status.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        layui.each(data.data, function (index, item) {
                            $('#status').append(fn.option(item.statusExplain, item.status));
                        });
                        form.render("select");
                    }
                }
            });
        },
        dump: function (item) {
            $('#id').val(0);
            if (item) {
                form.val('partner-form', item);//表单赋值
            } else {
                $('#partner-form')[0].reset();//清空表单
            }
        },
        //查询
        query: function () {
            tableRender.reload({
                where: {
                    startTime: date.range('#createTime').date1,
                    endTime: date.range('#createTime').date2,
                    name: $('#s_name').val(),
                    city: $('#s_city').val(),
                    status: $('#s_status').val()
                }
                , page: {
                    curr: 1
                }
            });
        }
        , edit: function (item) {
            fn.dump(item);
            admin.popup({
                type: 1
                , title: '编辑'
                , area: '500px'
                , content: $('#partner-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(partner-submit)', function (data) {
                        fn.save(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#partner-submit').trigger('click');
                }
            });
        }
        , save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '/online/partner/edit.json'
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
        , del: function (items) {
            layer.confirm('是否删除【' + items.name + '】文件？', {
                title: '删除'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../cms/banner/delete.json?id=' + items.id
                    , contentType: "application/json;charset=UTF-8"
                    , dataType: 'json'
                    , type: 'delete'
                    , success: function (data) {
                        layer.msg(data.message);
                        layer.close(load);
                        if (data.success) {
                            tableRender.reload();
                        }
                    }
                });
            });
        },
        option: function (text, value) {
            const option = new Option();
            option.text = text;
            option.value = value;
            option.disabled = value === 0;
            return option;
        },
        load: function () {
            fn.status();
        }
    };
    const tableRender = table.render({
        id: 'partner-table'
        , elem: '#partner-table'
        , toolbar: '#partner-toolbar'
        , url: '/online/partner/list.json'
        , page: true
        , where: {
            startTime: date.range('#createTime').date1,
            endTime: date.range('#createTime').date2,
            name: $('#s_name').val(),
            city: $('#s_city').val(),
            status: $('#s_status').val()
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
                {
                    type: 'radio'
                }
                , {field: 'name', width: 100, title: '姓名'}
                , {field: 'telephone', width: 120, title: '联系方式'}
                , {field: 'city', width: 120, title: '意向城市'}
                , {field: 'company', minWidth: 100, title: '企业名称',}
                , {field: 'detail', minWidth: 100, title: '企业详情'}
                , {field: 'remarks', minWidth: 100, title: '备注信息'}
                , {
                field: 'status', title: '状态', width: 85, align: 'center', templet: function (d) {
                    return d.status == 1 ? '已处理' : '未处理';
                }
            }
                , {field: 'createTime', width: 120, title: '创建时间'}
                , {field: 'updateTime', width: 120, title: '更新时间', hide: true}
                , {title: '操作', width: 80, align: 'center', toolbar: '#partner-tool'}
            ]
        ],
        done: function (res, curr, count) {
        }
    });
    //绑定工具栏事件
    table.on('toolbar(partner-table)', function (obj) {
        const items = table.checkStatus('partner-table').data;
        if (obj.event === 'add-toolbar') {
            fn.edit(null)
        }
        if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
        if (obj.event === 'edit-toolbar' || obj.event === 'del-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                if (obj.event === 'edit-toolbar') {
                    if (items[0].moduleType == 2) {
                        $('#iconUrlDiv').show();
                    } else {
                        $('#iconUrlDiv').hide();
                    }
                    fn.edit(items[0])
                }
                if (obj.event === 'del-toolbar') {
                    fn.del(items[0])
                }
            }
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(partner-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'edit-tool') {
            fn.edit(item)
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

});