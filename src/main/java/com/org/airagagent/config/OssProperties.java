package com.org.airagagent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@Data
@ConfigurationProperties(prefix = "aliyun.oss")
public class OssProperties {

    private boolean enabled = false;
    /** 支持带协议或仅域名，如 https://oss-cn-beijing.aliyuncs.com 或 oss-cn-beijing.aliyuncs.com */
    private String endpoint = "https://oss-cn-beijing.aliyuncs.com";
    private String bucket = "";
    private String accessKeyId = "";
    private String accessKeySecret = "";
    /** 对象键前缀，如 ugc/ */
    private String prefix = "ugc/";

    /** 供 OSS 客户端使用，保证含 https:// */
    public String getEndpointForClient() {
        String e = endpoint != null ? endpoint.trim() : "";
        if (!StringUtils.hasText(e)) {
            return "https://oss-cn-beijing.aliyuncs.com";
        }
        if (e.startsWith("http://") || e.startsWith("https://")) {
            return e;
        }
        return "https://" + e;
    }

    /** 虚拟主机风格公网 URL 用的 host，不含协议 */
    public String getEndpointHost() {
        return getEndpointForClient().replaceFirst("^https?://", "");
    }
}
