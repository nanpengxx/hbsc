layui.config({
    base: '../../../layui-admin/'
}).extend({
    index: 'lib/index',
    xmSelect: 'xm-select',
    tinymce: 'tinymce/tinymce'
}).use(['index', 'form', 'treeTable', 'tinymce'], function () {
    const $ = layui.$;
    const admin = layui.admin;
    const form = layui.form;
    const layer = layui.layer;
    const treeTable = layui.treeTable;
    const t = layui.tinymce;
    const fn = {
        dump: function (item) {
            $('#id').val(0);
            if (item) {
                form.val('menu-form', item);//表单赋值
            } else {
                $('#menu-form')[0].reset();//清空表单
            }
        },
        bannerDump: function (item) {
            $('#moduleId').val('');
            $('#modelName').val('');
            $('#bannerUrl').val('');
            $('#modelSort').val('');
            if (item) {
                form.val('cms-v2-model-form', item);//表单赋值
                $('#moduleId').val(item.id);
                $('#modelName').val(item.name);
            } else {
                $('#cms-v2-model-form')[0].reset();//清空表单
            }
        }
        //打开编辑窗口
        , edit: function (item) {
            fn.dump(item);
            admin.popup({
                type: 1
                , title: (item) ? '内容编辑' : '内容添加'
                , area: '100'
                , content: $('#menu-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    form.on('submit(menu-submit)', function (data) {
                        fn.save(data.field, function () {
                            layer.close(index);
                            fn.root();
                        });
                    });
                    $('#menu-submit').trigger('click');
                }
            });
        },
        queryContent: function (item) {
            admin.req({
                url: '/cms/queryByModuleId.json?moduleId=' + item.id
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'GET'
                , success: function (data) {
                    if (data.data != null) {
                        t.get('#content').setContent(data.data.content);
                    } else {
                        t.get('#content').setContent('');
                    }
                }
            });
        },
        editContent: function (item) {
            $('#contentId').val(item.id);
            admin.popup({
                type: 1
                , title: '内容编辑'
                , area: ['95%', '95%']
                , content: $('#content-form')
                , offset: 'auto'
                , btn: ['确定', '取消']
                , yes: function (index) {
                    form.on('submit(content-submit)', function (data) {
                        fn.saveContent(data.field, function () {
                            layer.close(index);
                        });
                    });
                    $('#content-submit').trigger('click');
                }, success: function () {
                    t.render({
                        elem: "#content",
                        images_upload_url: "/cms/content/uploadPicture", //图片的上传接口
                        height: layui.$(window).height() - 200
                    }, function (opt, edit) {
                        fn.queryContent(item);
                    });
                }
            });
        },
        editBanner: function (item) {
            fn.bannerDump(item);
            admin.popup({
                type: 1
                , title: '图片添加'
                , area: '100'
                , content: $('#cms-v2-model-form')
                , btn: ['确定', '取消']
                , yes: function (index) {
                    form.on('submit(cms-v2-model-submit)', function (data) {
                        fn.bannerSave(data.field, function () {
                            layer.closeAll();
                            fn.root();
                        });
                    });
                    $('#cms-v2-model-submit').trigger('click');
                }
            });
        },
        saveContent: function (data, fn) {
            const load = layer.load();
            var content = t.get('#content').getContent();
            // if (content.indexOf("<pre>") == '-1') {
            //     console.info(content)
            //     layer.msg("保存的格式不正确,");
            //     layer.close(load);
            //     return;
            // }
            $('#content').val(content);
            data.content = content;
            admin.req({
                url: '/cms/content/save.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'post'
                , data: JSON.stringify(data)
                , success: function (data) {
                    layer.msg(data.message);
                    layer.close(load);
                    treeTableRender.reload();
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
        , del: function (item) {
            layer.confirm('是否删除标题【' + item.name + '】？', {
                title: '删除'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                layer.close(index);
                const load = layer.load();
                admin.req({
                    url: '/cms/v2/module/delete.json'
                    , dataType: 'json'
                    , type: 'delete'
                    , data: {id: item.id}
                    , success: function (data) {
                        layer.msg(data.message);
                        layer.close(load);
                        treeTableRender.reload();
                        fn.root();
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
            const load = layer.load();
            admin.req({
                url: '/cms/v2/' + ((data.id === '0') ? 'save.json' : 'edit.json')
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'post'
                , data: JSON.stringify(data)
                , success: function (data) {
                    layer.msg(data.message);
                    layer.close(load);
                    treeTableRender.reload();
                    if (data.success) {
                        typeof fn === 'function' && fn();
                    }
                }
                , error: function () {
                    layer.msg('请求异常，请重试！');
                    layer.close(load);
                }
            });
        }//保存（POST：添加；PUT：修改）
        , bannerSave: function (data, fn) {
            const load = layer.load();
            admin.req({
                url: '/cms/v2/model/save.json'
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type:'post'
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
        //打开选择菜单图标窗口
        , icon: function () {
            layer.open({
                type: 2
                , skin: 'layui-layer-molv'
                , title: '图标'
                , area: ['800px', '400px']
                , shadeClose: true
                , content: '/views/admin/icon.html'
            });
        }
        //加载顶级菜单
        , root: function () {
            admin.req({
                url: '/admin/menu/root.json'
                , dataType: 'json'
                , type: 'get'
                , success: function (data) {
                    if (data.success) {
                        $('#parentId').empty().append(new Option('顶级菜单', '0'));
                        layui.each(data.data, function (index, item) {
                            $('#parentId').append(new Option(item.title, item.id));
                        });
                        form.render("select");
                    }
                }
            });
        }
        //加载属性
        , attr: function () {
            admin.req({
                url: '../../admin/menu/attr.json'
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
                url: '../../admin/menu/status.json'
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
        , option: function (text, value) {
            const option = new Option();
            option.text = text;
            option.value = value;
            option.disabled = value === 0;
            return option;
        }
        , load: function () {
        }
    };
    //生成树形表格
    const treeTableRender = treeTable.render({
        id: 'menu-table'
        , elem: '#menu-table'
        , toolbar: '#menu-toolbar'
        , url: '/cms/v2/module/tree/list.json?type=2'
        , tree: {
            iconIndex: 1
            , idName: 'name'
            , childName: 'children'
            , getIcon: function (d) {
                return '<i class="' + d.iconCls + '"></i>';
            }
        }
        , parseData: function (data) {
            return {
                "code": data.code
                , "msg": data.message
                , "count": data.total
                , "data": data.data
            };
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
                , {field: 'name', title: '标题', width: 220}
                , {field: 'subTitle', title: '描述', minWidth: 90}
                , {field: 'linkUrl', title: '跳转地址', minWidth: 90, hide: true}
                , {field: 'orderId', title: '排序', align: 'right', width: 80, edit: 'number'}
                , {
                field: 'url', title: '图标', align: 'center', width: 127, templet: function (d) {
                    if (d.url != null) {
                        return '<img src="' + d.url + '" height="25px;" lay-event="show-img">';
                    }
                    return '';
                }
            }
                , {
                field: 'activeUrl', title: '图标', align: 'center', width: 127, templet: function (d) {
                    if (d.url != null) {
                        return '<img src="' + d.activeUrl + '" height="25px;" lay-event="show-active-url">';
                    }
                    return '';
                }
            }, {
                field: 'status', title: '状态', align: 'center', width: 60, templet: function (d) {
                    return d.status == 1 ? '启用' : '停用';
                }
            }
                , {title: '操作', align: 'center', toolbar: '#menu-tool', width: 190}
            ]
        ]
        , done: function () {
        }
    });
    //绑定工具栏事件
    treeTable.on('toolbar(menu-table)', function (obj) {
        const items = treeTableRender.checkStatus();
        if (obj.event === 'add-toolbar') {
            $('#parentId').val(0);
            if (items.length > 0 && items[0].id > 0) {
                $('#parentId').val(items[0].id);
            }
            fn.edit();
        } else if (obj.event === 'edit-toolbar' || obj.event === 'content-toolbar' || obj.event === 'del-toolbar' || obj.event === 'content-toolbar' || obj.event === 'banner-toolbar') {
            if (items.length <= 0) {
                layer.msg("请选择一条纪录！");
            } else {
                if (obj.event === 'edit-toolbar') {
                    fn.edit(items[0]);
                } else if (obj.event === 'del-toolbar') {
                    fn.del(items[0]);
                } else if (obj.event === 'content-toolbar') {
                    if (items[0].children != null && items[0].children.length > 0) {
                        layer.msg("只可给最后一级子模块添加内容!");
                    } else {
                        fn.editContent(items[0]);
                    }
                } else if (obj.event === 'banner-toolbar') {
                    fn.editBanner(items[0]);
                }
            }
        } else if (obj.event === 'refresh-toolbar') {
            treeTableRender.reload();
        } else if (obj.event === 'expand-toolbar') {
            treeTableRender.expandAll();
        } else if (obj.event === 'fold-toolbar') {
            treeTableRender.foldAll();
        }
    });
    //绑定表格数据行操作事件
    treeTable.on('tool(menu-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'edit-tool') {
            fn.edit(item);
        } else if (obj.event === 'del-tool') {
            fn.del(item);
        } else if (obj.event === 'content-tool') {
            if (item.children != null && item.children.length > 0) {
                layer.msg("只可给最后一级子模块添加内容!");
            } else {
                fn.editContent(item);
            }
        }
        else if (obj.event==='show-img'){
            if(obj.data.url!=null){
                showImg(obj.data.url, false);
            }
        } else if (obj.event==='show-active-url'){
            if(obj.data.activeUrl!=null){
                showImg(obj.data.activeUrl, false);
            }
        }
    });
    //监听单元格编辑
    treeTable.on('edit(menu-table)', function (obj) {
        obj.data[obj.field] = obj.value
        fn.save(obj.data);
    });
    //打开选择菜单图标窗口
    $('#iconCls').on('click', function () {
        fn.icon();
    });
    $('#iconClsClear').on('click', function () {
        $('#iconCls').val('');
        $('#iconClsClear').attr('class', '');
    });
    fn.load();
});