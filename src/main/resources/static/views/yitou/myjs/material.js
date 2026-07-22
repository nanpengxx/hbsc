weui.tab('#tab', {defaultIndex: 0});
weui.searchBar('#searchBar');
var materialStatus = 1;
var page = 1;
var limit = 5;
var fn = {
    load:function (){
        $('#status1').on('click', function() { materialStatus = 1;fn.divClear(1);fn.queryData('暂无数据')});
        $('#status0').on('click', function() { materialStatus = 0;fn.divClear(0);fn.queryData('暂无数据')});
        $('#status2').on('click', function() { materialStatus = 2;fn.divClear(2);fn.queryData('暂无数据')});
        $('#weui-icon-clear').on('click', function () {
            fn.searchTool();
        });
        $('#weui-search-bar__cancel-btn').on('click', function () {
            fn.searchTool();
        });
        $('#weui-search-bar__form').submit(function () {
            fn.searchTool();
            return false;
        });
        fn.queryData("暂无数据");
    }
    ,searchTool:function (){
        fn.pageInit();
        fn.queryData('无匹配结果');
    }
    ,divClear:function (val){
        $('#material_list'+val).empty();
        page = 1;
        limit = 5;
    }
    ,noData:function (data,title){
        $('#noData').css('display',"none");
        if (data.length==0){
            $('#noData').css('display',"");
            $('#noDataHtml').html(title);
        }
    }
    ,pageInit:function (){
        page = 1;
        $("#material_list"+materialStatus).html("");
    }
    ,queryData:function (title){
        Ajax('../transaction/material/list.json','get',{materialName:$('#search').val(),page:page,limit:limit,examineStatus:materialStatus},'加载中',function (result){
            fn.listShow(result.data,title);
        });
    }
    ,moreData:function (){
        page+=1;
        fn.queryData("已全部加载")
    }
    ,getContent:function (data){
        const t = [];
        t.push('<a id = "div-'+data.id+'" class="weui-media-box weui-media-box_appmsg">');
        t.push('<div class="weui-media-box__hd">');
        if (data.materialType==1){
            t.push('    <img id = "material-'+data.id+'" class="weui-media-box__thumb" onClick="fn.openPreview(this.src,'+data.materialType+')">');
        }else{
            if (isiOS){
                t.push('    <video id = "material-'+data.id+'" poster="../../views/yitou/images/video_play.png" style="background: #ccc" width="100%">');
            }else {
                t.push('    <video id = "material-'+data.id+'" poster="../../views/yitou/images/video_play.png" style="background: #ccc" width="100%" onClick="fn.openPreview(this.src,'+data.materialType+')">');
            }
            t.push('        <source src="" type="video/mp4">');
            t.push('    </video>');
            //    t.push('    <video id = "material-'+data.id+'" class="weui-media-box__thumb" onClick="fn.openPreview(this.src,'+data.materialType+')">');
        }
        t.push('</div>');
        t.push('<div class="weui-media-box__bd">');
        t.push('    <strong class="weui-media-box__title">'+data.materialName+'</strong>');
        t.push('    <p class="weui-media-box__desc">'+data.describes+'</p>');
        if(data.examineMsg){
            t.push('    <p class="weui-media-box__desc">审核意见:'+data.examineMsg+'</p>');
        }
        t.push('    <ul class="weui-media-box__info" style="text-align: right">');
/*        t.push('        <li id = "del-'+data.id+'" class="weui-btn weui-btn_mini weui-btn_warn">删除</li>');*/
        t.push('        <li id = "operate-'+data.id+'" class="weui-btn weui-btn_mini weui-btn_default">管理</li>');
        t.push('        <li id = "launch-'+data.id+'" class="weui-btn weui-btn_mini weui-btn_warn">投放</li>');
        t.push('    </ul>');
        t.push('</div>');
        t.push('</a>');
        return t.join(' ');
    }
    ,listShow:function (data,title){
        fn.noData(data,title);
        $.each(data,function (i){
            var material = data[i];
            $("#material_list"+materialStatus).append(fn.getContent(material));
            //对新标签，绑定事件
            $('#material-'+material.id).attr("src", "../../"+material.materialUrl);
/*            $('#del-'+material.id).on('click', function() { fn.del(material)});*/
            $('#launch-'+material.id).on('click', function() { fn.launch(material)});
            $('#operate-'+material.id).on('click', function() { fn.operate(material)});
            if (material.materialType==2&&isiOS){
                $('#material-'+material.id).on('click',function() {
                    fn.videoView('material-'+material.id,"../../"+material.materialUrl);
                });
            }
        })
    }
    ,operate:function(data){
        weui.actionSheet([
            {
                label: '订单投放',
                onClick: function () {
                    fn.launch(data)
                }
            }, {
                label: '资质管理',
                onClick: function () {
                    window.location.href="upload_aptitude.html?materialId="+data.id;
                }
            }, {
                label: '删除物料',
                onClick: function () {
                    fn.del(data);
                }
            }
        ], [
            {
                label: '取消',
                onClick: function () {
                    console.log('取消');
                }
            }
        ], {
            className: 'custom-classname',
            onClose: function(){

            },
            onClickMask: function() {

            }
        });
    }
    ,del:function(data){
        weui.dialog({
            title: '删除确认',
            content: '是否删除 "'+data.materialName+'" ？',
            className: 'custom-classname',
            buttons: [{
                label: '取消',
                type: 'default',
                onClick: function (){  }
            }, {
                label: '删除',
                type: 'primary',
                onClick: function (){
                    Ajax('../transaction/material/delete.json','delete',{id:data.id},'删除中',function (result){
                        if(result.success){
                            $("#div-"+data.id).hide();
                            weui.toast("删除成功");
                        }else{
                            weui.topTips('错误码：'+result.code+","+result.message, 3000);
                        }
                    });
                }
            }]
        });
    }
    ,launch:function (data){
        //审核未通过
        if(materialStatus!=1){
            weui.dialog({
                title: '提示',
                content: '素材审核未通过，暂不能投放！',
                className: 'custom-classname',
                buttons: [{
                    label: '知道了',
                    type: 'default',
                    onClick: function () {  }
                }]
            });
            return;
        }
        if($('#adTypeId').val()){
            window.location.href="launch_home.html?materialId="+data.id+"&adTypeId="+$('#adTypeId').val()+"&poiId="+$('#poiId').val();
        }else{
            window.location.href="launch.html?materialId="+data.id;
        }
    }
    ,videoView:function (id,url){
        var myVideo=document.getElementById(id);
        if (myVideo.paused){
            myVideo.play();
        }else {
            myVideo.pause();
        }
    }
    ,openPreview:function(src,type){
        document.getElementById('weuiTab').style.display='none';
        var img = document.getElementById('img');
        var video = document.getElementById('video');
        if(type==1){
            img.src = src;
            img.style.display="";
            video.style.display="none";
        }else{
            video.src = src;
            img.style.display="none";
            video.style.display="";
            video.play();
        }
        document.getElementById('preview-div').style.display='block';
        setTimeout(function (){
            var div1=document.getElementById('div1');
            div1.style.top =  (parseInt(window.innerHeight/2))+'px';
            div1.style.marginTop = -parseInt((div1.offsetHeight)/2)+'px';
        },100);
    }
    ,closePreview:function(){
        document.getElementById('weuiTab').style.display='';
        document.getElementById('preview-div').style.display='none';
        var myVideo=document.getElementById("video");
        myVideo.pause();
    }
}
fn.load();