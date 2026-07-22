// JavaScript Document

window.onload = function(){

    //鎺у埗banner涓棿鍧楀眳涓�
    (function(){
        var main_width = document.body.offsetWidth;
        var box_div = document.getElementsByClassName('banner-box');
        var box_width = box_div[0].offsetWidth;
        var box_shu = (main_width/2)-(box_width/2);
        box_div[0].style.left = box_shu + 'px';
    })();

    //绗�4鍧楁帶鍒跺乏鍙抽珮搴�
    (function(){
        var lf = document.getElementsByClassName('c4-lf');
        var rg = document.getElementsByClassName('c4-rg');
        var lf_height = lf[0].offsetHeight;
        rg[0].style.height = lf_height + 'px';
    })();

};