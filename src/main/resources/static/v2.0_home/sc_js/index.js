function loadTitle() {
    $.ajax({
        type: 'GET',
        url: '/cms/v2/module/list2.json?type=1&moduleId=' + 0,
        dataType: 'json',
        success: function (data) {
            $('#marketing').empty();
            $('#phone_marketing').empty();
            if (data.success == true) {
                loadPhoneMarketing(data);
                if (data.data != null) {
                    //全时全景
                    loadAllScreen(data);
                    //推广效果
                    effect(data);
                    //销售目标
                    loadSellTarget(data);
                    $(".index_nav li").hover(function () {
                        let i = $(this).index()
                        $(this).addClass("active").siblings().removeClass("active")
                    });

                    var mySwiper = new Swiper('.swiper-container', {
                        slidesPerView: 'auto',
                        centeredSlides: true, //centeredSlides---默认false第一块居左，设置为true后居中
                        paginationClickable: true,
                        spaceBetween: 50,
                        loop: true,
                        speed: 2000,
                        autoplay: {
                            delay: 1,
                            stopOnLastSlide: false,
                            disableOnInteraction: true,
                        },
                        freeMode: true,
                    })
                }
            }
        },
    });
}

//全时全景覆盖
function loadAllScreen(data) {
    if (data.data.length > 0) {
        $('#index_nav').empty();
        var navHtml = '';
        for (j = 0; j < data.data[0].children.length; j++) {
            navHtml += ' <li>';
            navHtml += '<img src="' + data.data[0].children[j].url + '" alt="" class="index_nav_icon">'
            navHtml += '<span>' + data.data[0].children[j].name + '</span><span>' + data.data[0].children[j].subTitle + '</span>';
            navHtml += '<img src="' + data.data[0].children[j].activeUrl + '" alt="" class="index_nav_img">';
            navHtml += '</li>';
        }
        $('#index_nav').append(navHtml);
    }
}

//销售目标
function loadSellTarget(data) {
    if (data.data.length >= 1 && data.data[1].children.length >= 7) {
        var marketHtml = '';
        for (k = 0; k < data.data[1].children.length; k++) {
            if (k == 0) {
                marketHtml += createMarketHtml(data, k);
            }
            if (k == 1 || k == 2 || k == 3) {
                if (k == 1) {
                    marketHtml += '<div>';
                }
                marketHtml += createMarketHtml(data, k);
                if (k == 3) {
                    marketHtml += '</div>'
                }
            }

            if (k == 4 || k == 5) {
                if (k == 4) {
                    marketHtml += '<div>';
                }
                marketHtml += createMarketHtml(data, k);
                if (k == 5) {
                    marketHtml += '</div>'
                }
            }
            if (k == 6 || k == 7) {
                if (k == 6) {
                    marketHtml += '<div>';
                }
                marketHtml += createMarketHtml(data, k);
                if (k == 7) {
                    marketHtml += '</div>'
                }
            }
        }
        $('#marketing').append(marketHtml);
    }

}

function createMarketHtml(data, k) {
    if (data.data[1].children[k] != null) {
        var marketHtml = '';
        marketHtml += ' <div class="marketing_item">';
        marketHtml += '  <img src="' + data.data[1].children[k].activeUrl + '" alt="">';
        marketHtml += '  <div class="marketing_bottom">';
        marketHtml += ' <img src="' + data.data[1].children[k].url + '" alt=""> ' + data.data[1].children[k].name + '';
        marketHtml += '</div>';
        marketHtml += '</div>';
        return marketHtml;
    }
}

//推广效果
function effect(data) {
    if (data.data.length >= 2 && data.data[2].modelInfoList.length >= 1) {
        $('#effect1').empty();
        $('#effect2').empty();
        var effect1 = '';
        var effect2 = '';
        for (m = 0; m < data.data[2].modelInfoList.length; m++) {
            if (m <= 6) {
                effect1 += '<div class="swiper-slide">';
                effect1 += ' <img src="' + data.data[2].modelInfoList[m].bannerUrl + '" alt="">';
                effect1 += '</div>';
            } else {
                effect2 += '<div class="swiper-slide">';
                effect2 += ' <img src="' + data.data[2].modelInfoList[m].bannerUrl + '" alt="">';
                effect2 += '</div>';
            }
        }
        $('#effect1').append(effect1);
        $('#effect2').append(effect2);
    }
}

function loadPhoneMarketing(data) {
    var phoneMarketHtml = '';
    for (k = 0; k < data.data[1].children.length; k++) {
        if (k % 2 == 0) {
            phoneMarketHtml += '<div>';
            phoneMarketHtml += '  <div class="marketing_item">';
            phoneMarketHtml += '  <img src="' + data.data[1].children[k].activeUrl + '" alt="">';
            phoneMarketHtml += '  <div class="marketing_bottom">';
            phoneMarketHtml += ' <img src="' + data.data[1].children[k].url + '" alt=""> ' + data.data[1].children[k].name + '';
            phoneMarketHtml += '</div>'
            phoneMarketHtml += '</div>'
        }
        if (k % 2 == 1) {
            phoneMarketHtml += '  <div class="marketing_item">';
            phoneMarketHtml += '  <img src="' + data.data[1].children[k].activeUrl + '" alt="">';
            phoneMarketHtml += '  <div class="marketing_bottom">';
            phoneMarketHtml += ' <img src="' + data.data[1].children[k].url + '" alt=""> ' + data.data[1].children[k].name + '';
            phoneMarketHtml += '</div>'
            phoneMarketHtml += '</div>'
            phoneMarketHtml += '</div>'
        }
    }
    $('#phone_marketing').append(phoneMarketHtml);
}

