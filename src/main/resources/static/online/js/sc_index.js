function loadOnlineTitle() {
    $.ajax({
        type: 'GET',
        url: '/cms/v2/module/list2.json?type=2&moduleId=' + 1,
        dataType: 'json',
        success: function (data) {
            if (data.success == true) {
                //产品介绍
                scProduct(data);
                //平台优势
                platform(data);
                //合作伙伴
                partner(data);
            }
        }
    });
}

//产品介绍
function scProduct(data) {
    if (data.data.length >= 2 && data.data[1].children.length >= 2) {
        scProductTitle(data);
        $('#row').empty();
        var rowHtml = '';
        for (j = 0; j < data.data[0].children.length; j++) {
            rowHtml += '<div class="col-lg-3 col-md-6 col-xs-12 f-category">';
            rowHtml += ' <a href="javascript:void(0);">';
            rowHtml += ' <div class="my_img '+data.data[0].children[j].subTitle+' " style="text-align: center">';
            rowHtml += '<img src="'+data.data[0].children[j].url+'" style="width: 46px;margin:8px;">';
            rowHtml += ' </div>';
            rowHtml += '<h3>' + data.data[0].children[j].name + '</h3>';
            rowHtml += '</a>';
            rowHtml += '</div>';
        }
        $('#row').append(rowHtml);
    }
}msgSubmit

function scProductTitle(data) {
    $('#section-header').empty();
    $('#sc_product').empty();
    var sectionHeader = '';
    sectionHeader += '<h2 class="section-title">全链屏</h2>';
    sectionHeader += data.data[0].subTitle;
    $('#section-header').append(sectionHeader);
    $('#sc_product').append('<img src="' + data.data[0].url + '" width="100%">');
}

//平台优势
function platform(data) {
    if (data.data.length >= 2 && data.data[1].children.length >= 2) {
        //平台优势标题
        platformTitle(data);
        $('#row_platform').empty();
        var rowPlatform = '';
        for (j = 0; j < data.data[1].children.length; j++) {
            rowPlatform += '<div class="col-lg-4 col-md-4 col-sm-6 col-xs-12">';
            rowPlatform += '<div class="work-process">';
            rowPlatform += '<span class="process-icon">';
            rowPlatform += '<i class="lni-user"></i>';
            rowPlatform += '</span>';
            rowPlatform += '<h4>' + data.data[1].children[j].name + '</h4>';
            rowPlatform += data.data[1].children[j].subTitle;
            rowPlatform += '</div>';
            rowPlatform += '</div>';
        }
        $('#row_platform').append(rowPlatform);
    }
}
function platformTitle(data) {
    var platformAdvantages = '';
    platformAdvantages += ' <h2 class="section-title">平台优势</h2>';
    platformAdvantages += data.data[1].subTitle;
    $('#platform_advantages').append(platformAdvantages);
}

//合作伙伴模块
function partner(data) {
    if (data.data.length >= 2) {
        $('partner').empty();
        var partnerHtml = '';
        partnerHtml += '<h2 class="section-title">合作伙伴</h2>';
        partnerHtml += data.data[2].subTitle;
        $('#partner').append(partnerHtml);
        $('#partner_img').append('<img src="' + data.data[2].url + '" style="width: 100%">');
    }
}