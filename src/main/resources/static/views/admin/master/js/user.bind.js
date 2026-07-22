layui.config({
    base: '../../layui-admin/'
}).extend({
    index: 'lib/index'
}).use(['index',  'table'], function () {
    const $ = layui.$;
    const admin = layui.admin;
    const layer = layui.layer;
    const table = layui.table;
    const fn = {
        saveUrl:'../../admin/user/agent/bind/save.json',
        unbindSaveUrl:'../../admin/user/agent/unbind/save.json',
        //一级代理查询
        firstLevelTableQuery: function (userId,name,username) {
            firstLevelTableRender.reload({
                where: {
                    userId:userId,
                    name:name,
                    username:username,
                }
                , page: {
                    curr: 1
                }
            });
        }
        //渠道代理查询
        ,channelTableQuery: function (userId,name,username) {
            channelTableRender.reload({
                where: {
                    userId:userId,
                    name:name,
                    username:username,
                }
                , page: {
                    curr: 1
                }
            });
        }
        ,save: function (item,url) {
            const load = layer.load();
            admin.req({
                  url:url
                , contentType: "application/json;charset=UTF-8"
                , dataType: 'json'
                , type: 'post'
                , data: JSON.stringify(item)
                , success: function (data) {
                    layer.msg(data.message);
                    layer.close(load);
                    if (data.success) {
                        firstLevelTableRender.reload();
                    }
                }
                , error: function () {
                    layer.msg('请求异常，请重试！');
                    layer.close(load);
                }
            });
        }
        , roleId: 0
        , menuId: []
    };

    const channelTableRender = table.render({
        id: 'channel-agent-table'
        , elem: '#channel-agent-table'
        , toolbar: '#channel-agent-toolbar'
        , url: '../../admin/user/agent/bind/list.json'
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
                , {field: 'name', title: '姓名', width: 160,templet: function(d){
                    return d.name;
                }}
                , {field: 'username', title: '用户名称',minWidth:100}
                ,{field: 'company',title: '公司名称',minWidth: 100,hide:true}
                , {fixed: 'right',title: '操作', align: 'center', toolbar: '#channel-agent-tool', width: 133}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(channel-agent-table)', function (obj) {
        const items = table.checkStatus('channel-agent-table').data;
        if (obj.event === 'refresh-toolbar') {
            channelTableRender.reload();
        }
    });
    //绑定表格数据行操作事件
    table.on('tool(channel-agent-table)', function (obj) {
        const item = obj.data;
        if (obj.event === 'query-tool') {
            obj.tr.find("i[class='layui-anim layui-icon']").trigger("click");
            fn.firstLevelTableQuery(item.id);
        }else if(obj.event === 'bind-tool'){
            obj.tr.find("i[class='layui-anim layui-icon']").trigger("click");
            fn.firstLevelTableQuery('');
        }
    });


    const  firstLevelTableRender= table.render({
        id: 'first-level-agent-table'
        , elem: '#first-level-agent-table'
        , toolbar: '#first-level-agent-toolbar'
        , url: '../../admin/user/agent/bind/first_agent.json'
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
                , {field: 'username', title: '用户名称', minWidth:100}
                ,{field: 'company',title: '公司名称',minWidth: 100,hide:true}
            ]
        ]
    });
    //绑定工具栏事件
    table.on('toolbar(first-level-agent-table)', function (obj) {
        const items = table.checkStatus('first-level-agent-table').data;
        if (obj.event === 'bind-toolbar') {
            const channelAgent = table.checkStatus('channel-agent-table').data
            const firstLevelAgent = table.checkStatus('first-level-agent-table').data
            if(firstLevelAgent.length<=0){
                layer.msg("请选择一个一级代理！");
                return ;
            }
            if (channelAgent.length <= 0) {
                layer.msg("请选择一个渠道代理！");
                return ;
            } else {
                layer.confirm('用户【' + channelAgent[0].username +'】与【' + firstLevelAgent[0].username +'】进行绑定?', {
                    title: '绑定'
                    , icon: 3
                    , closeBtn: 0
                    , skin: 'layui-layer-admin'
                }, function (index) {
                    fn.save({userId:firstLevelAgent[0].id,bindUserId:channelAgent[0].id},fn.saveUrl);
                });
            }
        }else if(obj.event === 'unbind-toolbar'){
            const roleMenu = {id: null, menuId: []};
            const channelAgent = table.checkStatus('channel-agent-table').data
            const firstLevelAgent = table.checkStatus('first-level-agent-table').data
            if(firstLevelAgent.length<=0){
                layer.msg("请选择一个一级代理！");
                return ;
            }
            if (channelAgent.length <= 0) {
                layer.msg("请选择一个渠道代理！");
            } else {
                layer.confirm('用户【' + channelAgent[0].username +'】与【' + firstLevelAgent[0].username +'】进行解绑?', {
                title: '解绑'
                , icon: 3
                , closeBtn: 0
                , skin: 'layui-layer-admin'
            }, function (index) {
                    fn.save({userId:firstLevelAgent[0].id,bindUserId:channelAgent[0].id},fn.unbindSaveUrl);
            });
            }
        }
        if (obj.event === 'refresh-toolbar') {
            firstLevelTableRender.reload();
        }
    });
    $('#query-field').on('click', function () {
        fn.firstLevelTableQuery('',$('#s_name').val(),$('#s_username').val());
    });
    $('#agent-query-field').on('click', function () {
        fn.channelTableQuery('',$('#s_agent_name').val(),$('#s_agent_username').val());
    });


});