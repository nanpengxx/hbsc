function loadTitle() {
    $.ajax({
        type: 'GET',
        url: '/cms/v2/module/list2.json?type=1&moduleId=' + 5,
        dataType: 'json',
        success: function (data) {
            $('#policy_nav_pc').empty();
            $('#policy_nav_phone').empty();
            $('#policy_item_box').empty();
            if (data.success == true) {
                if (data.data != null) {
                    var navPcHtml = '';
                    var navPhoneHtml='';
                    var contentHtml = '';
                    for (i = 0; i < data.data[0].children.length; i++) {
                        if (i == 0) {
                            // navPcHtml += ' <span id="' + (i + 1) + '" class="active">' + data.data[i].name + '</span>';
                            navPcHtml+=' <a href="#'+(i+1)+'">';
                            navPcHtml+='<li class="active">'+data.data[0].children[i].name+'</li>';
                            navPcHtml+='</a>'
                            navPhoneHtml+=' <li class="active">'+data.data[0].children[i].name+'</li>';
                            contentHtml+='   <div class="policy_item on" id="'+(i+1)+'">';
                            contentHtml+=data.data[0].children[i].cmsContentInfo.content.substr(35, data.data[0].children[i].cmsContentInfo.content.length - 13);
                            contentHtml+='</div>'
                        } else {
                            navPcHtml+=' <a href="#'+(i+1)+'">';
                            navPcHtml+='<li>'+data.data[0].children[i].name+'</li>';
                            navPcHtml+='</a>'
                            navPhoneHtml+=' <li>'+data.data[0].children[i].name+'</li>';
                            contentHtml+='   <div class="policy_item" id="'+(i+1)+'">';
                            contentHtml+=data.data[0].children[i].cmsContentInfo.content.substr(35, data.data[0].children[i].cmsContentInfo.content.length - 13);
                            contentHtml+='</div>'
                        }
                    }
                    $('#policy_nav_pc').append(navPcHtml);
                    $('#policy_nav_phone').append(navPhoneHtml);
                    $('#policy_item_box').append(contentHtml);
                    $(".policy_nav .pc li").click(function () {
                        let i = $(this).parent().index()
                        $(this).addClass("active").parent().siblings().children().removeClass("active")
                        $(".policy_item_box>div").eq(i).addClass("on").siblings().removeClass("on")
                    })
                    $(".policy_nav .phone li").click(function () {
                        let i = $(this).index()
                        $(this).addClass("active").siblings().removeClass("active")
                        $(".policy_item_box>div").eq(i).addClass("on").siblings().removeClass("on")
                    })
                }
            }
        },
    });
}
