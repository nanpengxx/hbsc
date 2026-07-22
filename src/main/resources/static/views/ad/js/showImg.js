function showImg(src, title) {
    const img = new Image();
    img.src = src;
    const winHeight = layui.$(window).height() - 100;
    const imgHeight = img.height;
    layer.open({
        type: 1,
        offset: 'auto',
        area: ['100', ((imgHeight > winHeight) ? winHeight : imgHeight) + 'px'],
        shadeClose: true,
        scrollbar: false,
        title: title,
        content: '<div style="height:100%;text-align: center;"><img src="' + img.src + '" height="100%"></div>'
    });
}