var fileImg = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAYAAACqaXHeAAADBUlEQVR4XmNkYGBgYhjBgHE0AHCkAL45oQLMPIKhDEz/I4d0AvnHuPzvl/erP6Ws/oDNHzhTgMDyVH9GZsZ1Q9rzUMf///s/6EPk7I2kBcCK1HpGJsa6YREA//43fYiY3TgaAFhCAHcWGE0Bo1lgtAwYLQRHa4HRapCodoCNqNqANBeOvL5FlL3/adUOKNf2ZSjX8iHKEbRS1HltC0Pn1c14jadZAOxzqWIwEJSnld+IMvfGp2cMVjuxNvLg+mkWAJscihkGKvnDfDegAQDKAv4yRgwafFJExRa1FYHKgKOvbw1cFqC2h2hlHs2yAK0cTG1zRwOAVtUgtWOKVuaNpoDRFDA6IjQ6JEazMUFQS9BaTJ1W5Rdec4++uslATIeIZoVgq0EYQ6aq84B4Hmbp3LsHGErPLR+YztA1n04GCU6BAQ2ANz8/M6htKhmYAJhtnsIQLGc6oAEAygJ+B3oHJgD8ZYwZXCV1GOS4RQYkEEAdoQvvHjLsfH5pYAJgQHxNhqU0KwTJcMuAaBkNgNGm8GhTeLQpTLOm8ICUaiRaOloI0qoQlOMWZrARVWeQ5RYmMU4YGE69uctw5eMThtc/PpGsl1QNNEsB/cYxDPFKtqS6B65+45OzDInHZ5Gtn1iNNAuAd6EziXUDTnVCq9MpNoOQATQLgCmm8QxRClaE7McpP+RTAMhnoNkhazJmh7c/vcAw/fZesgOPFI00SwGkOGIg1Q6LAJBk+MOg/P83WeF4+B/H0F4oOZPhFUMowxeyPH+XkfXnk9//HR2idpzEZsCgXyfo+P87w1rG52R7fusvjvD86PU4V1AM+gAoZ3jPAMKkAlDME/I8yMxhGQDEen5YBgApnh92AUCq54dVAJDj+WETAOR6flgEACWeH/IBQKnnh3QAUMPzQzYAqOX5IRkA1PT8kAsAant+SAUALTyPPwCWJtkzsrLsI7UTQm31oI5QCOMXojo25NiNszMk2BHK+19BoIiRicGeHIOppafw/8eP/H9+z8PXpaXErtHN0yN99zgAYBN234gPe+0AAAAASUVORK5CYII=";
var pdfImg = "data:image/png;base64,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";
var wordImg = "data:image/png;base64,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";
var xlsxImg = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAYAAACqaXHeAAAFbElEQVR4Xu2aXWgcVRTH/2dma8V+qK3QVig+2KcasjdNdjaViq2I1KiolVQRC8kkGKuIWBos+tBWFDEVhSpqiztbaVRoQIu0luJDRRGzs0kz26hIsQ99MWofCrEfmO7MkbvJbDebTfbbzSSzbzsz955zf/d/z/06hHn+o3nefvgAZlKAHhN7QNhdK5U4NjYdWm99V037Myqg1gDY4S4ouBLVEr3VglAYAMZeI2ztqZYT2fW2m+IUARslAFLoAIO3VQuCJwBIQNWC4BkA1YLgKQDVgOA5AJWG4EkAlYTgWQCVguBpAJWA4HkA5UKYEwDKgTBnAJQKYU4BKAXCrAaQdKhVhbOs2D0IM50tdBc5M4C42A3GHtRoM1RswzO/NzSroLOOWauAUhsvd5GyrKcBlNp4WU43BfsAKqaAGsWAmihAnsLkMpw6mQGqei5XToOzy7oxYCaf2cZed5ZIB0F37FTSmdlaV+Zhqw/A7SVfARPTx2yVbSX98odAxoWLHwPyxwD6E8wHUt8RNAAPTpIjY2/6v3uNlutZYRpOgHE09anCK8ihVawgBMbt123Qb06St6c+CeB9MOoyq5bylv9VlZ5j8JO5zJYwBOikoQ1t7hhct4Zt5zSAJeM88EtEs+o6h+tWOFcXxAFeLZ+7Boq5WiPG1kjY6ms/3bBWSfJGZh4xwomvnh1oXJW07a7MO0oCeiOata0jJh5iwjG3kcS8KxJOvN0eE68R4Y3pmJcAACBGTyRsvaIPNLwIh/fLylnlR6KNiWO6Kb4E8LhrsFgARLwjEkq8lw2MCX3RkLU1tcaPi2/BuN+1waCXotrQ/va4OEKMVrnwiWrWprZ+0aIoOD6T4EoCMD4E6FEjNPS1HhOfA3zFCCc69bjoBqMnW4ZypVWoAtLATNEGIJp3iKW73L7TCaiqcg1nibDhpguXBi7ftvhvAEurAwC4tujWS0uujC5drTJdHkvaixUFZ7ONFauArJ6WQFsBhPKFDQasqGY1SNDy8laPiR9A2JCvXOkKSF1SjkstJUtTDAOTg1CpMQDAjyDqkQqTdbTFRYsC3gKmJwDcMm2jJg5rClVbpn8TcWy86kJXggtvtJd9VD98UZbpMMVOBvaVq4Cs8qmZwFbVw582DZ57ZqBx1Q1sbwHjgykQGGeMsBVs+0lsnBhyCRDqq6cApk4jPBTpMMXzcPifSHPisG4GTwC0uZwYkLlzc3dzRLjEDvcG1MDrB5sGR3L1sK2oayQkuZNNXnQeVpYvWKk69u/VAUD4wghZT7eZIqQAxwkYHVvoBA8Hz1zWzeAIQCtLnQX+dRbe/FlzbNRNjMgOgnJ8y15WVKS37AR0RzTrHT0u3gTjVQAfGpr1wnSqzNVBBQ8BAs6NLhpb23fXr2OTnGT+2Agntuv9wQeg0MlSAaTXAKbYR8DOTGfZdpqj68/EOuLBl5npXfnODZptsfp7FFK+z/i+3dCsQ+7UOJ0Sig+CRC1GaOiEHhM9IHRPqljh+4ymxCndDO4C6K0pQXA6LxSZ9IHMtJuU85396xqdAN8Nm5cz8R9RLXGwIyZamXAkVRXhvGInw580//yXboo4gKYMExccG1qAklcdNRAD445c5osDkH9ZO+TY2CENKQHuAtNT8hg9ZVg2MkVkmnS8qRloh8A4P8lpwmMAgulnefxhxjcESDASVs4Mt+IA5IsoHnzvA/C3w9cTMP3zAHcIF7oS9OCQn+KyHwP8GJAjBuSSdnr9/T9fj5czzPzLUf922L8e9/MDZAzxM0S8nCPkzwJlEPCnQX8arNI06DjeyBNyD04rOwuUMSZrVbRiAJhwb60aUY5d9/YqXx0F5dPmq8TL7+c9gP8ANNItfbx4VrQAAAAASUVORK5CYII=";
var zipImg = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAYAAACqaXHeAAAC20lEQVR4Xu2bv2tTURTHvyfvNSpS6uzQpUUQOqatg4uoaRUc7FQ1D1cXd100FUqHDkL9B5T8aLdCO6ipxQ5CIwgOigXBRbCDk6UGtSbvyH2a2NrQ1yTvkFtzAm9I3j03535yz4/38r6EOq+Ls5wo+/AADBGhB6gdR+uN3+uzJyeoUZMd40ffczP2JQAb5mDGBggriCFXGKe3/062w7sLc9xX8TFNwOVmvrWeTZsA1HWfgEWfMFm4Qi+rA2oAkjlOE+FuVAuvzmMTgKpPzJgoXKO0eR8ASM7yMDGKUS/ezGcjAONXLIb+x+P0IQAwmucFBi51EgAG5gtXaYySczxAPt5ILN7mHWB8cwiDlMzzFAG3OhEAM2YomeNVIpzqUABFGsnzOwAnOxEAgDUD4BOA4x0KYN0A+Aqg4Q5vv8BsLYN//C8ZAE31mv8JACgA3QEaApoDNAnuN6M3M87yMqhVQMvgjfuvRXPAg95EM5FTs7n58VVL9mHG9DnRIwogzIF2n1cAugM0BGRywOHTW5GG9/cX8Ujnq/0vIBUC3alviAqCWfxm9ogCkCAgVgV0B2gIaA7QJKhVIKJeQMug9gHaCGkneOBa4agqQLX9PXAXQxJ9u8ScYtcCEs5KzKkApO4HSPxaEnPS7Ydx0bvC97orLfl9Z9NpyT7MmFLPXFEAmWPlMB/2PO99cVuyDzNWALoDNAQ0B2gSDMuUrZzXKqBl0P4+QPRRWctDoGQaIdGHpS0HsG4AiD4ubzmANQNgFZATTFgOoEjekjvFJCeZsRkAAzPkPY8PcMUXE03ZDIB8Ggxkc6lldwEsI5uzGMB89lx5LADgPe0aZodFhJO2AnDI6X909sdv4WSwC5bcNASks1YCYExkz5f/SmerEK4vH+qrcGUaEYqnrQJAWKQyTWZGfu4WT2+/4PEKXQk/xh4BQ9uk80ZG37C4qk0AavJ5I6EnxgrcWC5zZmuXfP4XYTO01mQsE+8AAAAASUVORK5CYII=";
var delBtn = "";
var addUser = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAwCAYAAABXAvmHAAAEYklEQVRoQ9WZXWhcRRTHz5k1GqNCFUSsoAuKUKNBkBLQCg1olT6orTSg0TffxGC2O2eyoHQFYXfm3mY1iA8Vn9QWUvALBBXF+gUiFSQaSsHg+qAgClY0EM3uHBm7W5JNbu69c+8GMrAvO+f8z/83szuz5y7CNh+4zf1D7gBhGN5grd3FzMOIeIdbIGb+BhEXhBBnyuXyT3kuWm4AtVqtWCgUDAAcijF4st1uU6VSaeYBkguA1loiojOfeDAzKaWCxAkRgZkBjDFvAsABTyNvEdFBz9z/0zIBhGG4x1r7eRYDQoi7y+XyF74a3gCzs7OXLC8vLwDAjb7FO3mLg4ODw5OTk//46HgDaK2PImLJp2hvDjPPKKUO+2h5Axhjfshh9bueF4nopi0D0FrvRMSffQpG5TDzdUqpX9Jqeu1AGIb3WWvfT1tss3ghxP3lcvmDtJpeAMaYMgBkPsN7zEoiCrcK4BEAOJ62WEz8o0R0Iq2m1w7U6/XbhBDzaYttFm+tHZmenv4uraYXwNzcXKHZbP4BAFekLRgR/1exWLxyfHy8nVbPC8AVMca42/OutAUj4r8koj0+Wt4AQRA8xsyv+RTtzUHEx6WUr/toeQN0duEdAHjAp/CqnHeJ6EFfjUwAHQj2Le7yiCiTh0zJzkAQBCPW2g8R8Zo0IMz8qxBin5Qy02mWGaBrOgiCEjMfTQKBiIellDNJYuNicgNwhTr9wQQijgDACDNf7t5HxL8BYJ6Z54UQb2T5/b/uAIgjzDKvtd7l8pVSZ7LobJabeQeMMYcQ8U5mLgJA97Ujoug5AHDNfBMRm9baT5VSb2eB8wIwxuxHxIPM/DAARJlN6uscIr5SKBSOlUol12OkGqkAGo3GjlardYSZn05VJTq4ycwnrLXHfB+zJAbQWj+EiEcA4PY8zCPiM0tLS0G1Wv23q2eM+b5zN9yatEYiAGPMPgBI3WxEmWDmJ5VSL6+e11pXOwvknuQ9p5SqJoGIBQjDcLe19uskYkliEHFCSrmul+gLQBAEo8z8VRJjSWKY+SWl1FMbxeYOUK/XrxdCLALARUnMJYj5k5lHlVJn+w5QrVYvHhoa+gwARhMYSxryPBE9GxWc6w6sFkvqLi4urmXMDaDRaFy7srJyGgB2xplKMf87EV3t4p3RqLzVp1BUTO/ptO4U6sfqA8BHRHSvMeYTANibAnyj0FNENNad2AjgLCLenLFIb3pIRLJzUQ1n1F4gogsX3RqAWq22t1AouFXKdSDiC1LKqb5/hLTWLyLiZK7uz4sdJ6KJzXRz+RIbY9yNu7sPAB8T0T1bAfBj5zd97gztdnusUqmc6us9YIxxrd9lubs/31a+KqV8ot8A7pl/nuf/Gr/MfCCqA8vrO/AeAOzvxw50NL8dGBgYm5qacq3lmpELQBiGt1hr3R93/RwniWh8owKdi8497LpwUcUZWXeRzczMXNVqtSqIOMzMl8YJeM7/FgWRVi+2oUkruNXx2x7gPyoI5UB8HZpfAAAAAElFTkSuQmCC";
function getImage(url,imgId){
    var ext=url.substr(url.lastIndexOf(".")).toLowerCase();//获得文件后缀名
    var html = '';
    if(ext==='.jpg'||ext==='.jpeg'||ext==='.png') {
        return html + '<img lay-tips="点击下载" id = "' + imgId + '" src="' + url + '" style = "margin: auto; max-width: 75px; max-height: 75px">'
    }else if(ext==='.mp4'){
        return html+'<video lay-tips="点击下载" id = "'+imgId+'"src="'+url+'" style = "max-width: 75px; max-height: 75px">您的浏览器不支持播放该视频</video>'
    }else if(ext==='.pdf'){
        return html+'<img lay-tips="点击下载" id = "'+imgId+'" style = "max-width: 75px; max-height: 75px" src="'+pdfImg+'" alt="">'
    }else if(ext==='.zip'||ext==='.rar'){
        return  html+'<img lay-tips="点击下载" id = "'+imgId+'" style = "max-width: 75px; max-height: 75px" src="'+zipImg+'" alt="">';
    }else if(ext==='.xlsx'||ext==='.xls'){
        return html+'<img lay-tips="点击下载" id = "'+imgId+'" style = "max-width: 75px; max-height: 75px" src="'+xlsxImg+'" alt="">';
    }else if(ext==='.doc'||ext==='.docx'){
        return html+'<img lay-tips="点击下载" id = "'+imgId+'" style = "max-width: 75px; max-height: 75px" src="'+wordImg+'" alt="">';
    }
    return html+'<img lay-tips="点击下载" id = "'+imgId+'" style = "max-width: 75px; max-height: 75px" src="'+fileImg+'" alt="">';
}

function rowShow(d){
    if(d.materialUrl==null||d.materialUrl=='null'||d.materialUrl==''){
        return '';
    }
    var urls = d.materialUrl.split(",")
    var types = d.materialType.split(",")
    var html = '<div style="height: 100%;display: block">';
    for(var i=0; i<types.length;i++){
        var type = types[i];
        if(type=='1'){
            html = html+'<img style="vertical-align: top; padding-left: 2px;padding-right: 2px" src="../../' +urls[i] + '" height="100%" onclick="showImg(this.src,false,null)"/>';
        }else if(type=='2'){
            html = html+'<video style="padding-left: 2px;padding-right: 2px" height="100%" src="../../'+urls[i]+'" onclick="showImg(this.src,false,null)">您的浏览器不支持播放该视频</video>';
        }
    }
    return html+'</div>';
}

function rowShowByUrl(materialUrl){
    if(materialUrl==null||materialUrl=='null'||materialUrl==''){
        return '';
    }
    var urls = materialUrl.split(",")
    var html = '';
    for(var i=0; i<urls.length;i++){
        var url = urls[i];
        var type = getMaterialType(url);
        if(type=='1'){
            html = html+'<img style="float:left; padding-left: 2px;padding-right: 2px" src="../../' +url + '" height="100%" onclick="showImg(this.src,false,null)"/>';
        }else if(type=='2'){
            html = html+'<video style="float:left;padding-left: 2px;padding-right: 2px" height="100%" src="../../'+url+'" onclick="showImg(this.src,false,null)">您的浏览器不支持播放该视频</video>';
        }
    }
    return html;
}

function commonRowShow(path){
    if(path==null||path=='null'||path==''){
        return '';
    }
    var urls = path.split(",")
    var types = path.split(",")
    var html = '<div style="height: 100%;display: block">';
    for(var i=0; i<types.length;i++){
        var type = types[i];
            html = html+'<img style="vertical-align: top; padding-left: 2px;padding-right: 2px" src="../../' +path + '" height="100%" onclick="showImg(this.src,false,null)"/>';
    }
    return html+'</div>';
}

function showImg(src, title, type) {
    if(type == null ){
        type = getMaterialType(src);
    }
    const img = new Image();
    const imgHtml = [];
    imgHtml.push('<div style="height:100%;text-align: center;">');
    if (type === '1') {
        img.src = src;
        imgHtml.push('<img src="' + img.src + '" height="100%">');
    } else if(type=== '2') {
        imgHtml.push('<video  src="' + src + '" height="100%" controls>您的浏览器不支持播放该视频</video>');
    }
    imgHtml.push('</div>');
    const winHeight = layui.$(window).height() - 100;
    const imgHeight = (img.src) ? img.height : 400;
    layer.open({
        type: 1,
        offset: 'auto',
        area: ['100', ((imgHeight > winHeight) ? winHeight : imgHeight) + 'px'],
        shadeClose: true,
        scrollbar: false,
        title: title,
        content: imgHtml.join(' ')
    });
}

function getMaterialType(src){
    var ext=src.substr(src.lastIndexOf(".")).toLowerCase();//获得文件后缀名
    if(ext==='.jpg'||ext==='.jpeg'||ext==='.png'||ext==='.gif'){
        return "1";
    }else{
        return "2";
    }
}