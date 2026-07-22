package com.ifacebox.web.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OsConfig {
    @Value("${config.file.rootPath}")
    public String rootPath;

    @Value("${config.file.poiPath}")
    public String poiPath;

    @Value("${config.file.reportPath}")
    public String reportPath;

    @Value("${config.file.adsPath}")
    public String adsPath;

    @Value("${config.file.photoPath}")
    public String photoPath;

    @Value("${config.file.billPath}")
    public String billPath;

    @Value("${config.file.qualificationPath}")
    public String qualificationPath;

    @Value("${config.file.cmsPath}")
    public String cmsPath;

    @Value("${config.file.suffixUrl}")
    public String suffixUrl;

    @Value("${config.file.contractPath}")
    public String contractPath;

    @Value("${config.wxpay.moticeUrl}")
    public String moticeUrl;

    @Value("${config.file.annexPath}")
    public String annexPath;

}
