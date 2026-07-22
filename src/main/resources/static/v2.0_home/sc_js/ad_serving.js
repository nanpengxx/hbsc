function loadTitle() {
    $.ajax({
        type: 'GET',
        url: '/cms/v2/module/list2.json?type=1&moduleId=' + 3,
        dataType: 'json',
        success: function (data) {
            $('#put_in_nav').empty();
            if (data.success == true) {
                if (data.data != null) {
                    //创建内容
                    createContentHtml(data);
                    $(".put_in_nav span").click(function () {
                        let i = $(this).index()
                        $(this).addClass("active").siblings().removeClass("active")
                        $(".put_in_box>div").eq(i).addClass("on").siblings().removeClass("on")
                    })
                    var bodyId = getQueryString("?");
                    for (var i = 0; i < $(".put_in_nav span").length; i++) {
                        if ($(".put_in_nav span").eq(i).attr("id") == bodyId) {
                            $(".put_in_nav span").eq(i).addClass("active").siblings().removeClass("active")
                            $(".put_in_box>div").eq(i).addClass("on").siblings().removeClass("on")
                        }
                    };
                }
            }
        },
    });
}

function createContentHtml(data){
    if(data.data.length>0){
        var html = '';
        var contentHtml = '';
        for (i = 0; i <data.data.length; i++) {
            if (i == 0) {
                html += ' <span id="' + (i + 1) + '" class="active">' + data.data[i].name + '</span>';
                contentHtml += '<div class="put_in on" >';
                if(data.data[i].cmsContentInfo!=null){
                    contentHtml += data.data[i].cmsContentInfo.content.substr(35, data.data[i].cmsContentInfo.content.length-13);
                }
                contentHtml += '</div>';
            } else {
                html += ' <span id="' + (i + 1) + '">' + data.data[i].name + '</span>';
                contentHtml += ' <div class="put_in">';
                if(data.data[i].cmsContentInfo!=null){
                    contentHtml += data.data[i].cmsContentInfo.content.substr(35, data.data[i].cmsContentInfo.content.length-13);
                }
                contentHtml += '</div>'
            }
        }
        $('#put_in_nav').append(html);
        $('#put_in_box').append(contentHtml);
    }

}