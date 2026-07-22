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
        copy: function (item, id) {
            var clipboard = new ClipboardJS('#' + id, {
                text: function () {
                    return item.fileUrl;
                }
            });
            clipboard.on('success', function (e) {
                layer.msg("标题为:[" + item.name + "]文件地址复制成功!");
                clipboard.destroy();
                e.clearSelection();
            });
        },
        dump: function (item) {
            $('#id').val(0);
            if (item) {
                form.val('cms-file-form', item);//表单赋值
            } else {
                $('#cms-file-form')[0].reset();//清空表单
            }
        },
        //查询
        query: function () {
            tableRender.reload({
                where: {
                    name: $('#s_filename').val()
                }
                , page: {
                    curr: 1
                }
            });
        }, isPic: function (pic) {
            var strFilter = ".jpeg|.gif|.jpg|.png|.bmp|"
            if (pic.indexOf(".") > -1) {
                var p = pic.lastIndexOf(".");
                var strPostfix = pic.substring(p, pic.length) + '|';
                strPostfix = strPostfix.toLowerCase();
                if (strFilter.indexOf(strPostfix) > -1) {
                    return true;
                }
            }
            return false;
        }
        , edit: function (item) {
            fn.dump(item);
            admin.popup({
                type: 1
                , title: (item) ? '文件编辑' : '文件添加'
                , area: '100'
                , content: $('#cms-file-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(cms-file-submit)', function (data) {
                        fn.save(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#cms-file-submit').trigger('click');
                }
            });
        }
        , save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../cms/file/' + ((data.id === '0') ? 'save.json' : 'edit.json')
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
                    url: '../../cmd/file/delete.json?id=' + items.id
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

        }
    };
    const tableRender = table.render({
        id: 'cms-file-table'
        , elem: '#cms-file-table'
        , toolbar: '#cms-file-toolbar'
        , url: '../../cms/file/list.json'
        , page: true
        , where: {}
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
                , {field: 'name', title: '文件名称'}
                , {field: 'remarks', title: '备注信息', width: 100}
                , {
                field: 'fileUrl', align: 'center', title: '文件地址', width: 132, templet: function (d) {
                    if (fn.isPic(d.fileUrl)) {
                        return '<img src="' + d.fileUrl + '" height="100%" lay-event="show-img">';
                    }
                    return '<img src="../../home/img/default.png' +
                        '" height="100%" lay-event="show-img">';
                }
            }
                , {field: 'createTime', title: '创建时间', width: 122, hide: true}
                , {field: 'updateTime', title: '更新时间', width: 122, hide: true}
                , {title: '操作', align: 'center', toolbar: '#cms-file-tool', width: 210}
            ]
        ],
        done: function (res, curr, count) {

        }
    });
    //绑定工具栏事件
    table.on('toolbar(cms-file-table)', function (obj) {
        const items = table.checkStatus('cms-file-table').data;
        if (obj.event === 'add-toolbar') {
            fn.edit(null)
        }
        if (obj.event === 'refresh-toolbar') {
            tableRender.reload();
        }
        if (obj.event === 'edit-toolbar' || obj.event === 'del-toolbar' || obj.event === 'copy-url-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                if (obj.event === 'edit-toolbar') {
                    fn.edit(items[0])
                }
                if (obj.event === 'del-toolbar') {
                    fn.del(items[0])
                }
            }
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(cms-file-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'edit-tool') {
            fn.edit(item)
        }
        if (obj.event === 'del-tool') {
            fn.del(item)
        }
        if (obj.event === 'copy-url-tool') {
            fn.copy(item, 'copy-url-tool');
        }
        if (obj.event === 'show-img') {
            if (fn.isPic(obj.data.fileUrl)) {
                showImg1(obj.data.fileUrl, false);
            } else {
                layer.msg("不是图片不可点击放大!");
            }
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

    //普通图片上传
    upload.render({
        elem: '#layuiadmin-upload-cmsfile'
        , url: '/cms/file/upload'
        , accept: 'file'
        , done: function (res) {
            $('#file').val(res.message);
            $('#fileUrl').val(res.message);
            layer.msg("文件上传成功!");
        }
    });

    function showImg1(src, title) {
        const img = new Image();
        img.src = src;
        var winHeight = layui.$(window).height() - 100;
        var imgHeight = img.height;
        var winWidth = layui.$(window).width();
        var imgWidth = img.width;
        if (imgWidth > winWidth) {
            var num = imgWidth / winWidth / 0.8;
            imgWidth = imgWidth / num;
            imgHeight = imgHeight / num + 10;
        }
        layer.open({
            type: 1,
            offset: 'auto',
            area: [((imgWidth > winWidth) ? winWidth : imgWidth) + 'px', ((imgHeight > winHeight) ? winHeight : imgHeight) + 'px'],
            shadeClose: true,
            scrollbar: false,
            title: title,
            content: '<div style="height:100%;text-align: center;"><img src="' + img.src + '" height="' + imgHeight + '" width="' + imgWidth + 'px;"></div>'
        });
    }

    fn.load();
});