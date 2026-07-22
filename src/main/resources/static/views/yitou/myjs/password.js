$('#bt_update').on('click', function () {
    weui.form.validate('#update_form', function(error) {
        if(!error) {
            Ajax('../../admin/user/password.json','post',getFormData("update_form"),'更新中',function (result){
                if(result.success){
                    weui.toast('更新成功', {
                        duration: 3000,
                        callback: function(){
                            logout();
                        }
                    });
                }else{
                    weui.topTips('错误码：'+result.code+","+result.message, 3000);
                }
            });
        }
    });
});