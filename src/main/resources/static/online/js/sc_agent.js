function loadOnlineTitle() {
    $.ajax({
        type: 'GET',
        url: '/cms/v2/module/list2.json?type=2&moduleId=' + 2,
        dataType: 'json',
        success: function (data) {
            if (data.success == true) {
                rowSection(data);
                rowFactor(data);
                process(data);
            }
        }
    });
}

//为甚么与我们合作模块
function rowSection(data) {
    if (data.data.length >= 1 && data.data[0].children.length >= 3) {
        var a1Html = '';
        var a2Html = '';
        var a3Html = '';
        var a4Html = '';
        $('#a1_section_div').empty();
        for (j = 0; j < data.data[0].children.length; j++) {
            if (j == 0) {
                a1Html += '<h2>' + data.data[0].children[j].name + '</h2>';
                if (data.data[0].children[j].cmsContentInfo != null) {
                    a1Html += data.data[0].children[j].cmsContentInfo.content.substr(35, data.data[0].children[j].cmsContentInfo.content.length - 13);
                }

            }
            if (j == 1) {
                a2Html += '<h2>' + data.data[0].children[j].name + '</h2>';
                if (data.data[0].children[j].cmsContentInfo != null) {
                    a2Html += data.data[0].children[j].cmsContentInfo.content.substr(35, data.data[0].children[j].cmsContentInfo.content.length - 13);
                }
            }
            if (j == 2) {
                a3Html += '<h2>' + data.data[0].children[j].name + '</h2>';
                if (data.data[0].children[j].cmsContentInfo != null) {
                    a3Html += data.data[0].children[j].cmsContentInfo.content.substr(35, data.data[0].children[j].cmsContentInfo.content.length - 13);
                }

            }
            if (j == 3) {
                a4Html += '<h2>' + data.data[0].children[j].name + '</h2>';
                if (data.data[0].children[j].cmsContentInfo != null) {
                    a4Html += data.data[0].children[j].cmsContentInfo.content.substr(35, data.data[0].children[j].cmsContentInfo.content.length - 13);
                }

            }
        }
        $('#a1_section_div').append(a1Html);
        $('#a2_section_div').append(a2Html);
        $('#a3_section_div').append(a3Html);
        $('#a4_section_div').append(a4Html);
    }
}

//携手共赢模块
function rowFactor(data) {
    if (data.data.length >= 1 && data.data[1].children.length > 1) {
        var rowFactorHtml = '';
        for (j = 0; j < data.data[1].children.length; j++) {
            //第一个和最后一个宽度为3，其余为2
            if (j == 0 || j == data.data[1].children.length - 1) {
                rowFactorHtml += ' <div class="col-lg-3 col-md-6 col-xs-12 f-category">';
                rowFactorHtml += rowFactorCommonHtml(data,j);
            } else {
                rowFactorHtml += ' <div class="col-lg-2 col-md-6 col-xs-12 f-category">';
                rowFactorHtml += rowFactorCommonHtml(data,j);
            }
        }
        $('#rowFactor').append(rowFactorHtml);
    }
}

//携手共赢相同内容
function rowFactorCommonHtml(data,j) {
    var rowFactorHtml = '';
    rowFactorHtml += '<a href="javascript:void(0);">';
    rowFactorHtml += '<div class="my_img  bg-color-'+(j+1)+' ">';
    rowFactorHtml += '<img src="'+ data.data[1].children[j].url+'" style="width: 46px;margin:8px;">';
    rowFactorHtml += ' </div>';
    rowFactorHtml += ' <h3>' + data.data[1].children[j].name + '</h3>';
    rowFactorHtml += data.data[1].children[j].subTitle;
    rowFactorHtml += '</a>';
    rowFactorHtml += '</div>';
    return rowFactorHtml;
}

//合作流程
function process(data) {
    if (data.data.length >= 2) {
        $('#process').empty();
        $('#process').append('<img src="' + data.data[2].url + '" style="width:100%;">');
    }
}