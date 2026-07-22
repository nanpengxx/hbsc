window.onscroll = function () {
    //变量t是滚动条滚动时，距离顶部的距离
    var t = document.documentElement.scrollTop || document.body.scrollTop;
    var body_width = document.body.clientWidth;
    var i = window.location.pathname
    var scrollup = document.getElementById('policy_nav');
    //当滚动到距离顶部200px时，返回顶部的锚点显示
    if (i == "/sanchuan/audit.html") {
        if (body_width > 1366) {
            if (t >= 40) {
                $("#header").addClass("head")
                if (t >= 600 && t<=1000) {
                    $("#audit_nav").css({ "position": "fixed", "top": "100px" })
                    $(".audit_mainBox").css("margin-left", "265px")
                } else if ( t < 600||t> 1000) { //恢复正常
                    $("#audit_nav").css({ "position": "relative", "top": "0" })
                    $(".audit_mainBox").css("margin-left", "0")
                }
            }
        }else if (body_width <= 1366 && body_width>1000) {
            if (t >= 40) {
                $("#header").addClass("head")
                if (t >= 500 && t<=850) {
                    $("#audit_nav").css({ "position": "fixed", "top": "100px" })
                    $(".audit_mainBox").css("margin-left", "261px")
                } else if ( t < 500||t> 850) { //恢复正常
                    $("#audit_nav").css({ "position": "relative", "top": "0" })
                    $(".audit_mainBox").css("margin-left", "0")
                }
            }
        }

    } else if (i == "/sanchuan/policy.html") {
        console.log(t)
        if (body_width > 1366) {
            if (t >= 40) {
                $("#header").addClass("head")
                if (t > 380 && t <= 7100) {
                    scrollup.style.position = "fixed";
                    scrollup.style.top = "100px";
                    $(".policy_item_box").css("margin-left", "25%")
                } else if (t < 380 || t > 7100) { //恢复正常
                    scrollup.style.position = "relative";
                    scrollup.style.top = "0";
                    $(".policy_item_box").css("margin-left", "0%")
                }
            } else if (t < 40) {          //恢复正常
                $("#header").removeClass("head")
            }
        
        }else if (body_width <= 1366 && body_width>1000) {
            if (t >= 40) {
                $("#header").addClass("head")
                if (t >= 320 && t<=7800) {
                    $("#policy_nav").css({ "position": "fixed", "top": "100px" })
                    $(".policy_item_box").css("margin-left", "25%")
                } else if ( t < 320 || t> 7800) { //恢复正常
                    $("#policy_nav").css({ "position": "relative", "top": "0" })
                    $(".policy_item_box").css("margin-left", "0")
                }
            }
        }
    }else{
        if (t >= 40) {
            $("#header").addClass("head")
        }else{          //恢复正常
            $("#header").removeClass("head")
        }
    }
}



$(function () {
    $('.phone-button').click(function () {
        if ($(this).hasClass('cross')) {
            $(this).removeClass('cross');
        } else {
            $(this).addClass('cross');
            $('.pohone-nav').css('right', '0');
            $('body').css("right", '75%');
            $('.header').css("right", '75%');
            $('.pohone-mask').show();
        }
    });

    $('.pohone-mask').click(function () {
        $('.phone-button').removeClass('cross');
        $('.pohone-nav').css('right', '-75%');
        $('body').css("right", '0');
        $('.header').css("right", '0');
        $('.pohone-mask').hide();
    })

    $('.form input,.form textarea').focus(function () {
        $(this).addClass('ac').siblings().removeClass('ac')
    })
    $('.form input,.form textarea').blur(function () {
        $(this).removeClass('ac')
    })
})
if ($(window).width() > 1200) {
    $('.nav>li').hover(function () {
        $(this).find('ul').stop().slideToggle()
    })
}
