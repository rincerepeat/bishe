package com.org.airagagent.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
@EnableConfigurationProperties(OssProperties.class)
public class OssConfiguration {

    @Bean(destroyMethod = "shutdown")
    @ConditionalOnProperty(prefix = "aliyun.oss", name = "enabled", havingValue = "true")
    public OSS ossClient(OssProperties props) {
        if (!StringUtils.hasText(props.getAccessKeyId()) || !StringUtils.hasText(props.getAccessKeySecret())) {
            throw new IllegalStateException(
                    "已设置 aliyun.oss.enabled=true，但未配置 access-key-id / access-key-secret，请在 application-local.yml 中填写。");
        }
        if (!StringUtils.hasText(props.getBucket())) {
            throw new IllegalStateException("已启用 OSS 但未配置 aliyun.oss.bucket。");
        }
        return new OSSClientBuilder().build(
                props.getEndpointForClient(),
                props.getAccessKeyId(),
                props.getAccessKeySecret());
    }
}
