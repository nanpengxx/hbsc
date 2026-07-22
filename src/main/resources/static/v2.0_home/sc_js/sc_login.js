$(function(){
    $('#login-captcha').attr('src', config.base + 'views/admin/captcha.jpg?t=' + (new Date).getTime());
});
layui.config({
    base: config.base + 'layui-admin/'
}).extend({
    index: 'lib/index'
}).use(['index', 'form'], function () {
    $('#login').on('click',function () {
        var username=$('#username').val();
        var password=$('#password').val();
        var captcha=$('#captcha').val();
        if(username==''){
            layer.msg('用户名不可为空', {offset: '15px', icon: 2});
            return ;
        }
        if(password==''){
            layer.msg('密码不可为空', {offset: '15px', icon: 2});
            return ;
        }
        if(captcha==''){
            layer.msg('验证码不可为空', {offset: '15px', icon: 2});
            return ;
        }
        var postData={"username":username,"password":password,"captcha":captcha};
        $.ajax({
            type: 'POST',
            url: config.base + 'admin/login.json',
            dataType: 'json',
            contentType: "application/json;charset=UTF-8",
            type: 'post',
            data: JSON.stringify(postData)
            ,success: function (data) {
                if (data.success) {
                    layer.msg('登入成功', {offset: '15px', icon: 1, time: 1000}, function () {
                        location.href = config.base + 'views/admin/index.html';
                    });
                } else {
                    $('#login-captcha').attr('src', config.base + 'views/admin/captcha.jpg?t=' + (new Date).getTime());
                    layer.msg(data.message, {offset: '15px', icon: 2});
                    layer.close(load);
                }
            }
        });
    });
});