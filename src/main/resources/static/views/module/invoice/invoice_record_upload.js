layui.config({
    base: '../../layui-admin/'
}).extend({
    index: 'lib/index'
}).use(['index', 'table', 'laydate','upload'], function () {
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
    }
    const fn = {
        dump: function (item) {
            $('#id').val(0);
            $('#billPath').val('');
            if (item) {
                $('#id').val(item.id);
                form.val('record-upload-form', item);//表单赋值
            } else {
                $('#record-upload-form')[0].reset();
            }
        },
        query: function () {
            tableRender.reload({
                where: {}
                , page: {
                    curr: 1
                }
            });
        },
        edit: function (item) {
            fn.dump(item);
            admin.popup({
                type: 1
                , title: (item) ? '编辑' : '添加'
                , area: '100'
                , content: $('#record-upload-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定编辑数据提交
                    form.on('submit(record-upload-submit)', function (data) {
                        fn.save(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#record-upload-submit').trigger('click');
                }
            });
        }
        //保存（POST：添加；PUT：修改）
        , save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../invoice/record/' + ((data.id === '0') ? 'save.json' : 'edit.json')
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
        },
        del: function (item) {
            layer.confirm('是否删除信息?', {
                title: '删除'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '../../invoice/record/delete.json'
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
    };
    const tableRender = table.render({
        id: 'record-upload-table'
        , elem: '#record-upload-table'
        , toolbar: '#record-upload-toolbar'
        , url: '../../invoice/record/recordUploadList.json'
        , page: true
        , where: {
            applyId: $('#applyId').val()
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
                , {field: 'id', merge: true, title: '编号', hide: true}
                , {field: 'actualAmount', title: '发票金额', align: 'right'}
                , {
                field: 'billPath', title: '发票', align: 'center', width: 200, templet: function (d) {
                    return commonRowShow(d.billPath);
                }
            }
                , {field: 'createTime', title: '开票时间', align: 'center', width: 175}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(record-upload-table)', function (obj) {
        const items = table.checkStatus('record-upload-table').data;
        if (obj.event === 'add-toolbar') {
            $('#record-upload-form')[0].reset();
            fn.edit()
        }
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
        }else if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
    });
    $('#query-field').on('click', function () {
        fn.query();
    });
    //普通图片上传
    upload.render({
        elem: '#bill-path-button'
        , url: '/uploadBill'
        , accept: 'images'
        , size: 500
        , data: {
            id: function () {
                return $('#id').val();
            }
        }
        , acceptMime: 'image/*'
        , done: function (res) {
            if (res.code == 0) {
                $('#billPath').val(res.message);
            } else {
                layer.msg('上传失败');
            }
        }
    });
});