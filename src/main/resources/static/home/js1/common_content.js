function init(index) {
    $.ajax({
        type: 'GET',
        url: '../cms/module/list.json?index=' + index + '&status=1',
        data: {id: 1},
        success: function (data) {
            const side = [];
            $.each(data.data, function (i, val) {
                side.push('<li class="help_detail_content_left_list" data-catalog-id="478">');
                side.push('<div class="open" data-open="1">');
                side.push('<i></i>')
                side.push('<span class="help_detail_content_left_list_title">' + val.name + '</span>')
                side.push('</div>')
                side.push('<div>');
                $.each(val.children, function (j, val2) {
                    if (val2.children.length == 0) {
                        side.push('<span class="help_go" data-catalog-id="1546" onclick="detail(' + val2.id + ')">' + val2.name + '</span>')
                    } else {
                        side.push('<div>')
                        side.push('<ul>')
                        side.push('<li class="help_detail_content_left_list help_detail_third open" data-catalog-id="552">')
                        side.push('<div class="open" data-open="1"><i></i><span class="help_detail_content_left_list_title">' + val2.name + '</span></div>')
                        side.push('<div>')
                        $.each(val2.children, function (j1, val3) {
                            side.push('<span class="help_go" data-catalog-id="1546" onclick="detail(' + val3.id + ')">' + val3.name + '</span>')
                        });
                        side.push('</div>')
                        side.push('</li>')
                        side.push('</ul>')
                        side.push('<div>')
                    }
                });
                side.push('</div>');
                side.push('</li>')
                $('#left-list').html(side.join(''));
            });
        }
    });
}

function detail(id) {
    $('.help_content_main').empty();
    $.ajax({
        type: 'GET',
        url: '../cms/queryByModuleId.json',
        data: {moduleId: id},
        success: function (data) {
            if (data.data == null) {
                $('.help_content_main').append('<p> <h1> <span style="color:#000000;">内容正在建设中，请耐心等待!</span> </h1> <strong></strong> </p>');
            }
            if (data.data.content != null) {
                $('.help_content_main').append(data.data.content);
            }
        }
    });
}

function initDefault(index) {
    $.ajax({
        type: 'GET',
        url: '../cms/module/getFirstId.json?index=' + index,
        success: function (data) {
            detail(data.data);
        }
    });
}