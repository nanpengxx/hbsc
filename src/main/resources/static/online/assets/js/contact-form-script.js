var t2;
$("#contactForm").validator().on("submit", function (event) {
    if (event.isDefaultPrevented()) {
        formError();
        submitMSG(false, "请填写相关信息!");
    } else {
        event.preventDefault();
        submitForm();
    }
});

function submitForm() {
    var companyName = $("#companyName").val();
    var concatName = $("#concatName").val();
    var telephone = $("#telephone").val();
    var detail = $("#detail").val();
    var city = $('#city').val();
    var code = $('#code').val();
    var postData = {
        "company": companyName,
        "name": concatName,
        "telephone": telephone,
        "detail": detail,
        "city": city,
        "code": code
    };
    $.ajax({
        type: "POST",
        url: "/online/partner/save.json",
        contentType: "application/json;charset=UTF-8",
        dataType: 'json',
        data: JSON.stringify(postData),
        success: function (result) {
            if (result.success == true) {
                formSuccess();
                window.clearInterval(t2);
            } else {
                formError();
                submitMSG(false, result.message);
                window.clearInterval(t2);
            }
        }
    });
}

function formSuccess() {
    $("#contactForm")[0].reset();
    submitMSG(true, "信息已提交")
}

function formError() {
    $("#contactForm").removeClass().addClass('shake animated').one('提交信息异常!', function () {
        $(this).removeClass();
    });
}

function submitMSG(valid, msg) {
    if (valid) {
        var msgClasses = "h3 text-center tada animated text-success";
    } else {
        var msgClasses = "h3 text-center text-danger";
    }
    $("#msgSubmit").removeClass().addClass(msgClasses).text(msg);
}
var countdown = 60;
function getCode() {

    var phone = $('#telephone').val();
    if (!isPhone(phone)) {
        alert('请输入正确手机号');
    } else {
        $.ajax({
            type: "POST",
            url: "/online/sms.json?type=ifacebox&phone=" + phone,
            contentType: "application/json;charset=UTF-8",
            dataType: 'json',
            success: function (result) {
                if (result.success == true) {
                    window.clearInterval();
                    countdown=60;
                    t2=setInterval(function () {
                        settime()
                    }, 1000)
                } else {
                    alert(result.message);
                }
            }
        });
    }
}

function isPhone(pone) {
    var myreg = /^[1][3,4,5,6,7,8,9][0-9]{9}$/;
    if (!myreg.test(pone)) {
        return false;
    } else {
        return true;
    }
}


function settime() {
    if (countdown == 0) {
        $('#getCode').css("pointer-events", "all");
        $('#p_code').html("获取验证码")
        window.clearInterval(t2);
    } else {
        countdown--;
        $('#p_code').html(countdown+"秒后重试")
        $('#getCode').css("pointer-events", "none");
    }
}