package com.ifacebox.web.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OssConfig {
    @Value("${config.oss.endpoint}")
    public String endpoint;

    @Value("${config.oss.accessKeyId}")
    public String accessKeyId;

    @Value("${config.oss.accessKeySecret}")
    public String accessKeySecret;

    @Value("${config.oss.ossDownPath}")
    public String ossDownPath;

    @Value("${config.oss.ossAdsPath}")
    public String ossAdsPath;

    public String getOssDownPath() {
        return ossDownPath;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getAccessKeyId() {
        return accessKeyId;
    }

    public void setAccessKeyId(String accessKeyId) {
        this.accessKeyId = accessKeyId;
    }

    public String getAccessKeySecret() {
        return accessKeySecret;
    }

    public void setAccessKeySecret(String accessKeySecret) {
        this.accessKeySecret = accessKeySecret;
    }

    public void setOssDownPath(String ossDownPath) {
        this.ossDownPath = ossDownPath;
    }

    public String getOssAdsPath() {
        return ossAdsPath;
    }

    public void setOssAdsPath(String ossAdsPath) {
        this.ossAdsPath = ossAdsPath;
    }
}
