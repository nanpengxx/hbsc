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
            const date1 = util.toDateString(now, fmt);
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
                form.val('qualification-form', item);//表单赋值
            } else {
                $('#qualification-form')[0].reset();//清空表单
            }
        },
        //查询
        query: function () {
            tableRender.reload({
                where: {
                    username: $('#s_username').val()
                    , status: $('#s_type').val()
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
                , title: (item) ? '资质编辑' : '资质添加'
                , area: '100'
                , content: $('#qualification-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(qualification-submit)', function (data) {
                        fn.save(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#qualification-submit').trigger('click');
                }
            });
        }
        , save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../ad/qualification/' + ((data.id === '0') ? 'save.json' : 'edit.json')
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
                , content: $('#qualification-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(qualification-submit)', function (data) {
                        fn.verifySave(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#qualification-submit').trigger('click');
                }
            });
        }
        //保存（POST：添加；PUT：修改）
        , verifySave: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../ad/qualification/verify.json'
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
        //删除
        , del: function (items) {
            layer.confirm('是否删除【' + items.userName + '】资质？', {
                title: '删除'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../ad/qualification/delete.json?id=' + items.id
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
        id: 'qualification-table'
        , elem: '#qualification-table'
        , toolbar: '#qualification-toolbar'
        , url: '../../ad/qualification/list.json'
        , page: true
        , where: {
            userName: $('#s_username').val()
            , status: $('#s_type').val()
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
                , {field: 'userName', title: '用户名称', width: 100}
                , {field: 'shortName', title: '公司简称', width: 160}
                , {field: 'company', align: 'left', title: '公司名称', hide: true}
                , {field: 'type', align: 'left', title: '行业类型'}
                , {
                field: 'businessLicenseUrl', align: 'center', title: '资质图片', width: 100, templet: function (data) {
                    if (data.businessLicenseUrl != '' && data.businessLicenseUrl != undefined) {
                        return '<img src="../../' + data.businessLicenseUrl + '" height="100%" lay-event="show-img">';
                    }
                    return '';
                }
            }, {field: 'status', align: 'left', title: '审核状态', templet: '#status-tpl', width: 100}
                , {field: 'verifyReason', align: 'left', title: '审核信息', hide: true}
                , {field: 'createTime', align: 'center', title: '创建时间', width: 120}
                , {title: '操作', align: 'center', toolbar: '#qualification-tool', width: 80}
            ]
        ],
        done: function (res, curr, count) {
        }
    });
    //绑定工具栏事件
    table.on('toolbar(qualification-table)', function (obj) {
        const items = table.checkStatus('qualification-table').data;
        if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        } else if (obj.event === 'verify-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                if (obj.event === 'verify-toolbar') {
                    $('#verifyDiv').show();
                    $("#type").attr("disabled", true).addClass('layui-disabled');
                    $('#shortName').attr("disabled", true).addClass('layui-disabled');
                    $('#company').attr("disabled", true).addClass('layui-disabled');
                    $('#layuiadmin-upload-qualifaction').addClass("layui-btn-disabled").attr("disabled", true);
                    fn.verifyData(items[0]);
                }
            }
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(qualification-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'edit-tool') {
            $('#verifyDiv').hide();
            $("#type").attr("disabled", false).removeClass("layui-disabled")
            $('#shortName').attr("disabled", false).removeClass("layui-disabled");
            $('#company').attr("disabled", false).removeClass("layui-disabled");
            $('#layuiadmin-upload-qualifaction').removeClass("layui-btn-disabled").attr("disabled", false);
            fn.edit(item);
        }
        if (obj.event === 'verify-tool') {
            $('#verifyDiv').show();
            $("#type").attr("disabled", true).addClass('layui-disabled');
            $('#shortName').attr("disabled", true).addClass('layui-disabled');
            $('#company').attr("disabled", true).addClass('layui-disabled');
            $('#layuiadmin-upload-qualifaction').addClass("layui-btn-disabled").attr("disabled", true);
            fn.verifyData(item);
        }
        else if (obj.event === 'show-img') {
            showImg('../../' + obj.data.businessLicenseUrl,false);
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

    //普通图片上传
    upload.render({
        elem: '#layuiadmin-upload-qualifaction'
        , url: '/uploadQualification'
        , accept: 'images'
        , acceptMime: 'image/*'
        , done: function (res) {
            $('#file').val(res.message);
            $('#businessLicenseUrl').val(res.message);
        }
    });
    fn.load();
});