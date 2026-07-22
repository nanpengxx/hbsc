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
                form.val('cms-screen-form', item);//表单赋值
            } else {
                $('#cms-screen-form')[0].reset();//清空表单
            }
        },
        //查询
        query: function () {
            tableRender.reload({
                where: {
                    name: $('#s_filename').val(),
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
                , title: (item) ? '文件编辑' : '文件添加'
                , area: '500px'
                , content: $('#cms-screen-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    //绑定用户编辑数据提交
                    form.on('submit(cms-screen-submit)', function (data) {
                        fn.save(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#cms-screen-submit').trigger('click');
                }
            });
        }
        , save: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '../../cms/screen/' + ((data.id === '0') ? 'save.json' : 'edit.json')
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
                    url: '../../cms/screen/delete.json?id=' + items.id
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
        id: 'cms-screen-table'
        , elem: '#cms-screen-table'
        , toolbar: '#cms-screen-toolbar'
        , url: '../../cms/screen/list.json'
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
                , {field: 'name', title: '标题', width: 130}
                , {field: 'description', title: '内容描述', align: 'left'}
                , {field: 'orderId', title: '序号', align: 'right', width: 60}
                , {
                field: 'status', title: '状态', align: 'center', width: 60, templet: function (d) {
                    return d.status == 1 ? '启用' : '停用';
                }
            }
                , {
                field: 'fileUrl', align: 'center', title: '图标图片', width: 92, templet: function (d) {
                    return '<img src="' + d.iconUrl + '" height="100%" lay-event="show-iconImg">';
                }
            }, {
                field: 'fileUrl', align: 'center', title: '背景图片', width: 132, templet: function (d) {
                    return '<img src="' + d.fileUrl + '" height="100%" lay-event="show-img">';
                }
            }
                , {title: '操作', align: 'center', toolbar: '#cms-screen-tool', width: 140}
            ]
        ],
        done: function (res, curr, count) {

        }
    });
    //绑定工具栏事件
    table.on('toolbar(cms-screen-table)', function (obj) {
        const items = table.checkStatus('cms-screen-table').data;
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
                    fn.edit(items[0])
                }
                if (obj.event === 'del-toolbar') {
                    fn.del(items[0])
                }
            }
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(cms-screen-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'edit-tool') {
            fn.edit(item)
        }
        if (obj.event === 'copy-tool') {
            var clipBoardContent = obj.data.fileUrl;
            window.clipboardData.setData("Text", clipBoardContent);
            alert("复制成功!");
        }
        if (obj.event === 'del-tool') {
            fn.del(item)
        } else if (obj.event === 'show-img') {
            showImg1(obj.data.fileUrl, false);
        } else if (obj.event === 'show-iconImg') {
            showImg1(obj.data.iconUrl, false);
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

    function showImg1(src, title) {
        const img = new Image();
        img.src = src;
        const winHeight = layui.$(window).height() - 100;
        const imgHeight = img.height;
        const winWidth = layui.$(window).width();
        const imgWidth = img.width;
        layer.open({
            type: 1,
            offset: 'auto',
            area: [((imgWidth > winWidth) ? winWidth : imgWidth) + 'px', '100'],
            shadeClose: true,
            scrollbar: false,
            title: title,
            content: '<div style="height:100%;text-align: center;"><img src="' + img.src + '" height="100%"></div>'
        });
    }
});