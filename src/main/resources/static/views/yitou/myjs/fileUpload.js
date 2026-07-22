var fn = {
    upload:function (){
        weui.form.validate('#material-form', function(error) {
            if(!error) {
                var data = new FormData(document.getElementById("material-form"));
                fileAjax('../transaction/material/save.json',data,'上传中',function (result){
                    if(result.success){
                        weui.toast('上传成功', {
                            duration: 3000,
                            callback: function(){ window.location=document.referrer;}
                        });
                    }else{
                        weui.topTips('错误码：'+result.code+","+result.message, 3000);
                    }
                });
            }
        });
    },
    fileChange:function(file,img,vido){
        document.getElementById(file).onchange=function(){
            //1 创建文件读取对象
            var reader=new FileReader();
            //文件存储在file表单元素的files属性中，它是一个数组
            //没有返回值，但是读取完毕后，将读取结果存储在对象的result中
            var fil=document.getElementById(file).files[0];
            $('#fileName').html('已选择 '+fil.name)
            reader.readAsDataURL(fil);
            //当读取成功后触发
            reader.onload=function(){
                if((fil.type).indexOf("image/")==-1){
                    document.getElementById(vido).src=reader.result;
                    document.getElementById(img).src='';
                    document.getElementById(img).style.display="none";
                    document.getElementById(vido).style.display="";
                    if (isiOS){
                        $('#'+vido)[0].play();
                    }else {
                        $('#'+vido)[0].play();
                    }
                }else{
                    document.getElementById(vido).src='';
                    document.getElementById(img).src=reader.result;
                    document.getElementById(img).style.display="";
                    document.getElementById(vido).style.display="none";
                }
            };
            $("#title").css('display','none');
            $("#views").css('display','');
        };
    }
}
fn.fileChange('file','image','video');