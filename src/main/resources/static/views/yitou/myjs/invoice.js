var data = [
    {
        label: '个人',
        value: '个人'
    }
    ,{
        label: '企业',
        value: '企业'
    }
]
$('#billType').on('click', function() {
    weui.picker(data, {
        defaultValue: ['个人'],
        onConfirm: function(result) {
            $('#billType').val(result[0].label);
        }
    });
});

var fn={
    load:function (){
        $('#bt_update').on('click', function () {
            fn.update();
        });
        Ajax("../../admin/finance/queryByUserId.json",'get',{},'加载中',function(result){
            if(result.data){
                $('#id').val(result.data.id);
                $('#id2').val(result.data.id);
                $('#billType').val(result.data.billType);
                $('#billNo').val(result.data.billNo);
                $('#billRate').val(result.data.billRate);
                $('#billBankName').val(result.data.billBankName);
                $('#billBankNo').val(result.data.billBankNo);
                $('#company').val(result.data.company);
                $('#companyAddr').val(result.data.companyAddr);
                $('#companyTelephone').val(result.data.companyTelephone);
                $('#contact').val(result.data.contact);
                $('#telephone').val(result.data.telephone);
                $('#postalCode').val(result.data.postalCode);
                $('#postalAddr').val(result.data.postalAddr);
            }
        })
    }
    ,update(){
        weui.form.validate('#invoice_form', function(error) {
            if(!error) {
                Ajax('../../admin/finance/saveBill.json','post',getFormData("invoice_form"),'更新中',function (result){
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
        weui.form.validate('#postal_form', function(error) {
            if(!error) {
                Ajax('../../admin/finance/savePostal.json','post',getFormData("postal_form"),'更新中',function (result){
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