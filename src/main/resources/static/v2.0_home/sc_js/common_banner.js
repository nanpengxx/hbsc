/**
 * 加载banner
 * @param index
 */
function load_banner(index) {
    $.ajax({
        type: 'GET',
        url: '/cms/v2/model/getByOrderId.json?type=1&orderId=' + index,
        success: function (data) {
            if (data.success == true) {
                if (data.data.length > 0) {
                    console.info(data.data[0].bannerUrl);
                    $('#banner_img').attr('src', data.data[0].bannerUrl);
                } else {
                    //没有配置banner图片是，用默认图片
                    if (index == 0) {
                        $('#banner_img').attr('src', '/v2.0_home/images/banner.png');
                    }
                    if (index == 1) {
                        $('#banner_img').attr('src', '/v2.0_home/images/resource_banner.png');
                    }
                    if (index == 2) {
                        $('#banner_img').attr('src', '/v2.0_home/images/audit_banner.png');
                    }
                    if (index == 3) {
                        $('#banner_img').attr('src', '/v2.0_home/images/put_in_banner.png');
                    }
                    if (index == 4) {
                        $('#banner_img').attr('src', '/v2.0_home/images/finance_banner.png');
                    }
                    if (index == 5) {
                        $('#banner_img').attr('src', '/v2.0_home/images/policy_banner.png');
                    }
                }
            }
        }
    });
}

//加载底部导航
function load_footer_navigation(indexActive) {
    $.ajax({
        type: 'GET',
        url: '/cms/v2/module/tree/list.json?type=1',
        success: function (data) {
            $('#footer_navigation').empty();
            $('#header_nav').empty();
            $('#phone_nav').empty();
            if (data.success == true) {
                var footerNavHtml = '';
                loadHeaderNav(data, indexActive);
                for (i = 1; i < data.data.length; i++) {
                    if (data.data[i].status == 1) {
                        footerNavHtml += '<li>'
                        footerNavHtml += '  <a href="' + data.data[i].linkUrl + '">' + data.data[i].name + '</a>';
                        footerNavHtml += '<ol>';
                        for (j = 0; j < data.data[i].children.length; j++) {
                            footerNavHtml += ' <li><a href="' + data.data[i].children[j].linkUrl + '">' + data.data[i].children[j].name + '</a></li>';
                        }
                        footerNavHtml += '</ol>';
                        footerNavHtml += '</li>'
                    }
                }
                $('#footer_navigation').append(footerNavHtml);
            }
        }
    });
}

function loadHeaderNav(data, indexActive) {
    var headerHtml = '';
    var phoneHtml = '';
    for (i = 0; i < data.data.length; i++) {
        if (i == indexActive) {
            if (data.data[i].status == 1) {
                headerHtml += '<li class="active"><a href="' + data.data[i].linkUrl + '">' + data.data[i].name + '</a></li>';
            }
        } else {
            if (data.data[i].status == 1) {
                headerHtml += ' <li><a href="' + data.data[i].linkUrl + '">' + data.data[i].name + '</a></li>';
            }
        }
        if (data.data[i].status == 1) {
            phoneHtml += ' <li><a href="' + data.data[i].linkUrl + '">' + data.data[i].name + '</a></li>';
        }
    }
    $('#header_nav').append(headerHtml);
    $('#phone_nav').append(phoneHtml);
}


function load_footer(){
    var html='<div class="footer" >\n' +
        '        <ul id="footer_navigation">\n' +
        '        </ul>\n' +
        '        <div class="footer_right">\n' +
        '            <a href="index.html"><img src="/v2.0_home/images/footer_logo.png" alt=""></a>\n' +
        '            <div class="ewmBox">\n' +
        '                <div>\n' +
        '                    <p>关注创视云公众号</p>\n' +
        '                    <img src="/v2.0_home/images/sc_quanlianping.jpg" alt="">\n' +
        '                </div>\n' +
        '                <div>\n' +
        '                    <p>关注创视云公众号</p>\n' +
        '                    <img src="/v2.0_home/images/sc_ewm.png"  alt="">\n' +
        '                </div>\n' +
        '            </div>\n' +
        '        </div>\n' +
        '        <div class="copyright">\n' +
        '            <p>公司邮箱:sckj@ifacebox.com</p>\n' +
        '            <p>联系电话:15097379360</p>\n' +
        '            <p>公司地址：北京市朝阳区东三环南路1号院2号-佳龙大厦11层\n' +
        '                <span>© 2021 北京三川创视科技有限公司 版权所有</span>\n' +
        '        </div>\n' +
        '    </div>\n' +
        '    <div class="phone_footer footer_right">\n' +
        '        <a href="index.html"><img src="/v2.0_home/images/footer_logo.png" alt=""></a>\n' +
        '        <div class="copyright">\n' +
        '            <p>公司邮箱:sckj@ifacebox.com</p>\n' +
        '            <p>联系电话:15097379360</p>\n' +
        '            <p>公司地址：北京市朝阳区东三环南路1号院2号-佳龙大厦11层</p>\n' +
        '            <div class="ewmBox">\n' +
        '                <div>\n' +
        '                    <p>关注创视云公众号</p>\n' +
        '                    <img src="/v2.0_home/images/sc_quanlianping.jpg" alt="">\n' +
        '                </div>\n' +
        '                <div>\n' +
        '                    <p>关注创视云公众号</p>\n' +
        '                    <img src="/v2.0_home/images/sc_ewm.png"  alt="">\n' +
        '                </div>\n' +
        '            </div>\n' +
        '            <span class="f-content2">© 2021 北京三川创视科技有限公司  版权所有</span>\n' +
        '        </div>\n' +
        '    </div>';
    $('#footer').append(html);
}