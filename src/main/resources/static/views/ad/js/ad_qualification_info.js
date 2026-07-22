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
        },
        showDetailInfo: function () {
            admin.req({
                url: '../../ad/qualification/queryByUserId.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    if (data.data == null) {
                        $('#qualification-detail-form')[0].reset();//清空表单
                        $('#qualification-form')[0].reset();//清空表单
                        $('#qualification-img').attr("src", '');
                    } else {
                        if (data.code == 0) {
                            form.val('qualification-detail-form', data.data);
                            form.val('qualification-form', data.data);
                            if (data.data.businessLicenseUrl != '' && data.data.businessLicenseUrl != undefined) {
                                $('#qualification-img').attr("src", '../../' + data.data.businessLicenseUrl);
                            }
                        }
                    }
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
                            fn.status();
                            fn.showDetailInfo();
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
                    if (data.success) {
                        layer.closeAll();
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
        , del: function (company, id) {
            layer.confirm('是否删除公司名称为【' + company + '】资质？', {
                title: '删除'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../ad/qualification/delete.json?id=' + id
                    , contentType: "application/json;charset=UTF-8"
                    , dataType: 'json'
                    , type: 'delete'
                    , success: function (data) {
                        layer.msg(data.message);
                        layer.close(load);
                        if (data.success) {
                            fn.showDetailInfo();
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
    fn.load();
    fn.showDetailInfo();
    if ($("div[name='fieldBoxQuery']").length > 0) {
        $('#fieldQuery').show(function () {
            $('#fieldQuery').on('click', function () {
                $("div[name='fieldBoxQuery']").toggle();
            });
        });
    }
    $('#bnt-qualification').on('click', function () {
        fn.showDetailInfo();
        fn.edit();
    });
    $('#bnt-del-qualification').on('click', function () {
        const company = $('#s_company').val();
        const id = $('#s_id').val();
        if (company == null || company == '') {
            layer.msg("还未填写资质信息!");
            return;
        }
        fn.del(company, id);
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
});