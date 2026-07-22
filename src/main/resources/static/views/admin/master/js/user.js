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
        if(data.value!=7){
            $('#attrId').val(2);
            layui.form.render("select");
        }
    });
    form.on('select(attrId_filter)', function (data) {
        if(data.value==1){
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
        },//department不显示
        departmentShow:function () {
            let userType=$('#s_user_type').val();
            if(userType==1||userType==2||userType==3){
                $('#div_department').hide();
            }else{
                $('#div_department').show();
            }
        }
        ,query: function () {
            tableRender.reload({
                where: {
                    name:$('#s_name').val(),
                    username:$('#s_username').val(),
                    company:$('#s_company').val(),
                    createUser:$('#s_createUser').val(),
                    type:$('#s_type').val(),
                    departmentId:$('#s_department').val()
                }
                , page: {
                    curr: 1
                }
            });
        }
        //打开编辑窗口
        , edit: function (item) {
            fn.departmentShow();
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
        //删除
        , del: function (item) {
            layer.confirm('是否删除【' + item.username +'】用户？', {
                title: '删除'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../admin/user/delete.json'
                    , dataType: 'json'
                    , type: 'delete'
                    , data: {id: item.id}
                    , success: function (data) {
                        layer.msg(data.message);
                        layer.close(load);
                        tableRender.reload();
                    }
                    , error: function () {
                        layer.msg('请求异常，请重试！');
                        layer.close(load);
                    }
                });
            });
        }
        //保存（POST：添加；PUT：修改）
        , save: function (data, fn) {
            data.groupId = userGroup.getValue('value');
            const load = layer.load();
            admin.req({
                url: '../../admin/user/' + ((data.id === '0') ? 'save.json' : 'edit.json')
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
        //重置用户密码
        , reset: function (item) {
            layer.confirm('是否重置【' + item.username + '（' + item.name + '）】用户密码？', {
                title: '重置密码'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../admin/user/reset.json'
                    , dataType: 'json'
                    , type: 'get'
                    , data: {id: item.id}
                    , success: function (data) {
                        layer.msg(data.message);
                        layer.close(load);
                        tableRender.reload();
                    }
                    , error: function () {
                        layer.msg('请求异常，请重试！');
                        layer.close(load);
                    }
                });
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
                        if (item) {
                            userGroup.setValue(item.groupId);
                        }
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
        },
        userType: function () {
            admin.req({
                url: '../../admin/user/type.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        layui.each(data.data, function (index, item) {
                            $('#s_type').append(fn.option(item.typeExplain, item.type));
                        });
                        form.render("select");
                    }
                }
            });
        },
        department: function () {
            admin.req({
                url: '../../admin/user/department/department.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        layui.each(data.data, function (index, item) {
                            $('#departmentId').append(fn.option(item.department,item.id));
                            $('#s_department').append(fn.option(item.department,item.id));
                        });
                        form.render("select");
                    }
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
                            $('#type').append(fn.option(item.typeExplain, item.type));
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
            fn.attr();
            fn.status();
            fn.type();
            fn.userType();
            fn.department();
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
        , url: '../../admin/user/list.json'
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
                , {field: 'username', title: '用户名称', width: 120}
                , {field: 'mobile', title: '手机号码', width: 120}
                , {field: 'email', title: '邮箱地址',hide:true}
                , {field: 'company', title: '公司名称'}
                , {field: 'createUser', title: '创建用户', width: 90}
                , {field: 'attrId', title: '属性', width: 80, templet: '#attr-tpl'}
                , {field: 'type', title: '用户类型', width: 90, templet: '#type-tpl'}
                , {field: 'statusId', title: '状态', align: 'center', width: 80, templet: '#status-tpl'}
                , {field: 'department', title: '部门', width: 90, align: 'left',hide:true}
                , {field: 'loginIp', title: '登陆IP', width: 120, hide: true}
                , {field: 'loginTime', title: '登陆时间', width: 120, hide: true}
                , {field: 'updateUser', title: '修改用户', width: 100, hide: true}
                , {field: 'createTime', title: '创建时间', width: 120, hide: true}
                , {field: 'updateTime', title: '修改时间', width: 120, hide: true}
                , {title: '操作', align: 'center', toolbar: '#user-tool', width: 135}
            ]
        ]
    });

    //绑定工具栏事件
    table.on('toolbar(user-table)', function (obj) {
        const items = table.checkStatus('user-table').data;
        if (obj.event === 'add-toolbar') {
            $("#name").attr("readOnly",false);
            $("#username").attr("readOnly",false);
            $("#mobile").attr("readOnly",false);
            $("#email").attr("readOnly",false);
            fn.edit();
        } else if (obj.event === 'edit-toolbar' || obj.event === 'del-toolbar' || obj.event === 'reset-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                if (obj.event === 'edit-toolbar') {
                    $("#name").attr("readOnly",true);
                    $("#username").attr("readOnly",true);
                    $("#mobile").attr("readOnly",true);
                    $("#email").attr("readOnly",true);
                    fn.edit(items[0]);
                } else if (obj.event === 'del-toolbar') {
                    fn.del(items[0]);
                } else if (obj.event === 'reset-toolbar') {
                    fn.reset(items[0]);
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
            fn.edit(item);
        } else if (obj.event === 'del-tool') {
            fn.del(item);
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
    fn.load();
});