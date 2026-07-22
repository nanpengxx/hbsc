function loadTitle() {
    $.ajax({
        type: 'GET',
        url: '/cms/v2/module/list2.json?type=1&moduleId=' + 4,
        dataType: 'json',
        success: function (data) {
            $('#finance_nav').empty();
            if (data.success == true) {
                if (data.data != null) {
                    //加载财务内容
                    financeContent(data);
                    $(".finance_nav span").click(function () {
                        let i = $(this).index();
                        $(this).addClass("active").siblings().removeClass("active")
                        $(".box>div").eq(i).addClass("on").siblings().removeClass("on")
                    })
                    $(".earnest_nav span").click(function () {
                        let i = $(this).index();
                        $(this).addClass("active").siblings().removeClass("active")
                        $(".financeBox1 .finance_main").eq(i).addClass("on").siblings().removeClass("on")
                    });
                    var bodyId = getQueryString("?")
                    for (var i = 0; i < $(".finance_nav span").length; i++) {
                        if ($(".finance_nav span").eq(i).attr("id") == bodyId) {
                            $(".finance_nav span").eq(i).addClass("active").siblings().removeClass("active")
                            $(".box>div").eq(i).addClass("on").siblings().removeClass("on")
                        }
                    }
                }
            }
        },
    });
}

//财务内容
function financeContent(data) {
    if (data.data.length >= 0) {
        var html = '';
        var contentHtml = '';
        for (i = 0; i < data.data.length; i++) {
            if (i == 0) {
                html += ' <span id="' + (i + 1) + '" class="active">' + data.data[i].name + '</span>';
                contentHtml += '<div class="financeBox on">';
                if (data.data[i].cmsContentInfo != null) {
                    contentHtml += data.data[i].cmsContentInfo.content.substr(35, data.data[i].cmsContentInfo.content.length - 13);
                }
                contentHtml += '</div>';
            } else {
                html += ' <span id="' + (i + 1) + '">' + data.data[i].name + '</span>';
                if(i==2){
                    contentHtml += '<div class="financeBox financeBox1">';
                }else{
                    contentHtml += '<div class="financeBox">';
                }

                if (data.data[i].cmsContentInfo != null) {
                    contentHtml += data.data[i].cmsContentInfo.content.substr(35, data.data[i].cmsContentInfo.content.length - 13);
                }
                contentHtml += '</div>';
            }
        }
        $('#finance_nav').append(html);
        $('#box').append(contentHtml);
    }

}