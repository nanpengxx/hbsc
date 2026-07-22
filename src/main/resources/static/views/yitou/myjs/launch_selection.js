var map = new BMapGL.Map('all-map', {
    enableDblclickZoom: false,
    displayOptions: {
        building: false
    }
});
var terminalMap = new Map();
map.centerAndZoom(new BMapGL.Point(116.718, 40.142), 12);
map.enableScrollWheelZoom(true);
var bd = new BMapGL.Boundary();
var fn = {
    dateInit:function (){
        $('#date1').on('click', function() {
            weui.datePicker({
                start: new Date(), // 从今天开始
                end: 2030,
                onConfirm: function(result){
                    $('#date1').val(result[0].label+"-"+result[1].label+"-"+result[2].label);
                }
            });
        });
        $('#date2').on('click', function() {
            weui.datePicker({
                start: new Date(), // 从今天开始
                end: 2030,
                onConfirm: function(result){
                    $('#date2').val(result[0].label+"-"+result[1].label+"-"+result[2].label);
                }
            });
        });
    }
    ,adTypeInit:function (){
        Ajax('../resource/adsType/root.json','get',{},'加载中',function (result){
            const level1 = []
            if(result.success){
                $.each(result.data,function (i){
                    var levelData = {
                        label: result.data[i].title,
                        value: result.data[i].id
                    };
                    level1.push(levelData);
                })
            }
            $('#select1').on('click', function() {
                weui.picker(level1, {
                    onConfirm: function(result) {
                        $('#select1').val(result[0].label);
                        $('#adsType').val(result[0].value);
                        //重新加载，支持该广告类型的点位
                        fn.mapInit();
                        fn.loadPoi(fn.getSearchData());
                    }
                });
            });
        });
    }
    ,areaInit:function (){
        $('#area_input').on('click', function() {
            weui.picker(areaJson, {
                //此处编写各种属性和事件
                onConfirm: function(result) {
                    $('#area_input').val(result[0].label+"-"+result[1].label+"-"+result[2].label);
                    $('#province').val(result[0].label);
                    $('#city').val(result[1].label);
                    $('#county').val(result[2].label);
                }
            });
        });
    }
    ,sceneInit(level1,val){
        Ajax('../resource/industry/scene.json?parentId='+val,'get',{},'加载中',function (result){
            if(result.success){
                $.each(result.data,function (i){
                    var level2 = {
                        label: result.data[i].title,
                        value: result.data[i].id,
                    };
                    level1.children.push(level2);
                })
            }
        });
    }
    ,industryInit:function (){
        Ajax('../../resource/industry/root.json','get',{},'加载中',function (result){
            const label = [];
            if(result.success){
                $.each(result.data,function (i){
                    var level1 = {
                        label: result.data[i].title,
                        value: result.data[i].id,
                        children: []
                    };
                    fn.sceneInit(level1,result.data[i].id);
                    label.push(level1);
                })
                $('#select2').on('click', function() {
                    weui.picker(label, {
                        onConfirm: function(result) {
                            $('#select2').val(result[0].label+"-"+result[1].label);
                            $('#industryId').val(result[0].value);
                            $('#sceneId').val(result[1].value);
                        }
                    });
                });
            }
        });
    }
    ,delMarker:function(id){
        var allOverlay = map.getOverlays();
        for(var i = 0;i<allOverlay.length;i++) {
            //删除指定经度的点
            if(allOverlay[i].id == id){
                map.removeOverlay(allOverlay[i]);
                break;
            }
        }
    }
    ,loadPoi:function(data){
        var obj = JSON.parse(data);
        fn.mapHole(obj.province,obj.city,obj.county);
        Ajax('../yitou/poi/map.json','post',data,'加载点位',function (result){
            if(result.success){
                var poiList = result.data;
                $.each(poiList,function (i){
                    var poiInfo = poiList[i];
                    const title = (poiInfo.poiName+"(屏数："+poiInfo.screenNum)+(poiInfo.price&&$('#adsType').val()?" 价格：¥"+poiInfo.price+"屏/天":"")+")";
                    addHotelMarker(new BMapGL.Point(poiInfo.poiX,poiInfo.poiY),title,poiInfo.poiId);
                })
            }else{
                weui.topTips('错误码：'+result.code+","+result.message, 3000);
            }
        });
    }
    ,mapHole:function (province,city,district){
        var area = province+city+district;
        bd.get(area, function (rs) {
            var hole = new BMapGL.Polygon(rs.boundaries, {
                fillColor: 'blue',
                fillOpacity: 0.1
            });
            map.addOverlay(hole);
        });
        map.centerAndZoom(area, 12);
    }
    ,minMarker:function (point){
        const marker = new BMapGL.Marker(point);
        marker.setLabel(new BMapGL.Label("我的位置", {offset: new BMapGL.Size(10, -10)}));
        map.addOverlay(marker);
        marker.setAnimation(BMAP_ANIMATION_BOUNCE);
    }
    ,mapDW:function (){
        const allMapGeolocation = new BMapGL.Geolocation();
        allMapGeolocation.getCurrentPosition(function (result) {
            if (allMapGeolocation.getStatus() == BMAP_STATUS_SUCCESS) {
                map.centerAndZoom(result.point, 19);
                //获取地址信息
                const allMapGeo = new BMapGL.Geocoder();
                allMapGeo.getLocation(result.point, function (result) {
                    fn.minMarker(result.point);
                    //加载点
                    fn.loadPoi(JSON.stringify({province:result.addressComponents.province,city:result.addressComponents.city,county:result.addressComponents.district}));
                    //条件
                    $("#area_input").val(result.addressComponents.province+'-'+result.addressComponents.city+'-'+result.addressComponents.district);
                    $("#province").val(result.addressComponents.province);
                    $("#city").val(result.addressComponents.city);
                    $("#county").val(result.addressComponents.district);
                });
            } else {
                weui.alert('浏览器定位失败！[' + allMapGeolocation.getStatus() + ']');
                allMap.centerAndZoom('河北省石家庄', 12);
            }
        });
    }
    ,mapInit:function (){
        //选点初始化
        $("#buy_num").html(0);
        terminalMap.clear();
        map = new BMapGL.Map('all-map', {
            enableDblclickZoom: false,
            displayOptions: {
                building: false
            }
        });
        map.enableScrollWheelZoom(true);
    }
    ,getSearchData:function (){
        const obj = getFormObj("search_form");
        obj['adsTypeId'] = $("#adsType").val();
        return JSON.stringify(obj);
    }
    ,search:function (){
        $('#js_wrap_btn').on('click', function() {
            //条件,
            weui.form.validate('#search_form', function(error) {
                if (!error) {
                    $('.js_close').click();
                    fn.mapInit();
                    fn.loadPoi(fn.getSearchData());
                }
            });
        });
        $('.js_close').on('click', function() {
            const $jsDialogWrap = $(this).parents('.js_dialog_wrap');
            $jsDialogWrap.attr('aria-hidden','true').attr('aria-modal','false').removeAttr('tabindex');
            $jsDialogWrap.fadeOut(300);
            $jsDialogWrap.find('.js_dialog').removeClass('weui-half-screen-dialog_show');
            setTimeout(function(){
                $('#' + $jsDialogWrap.attr('ref')).trigger('focus');
            }, 300);
        });
        $('#searchBar').on('click', function() {
            const $dialogWrap2 = $('#dialogWrap2');
            const $dialog2 = $('#js_dialog_2');
            const wrapBtn = document.getElementById('js_wrap_btn');
            const wrapPage = document.getElementById('js_wrap_wrp');
            const wrapArea = document.getElementById('js_wrap_btn_area');
            $dialogWrap2.fadeIn(200);
            $dialog2.addClass('weui-half-screen-dialog_show');
            wrapPage.style.visibility = 'hidden';
            setTimeout(function(){
                if(wrapBtn.offsetHeight > 48){
                    wrapPage.classList.add('weui-bottom-fixed-opr-page_btn-wrap');
                }
                wrapPage.style.visibility = 'visible';
            },100);
            setTimeout(function(){
                $dialogWrap2.attr('aria-hidden','false');
                $dialogWrap2.attr('aria-modal','true');
                $dialogWrap2.attr('tabindex','0');
                $dialogWrap2.trigger('focus');
            },200)
        });
    }
    ,launch:function (){
        if(terminalMap.size<=0){
            weui.topTips('请选择要投放的点位！', 3000);
            return;
        }
        weui.form.validate('#order_info', function(error) {
            if(!error) {
                let pois = "";
                const obj = getFormObj("order_info");
                terminalMap.forEach(function(key){
                    pois = pois+key+","
                })
                obj['poiId'] = pois.substr(0,pois.lastIndexOf(","));
                Ajax('../yitou/order/launch_selection.json','post',JSON.stringify(obj),'投放中',function (result){
                    if(result.success){
                        location.href = './launch_result.html';
                    }else{
                        weui.topTips('错误码：'+result.code+","+result.message, 3000);
                    }
                });
            }
        });
    }
    ,load:function (){
        fn.mapDW();
        fn.areaInit();
        fn.dateInit();
        fn.adTypeInit();
        fn.industryInit();
        fn.search();
        $('#tf_btn').on('click', function() {
            fn.launch();
        });
    }
}
function addBuy(point,title,id) {
    const marker = new BMapGL.Marker(point);
    marker.addEventListener("click", function () {
        fn.delMarker(id);
        addHotelMarker(point,title,id);
        buyNumber(-1,id);
    });
    const label = new BMapGL.Label(title, {offset: new BMapGL.Size(20, -10)});
    var myIcon = new BMapGL.Icon("../../views/yitou/images/xuanzhong.png", new BMapGL.Size(25, 25), {
        anchor: new BMapGL.Size(10, 25),
        imageOffset: new BMapGL.Size(0, 0 - 0 * 25)
    });
    marker.id = id;
    marker.setLabel(label);
    marker.setIcon(myIcon);
    map.addOverlay(marker);
}
function addHotelMarker(point,title,id) {
    const marker = new BMapGL.Marker(point);
    marker.addEventListener("mouseover", function () {
        marker.setTop(true);
    });
    marker.addEventListener("mouseout", function () {
        marker.setTop(false);
    });
    marker.addEventListener("click", function () {
        //如果,广告类型没有选，该点位可能不能投放，所以给与提示，要先选择要投放的类型
        if($('#adsType').val()){
            fn.delMarker(id);
            addBuy(point,title,id);
            buyNumber(1,id);
        }else{
            weui.topTips('请先选择投放形式，已确定该点位是否可投！并查看价格！', 3000);
        }
    });
    const label = new BMapGL.Label(title, {offset: new BMapGL.Size(20, -10)});
    label.addEventListener("mouseover", function () {
        marker.setTop(true);
    });
    label.addEventListener("mouseout", function () {
        marker.setTop(false);
    });
    label.addEventListener("click", function () {

    });
    var myIcon = new BMapGL.Icon("../../views/yitou/images/user.png", new BMapGL.Size(25, 25), {
        anchor: new BMapGL.Size(10, 25),
        imageOffset: new BMapGL.Size(0, 0 - 0 * 25)   // 设置图片偏移
    });
    marker.id = id;
    marker.setLabel(label);
    marker.setIcon(myIcon);
    map.addOverlay(marker);
}
function buyNumber(val,poi){
    var num = parseInt($("#buy_num").html());
    $("#buy_num").html(num+val);
    if(val>0){
        terminalMap.set(poi,poi);
    }else{
        terminalMap.delete(poi)
    }
}
fn.load();