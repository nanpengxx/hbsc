
(function(){
    var btn = document.getElementsByClassName('sj-head')[0];
    var sj_nr = document.getElementsByClassName('sj-nr')[0];
    var main = document.getElementsByClassName('main')[0];
    btn.onclick = function(){
        var t = sj_nr.offsetWidth;
        if(sj_nr.style.right != 0 + 'px'){
            sj_nr.style.right = 0;
            main.style.left = -t + 'px';
        }else{
            sj_nr.style.right = (-t-10) + 'px';
            var t = sj_nr.offsetWidth;
            main.style.left = 0 ;
        };

    };
})();

(function(){
    function getChildren(obj){
        var objChild = [] ;
        var objs = obj.getElementsByTagName('*');
        for(var i=0,j=objs.length; i<j;++i){
            if(objs[i].nodeType != 1){alert(objs[i].nodeType);continue ;}
            var temp = objs[i].parentNode;
            if(temp.nodeType == 1){
                if(temp == obj){objChild[objChild.length] = objs[i] ;}
            }else if(temp.parentNode == obj){objChild[objChild.length] = objs[i];}
        }return objChild ;}

    var list_div = document.getElementsByClassName('sj-nr')[0].getElementsByTagName('ul')[0]; //涓€绾l
    var list_li = getChildren(list_div);   //涓€绾i
    var set = 1;  //榛樿鍏抽棴
    for(var i=0; i<list_li.length; i++){
        list_li[i].onclick=function(){
            if(this.getElementsByTagName('div')[0] != undefined){
                if(set==1){
                    set++;
                    this.getElementsByTagName('div')[0].style.display = 'block';
                }else{set=1;this.getElementsByTagName('div')[0].style.display = 'none';}
            }
        }
    }
})();

$(document).ready(function() {

    $(window).scroll(function(){

        $(window).scrollTop()>=100 ? $('.go-top').css('display' , 'block') : $('.go-top').css('display' , 'none');

    });
    $('.go-top').click(function(){
        var speed = 200;
        $('body,html').animate({scrollTop:0},speed);
        return false;
    });

});