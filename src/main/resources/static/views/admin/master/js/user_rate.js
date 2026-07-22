layui.config({
    base: '../../layui-admin/'
}).extend({
    index: 'lib/index'
}).use(['index', 'form', 'table'], function () {
    const $ = layui.$;
    const admin = layui.admin;
    const form = layui.form;
    const layer = layui.layer;
    const table = layui.table;

    form.on('select(type_filter)', function (data) {
        if (data.value != 7) {
            $('#attrId').val(2);
            layui.form.render("select");
        }
    });
    form.on('select(attrId_filter)', function (data) {
        if (data.value == 1) {
            $('#type').val(7);
            layui.form.render("select");
        }
    });
    const fn = {
        dump: function (item) {
            $('#id').val(0);
            if (item) {
                form.val('user-form', item);//表单赋值
            } else {
                $('#user-form')[0].reset();//清空表单
            }
            fn.group(item);
        }
        , query: function () {
            tableRender.reload({
                where: {
                    name: $('#s_name').val(),
                    username: $('#s_username').val(),
                    company: $('#s_company').val(),
                    createUser: $('#s_createUser').val(),
                    type: $('#s_type').val()
                }
                , page: {
                    curr: 1
                }
            });
        }
        //打开编辑窗口
        , edit: function (item) {
            fn.dump(item);
            admin.popup({
                type: 1
                , title: (item) ? '用户编辑' : '用户添加'
                , area: '100'
                , content: $('#user-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(user-submit)', function (data) {
                        fn.save(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#user-submit').trigger('click');
                }
            });
        }
        //保存（POST：添加；PUT：修改）
        , save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../admin/user/updateRate.json'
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
        , verifyData: function (item) {
            fn.dump(item);
            admin.popup({
                type: 1
                , title: '审核'
                , area: '100'
                , content: $('#user-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(user-submit)', function (data) {
                        fn.verifySave(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#user-submit').trigger('click');
                }
            });
        }
        //保存（POST：添加；PUT：修改）
        , verifySave: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../admin/user/verifyRate.json'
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
        //加载用户分组
        , group: function (item) {
            admin.req({
                url: '../../admin/group/list.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        userGroup.update({data: data.data});
                    }
                }
            });
        }
        //加载属性
        , attr: function () {
            admin.req({
                url: '../../admin/user/attr.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        layui.each(data.data, function (index, item) {
                            $('#attrId').append(fn.option(item.attrExplain, item.attrId));
                        });
                        form.render("select");
                    }
                }
            });
        }
        //加载状态
        , status: function () {
            admin.req({
                url: '../../admin/user/status.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        layui.each(data.data, function (index, item) {
                            $('#statusId').append(fn.option(item.statusExplain, item.statusId));
                        });
                        form.render("select");
                    }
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
        }, verify: function () {
            admin.req({
                url: '../../admin/user/verify.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        layui.each(data.data, function (index, item) {
                            $('#verifyId').append(fn.option(item.verifyExplain, item.verifyId));
                        });
                        form.render("select");
                    }
                }
            });
        }
        , option: function (text, value) {
            const option = new Option();
            option.text = text;
            option.value = value;
            option.disabled = value === 0;
            return option;
        }
        , load: function () {
            fn.verify();
        }
    };
    const userGroup = xmSelect.render({
        el: '#userGroup'
        , prop: {
            name: 'groupName',
            value: 'id',
        }
        , toolbar: {
            show: true,
        }
        , autoRow: true
        , direction: 'down'
    });
    const tableRender = table.render({
        id: 'user-table'
        , elem: '#user-table'
        , toolbar: '#user-toolbar'
        , url: '../../admin/user/rateList.json'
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
                , {field: 'name', title: '姓名', width: 120}
                , {field: 'username', title: '用户名称', width: 160}
                , {field: 'department', title: '部门', align: 'left', width: 99}
                , {field: 'mobile', title: '手机号码', width: 120, hide: true}
                , {field: 'email', title: '邮箱地址', hide: true}
                , {field: 'company', title: '公司名称'}
                , {field: 'commissionRate', title: '提成系数', align: 'right', width: 87}
                , {field: 'verifyId', title: '状态', align: 'center', width: 99, templet: '#verify-tpl'}
                , {field: 'createUser', title: '创建用户', width: 90}
                , {title: '操作', align: 'center', toolbar: '#user-tool', width: 180}
            ]
        ]
    });

    //绑定工具栏事件
    table.on('toolbar(user-table)', function (obj) {
        const items = table.checkStatus('user-table').data;
        if (obj.event === 'add-toolbar') {
            fn.edit();
        } else if (obj.event === 'edit-toolbar' || obj.event === 'verify-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                if (obj.event === 'edit-toolbar') {
                    $('#verifyDiv').hide();
                    formDisabledStatue(true, false);
                    fn.edit(items[0]);
                } else if (obj.event === 'verify-toolbar') {
                    $('#verifyDiv').show();
                    formDisabledStatue(true, true);
                    fn.verifyData(items[0]);
                }
            }
        } else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(user-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'edit-tool') {
            $('#verifyDiv').hide();
            formDisabledStatue(true, false);
            fn.edit(item);
        } else if (obj.event === 'verify-tool') {
            $('#verifyDiv').show();
            formDisabledStatue(true, true);
            fn.verifyData(item);
        }
    });
    if ($("div[name='fieldBoxQuery']").length > 0) {
        $('#fieldQuery').show(function () {
            $('#fieldQuery').on('click', function () {
                $("div[name='fieldBoxQuery']").toggle();
            });
        });
    }

    function formDisabledStatue(status, all) {
        $('#name').attr("disabled", status);
        $('#username').attr("disabled", status);
        if (all) {
            $('#commissionRate').attr("disabled", true);
        } else {
            $('#commissionRate').attr("disabled", false);
        }
    }
    $('#query-field').on('click', function () {
        fn.query();
    });
    fn.load();
});