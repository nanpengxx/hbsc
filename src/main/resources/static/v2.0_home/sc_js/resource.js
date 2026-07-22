function loadTitle() {
    $.ajax({
        type: 'GET',
        url: '/cms/v2/module/list2.json?type=1&moduleId=' + 1,
        dataType: 'json',
        async:false,
        success: function (data) {
            $('#audit_nav').empty();
            $('#on-line_main_box').empty();
            if (data.success == true) {
                if (data.data != null) {
                    //线上资源
                   loadOnlineData(data);
                    //线下
                    loadOfflineData(data);
                    //end
                }
            }
        },complete: function(XMLHttpRequest, textStatus) {

        }
    });
}

//线下资源
function loadOfflineData(data) {
    if (data.data.length >= 0 && data.data[0].children.length > 0) {
        var navHtml = '';
        var contentHtml = '';
        for (j = 0; j < data.data[0].children.length; j++) {
            if (j == 0) {
                navHtml += '<li class="active">';
                navHtml += '<a href="javascript:"><img class="block" src="' + data.data[0].children[j].url + '"><img class="none" src="' + data.data[0].children[j].activeUrl + '"><span>' + data.data[0].children[j].name + '</span></a>';
                navHtml += ' </li>';
                contentHtml += '<div class="on">';
                if (data.data[0].children[j].cmsContentInfo != null) {
                    contentHtml += data.data[0].children[j].cmsContentInfo.content.substr(35, data.data[0].children[j].cmsContentInfo.content.length - 13);
                }
                contentHtml += '</div>'
            } else {
                navHtml += '<li>';
                navHtml += '<a href="javascript:"><img class="block" src="' + data.data[0].children[j].url + '"><img class="none" src="' + data.data[0].children[j].activeUrl + '"><span>' + data.data[0].children[j].name + '</span></a>';
                navHtml += ' </li>';
                contentHtml += '<div>';
                if (data.data[0].children[j].cmsContentInfo != null) {
                    contentHtml += data.data[0].children[j].cmsContentInfo.content.substr(35, data.data[0].children[j].cmsContentInfo.content.length - 13);
                }
                contentHtml += '</div>'
            }
        }
        $('#offline_nav').append(navHtml);
        $('#offline_right').append(contentHtml);
    }

}

function loadOnlineData(data) {
    var onlineHtml = '';
    for (j = 0; j < data.data[1].children.length; j++) {
        if (j == 0) {
            onlineHtml += '<div class="on">';
            onlineHtml += createBannerHtml(j);
            if (data.data[1].children[j].modelInfoList != null) {
                for (k = 0; k < data.data[1].children[j].modelInfoList.length; k++) {
                    onlineHtml += createImg(data, j, k);
                }
            }
            onlineHtml += createOnlineContentHtml(data, j);
        }
        if (j == 1) {
            onlineHtml += '<div>';
            onlineHtml += createBannerHtml(j);
            if (data.data[1].children[j].modelInfoList != null) {
                for (k = 0; k < data.data[1].children[j].modelInfoList.length; k++) {
                    onlineHtml += createImg(data, j, k);
                }
            }
            onlineHtml += createOnlineContentHtml(data, j);
        }
        if (j == 2) {
            onlineHtml += '<div>';
            onlineHtml += createBannerHtml(j);
            if (data.data[1].children[j].modelInfoList != null) {
                for (k = 0; k < data.data[1].children[j].modelInfoList.length; k++) {
                    onlineHtml += createImg(data, j, k);
                }
            }
            onlineHtml += createOnlineContentHtml(data, j);
        }
        if (j == 3) {
            onlineHtml += '<div>';
            onlineHtml += createBannerHtml(j);
            if (data.data[1].children[j].modelInfoList != null) {
                {
                    for (k = 0; k < data.data[1].children[j].modelInfoList.length; k++) {
                        onlineHtml += createImg(data, j, k)
                    }
                }
                onlineHtml += createOnlineContentHtml(data, j);
            }
        }
    }
    console.info("===="+onlineHtml);
    $('#on-line_main_box').append(onlineHtml);
}


//创建公共头
function createBannerHtml(j) {
    var onlineHtml = '';
    onlineHtml += ' <div class="banner-box banner-box' + (j + 1) + '">';
    onlineHtml += ' <div class="swiper-container">';
    onlineHtml += '<div class="swiper-wrapper">';
    return onlineHtml;
}

//创建图片
function createImg(data, j, k) {
    var onlineHtml = '';
    onlineHtml += '<div class="swiper-slide">';
    onlineHtml += ' <a href="javascript:">';
    if (data.data[1].children[j].modelInfoList[k] != null) {
        onlineHtml += ' <img src="' + data.data[1].children[j].modelInfoList[k].bannerUrl + '">';
    }
    onlineHtml += '</a>'
    onlineHtml += '</div>'
    return onlineHtml;
}

//创建内容
function createOnlineContentHtml(data, j) {
    var onlineHtml = '';
    onlineHtml += '</div>';
    onlineHtml += '<div class="swiper-button-prev"></div>';
    onlineHtml += ' <div class="swiper-button-next"></div>';
    onlineHtml += ' </div>';
    onlineHtml += '</div>';
    onlineHtml += ' <div class="on-line_main">';
    if (data.data[1].children[j].cmsContentInfo != null) {
        onlineHtml += data.data[1].children[j].cmsContentInfo.content.substr(35, data.data[1].children[j].cmsContentInfo.content.length - 48);
    }
    onlineHtml += '</div>';
    onlineHtml += '</div>';
    return onlineHtml;
}
