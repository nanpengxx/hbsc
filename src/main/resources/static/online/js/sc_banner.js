function load_online_banner(index) {
    $.ajax({
        type: 'GET',
        url: '/cms/v2/model/getByOrderId.json?type=2&orderId=' + index,
        success: function (data) {
            if (data.success == true) {
                $('#listbox').empty();
                var html='';
                if (data.data.length>0) {
                    console.info(data.data[0].bannerUrl);
                    for(i=0;i<data.data.length;i++){
                        if(i==0){
                            html+=' <div class="carousel-item active banner">';
                            html+='<img src="'+data.data[i].bannerUrl+'" class="img-fluid" width="100%">';
                            html+='</div>';
                        }else{
                            html+=' <div class="carousel-item  banner">';
                            html+='<img src="'+data.data[i].bannerUrl+'" class="img-fluid" width="100%">';
                            html+='</div>';
                        }
                    }
                }
                $('#listbox').append(html);
            }
        }
    });
}