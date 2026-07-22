function loadTitle() {
    $.ajax({
        type: 'GET',
        url: '/cms/v2/module/list2.json?type=1&moduleId=' + 2,
        dataType: 'json',
        success: function (data) {
            $('#audit_nav').empty();
            if (data.success == true) {
                if (data.data != null) {
                    //广告审核
                    createAuditHtml(data);
                    $(".audit_nav>li span").click(function () {
                        $(this).parent().toggleClass("active")
                    })
                    $(".audit_nav ol li").click(function () {
                        let i = $(this).index()
                        $(this).addClass("active").siblings().removeClass("active")
                        $(this).addClass("active").parent().parent().siblings().children().siblings().children().removeClass("active")
                    })
                    $(".phone .btn").click(function () {
                        $(".phone .shadow").toggleClass("on")
                        $(".audit_nav").toggleClass("active")
                    })
                    $(".audit_nav ol li").click(function () {
                        $(".phone .shadow").removeClass("on")
                        $(".audit_nav").removeClass("active")
                    })
                    $(".phone .shadow").click(function () {
                        $(this).removeClass("on")
                        $(".audit_nav").removeClass("active")
                    })


                    var bodyId = getQueryString("?")
                    for (var i = 0; i < $(".audit_nav ol a").length; i++) {
                        if ($(".audit_nav ol a").eq(i).attr("id") == bodyId) {
                            $(".audit_nav ol a").eq(i).parent().addClass("active").parent().parent().siblings().children().siblings().children().removeClass("active")
                            $(".audit_mainBox>div").eq(i).addClass("on")
                        }
                    }

                    $(".audit_nav ol a").click(function () {
                        let i = $(this).attr("id")
                        $(this).parent().addClass("active").parent().parent().siblings().children().siblings().children().removeClass("active")
                        $(this).parent().addClass("active").siblings().removeClass("active")
                        $(".audit_mainBox>div").eq(i - 1).addClass("on").siblings().removeClass("on")
                    })
                    if ($(".first ol li.active").length != 0) {
                        $(".first").addClass("active")

                    } else if ($(".second ol li.active").length != 0) {
                        $(".second").addClass("active")

                    } else if ($(".third ol li.active").length != 0) {
                        $(".third").addClass("active")

                    } else if ($(".fourth ol li.active").length != 0) {
                        $(".fourth").addClass("active")

                    } else if ($(".fifth ol li.active").length != 0) {
                        $(".fifth").addClass("active")

                    } else if ($(".sixth ol li.active").length != 0) {
                        $(".sixth").addClass("active")
                    }
                }
            }
        },
    });
}

function createAuditHtml(data) {
    if (data.data.length > 0) {
        var navHtml = '';
        var contentHtml = '';
        var idVal = 1;
        for (i = 0; i < data.data.length; i++) {
            navHtml += '<li class="' + parseClass((i + 1)) + '">';
            navHtml += '<span>' + data.data[i].name + '</span>';
            navHtml += '<ol>';
            for (j = 0; j < data.data[i].children.length; j++) {
                if (data.data[i].children[j].cmsContentInfo != null) {
                    navHtml += ' <li><a href="javascript:;" id="' + idVal + '"><em>' + data.data[i].children[j].name + '</em></a></li>';
                    contentHtml += '  <div class="audit_main" style="">';
                    if (data.data[i].children[j].cmsContentInfo.content.search("<pre>") != '-1') {
                        contentHtml += data.data[i].children[j].cmsContentInfo.content.substr(35, data.data[i].children[j].cmsContentInfo.content.length - 13);
                    } else {
                        contentHtml += data.data[i].children[j].cmsContentInfo.content.substr(35, data.data[i].children[j].cmsContentInfo.content.length - 13);
                    }
                    contentHtml += '</div>';
                    idVal++;
                }
            }
            navHtml += ' </ol>';
            navHtml += ' </li>';
        }
        $('#audit_nav').append(navHtml);
        $('#audit_mainBox').append(contentHtml);
    }

}


function parseClass(i) {
    if (i == 1) {
        return "first";
    }
    if (i == 2) {
        return "second";
    }
    if (i == 3) {
        return "third";
    }
    if (i == 4) {
        return "fourth";
    }
    if (i == 5) {
        return "fifth";
    }
    if (i == 6) {
        return "sixth";
    }
}
