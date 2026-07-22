var fn={
    load:function (){
        $('#bt_update').on('click', function () {
            fn.update();
        });
        Ajax("../../admin/finance/queryByUserId.json",'get',{},'加载中',function(result){
            if(result.data){
                $('#id').val(result.data.id);
                $('#bankNameId').val(result.data.bankName);
                $('#bankNoId').val(result.data.bankNo);
                $('#financeCompanyId').val(result.data.financeCompany);
            }
        })
    }
    ,update(){
        weui.form.validate('#table_form', function(error) {
            if(!error) {
                Ajax('../../admin/finance/saveFinance.json','post',getFormData("table_form"),'更新中',function (result){
                    if(result.success){
                        weui.toast('更新成功', {
                            duration: 3000
                        });
                    }else{
                        weui.topTips('错误码：'+result.code+","+result.message, 3000);
                    }
                });
            }
        });
    }
}
fn.load();