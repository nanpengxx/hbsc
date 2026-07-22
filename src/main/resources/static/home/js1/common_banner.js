function initBanner() {
    $.ajax({
        type: 'GET',
        url: '../cms/banner/list.json?moduleType=1&status=1',
        success: function (data) {
            $('#bannerId').empty();
            const side = [];
            for (var i = 0; i < data.data.length; i++) {
                side.push('<div class="swiper-slide" data-swiper-slide-index="' + i + '"><img src="' + data.data[i].fileUrl + '"></div>');
            }
            $('#bannerId').append(side.join(''));
            var swiper = new Swiper('.swiper-container', {
                pagination: '.swiper-pagination',
                nextButton: '.swiper-button-next',
                prevButton: '.swiper-button-prev',
                slidesPerView: 1,
                paginationClickable: true,
                spaceBetween: 0,
                autoplay: 3000,
                loop: true
            });
        }
    });
    //$("#bannerId").load(location.href + "#bannerId");
}

function initCopyright() {
    $.ajax({
        type: 'GET',
        url: '../cms/queryPlatformProperties.json',
        success: function (data) {
            $('#copyright-id').append(data.data.copyright + '  <a style="color:#ffffff" href="https://beian.miit.gov.cn/">京ICP备19025875号-2</a>');
        }
    });
}