package com.org.airagagent.ugc.storage;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.ObjectMetadata;
import com.org.airagagent.config.OssProperties;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Service
public class AliyunOssStorageService {

    @Resource
    private OssProperties ossProperties;

    @Autowired(required = false)
    private OSS ossClient;

    /**
     * 上传文件并返回公网可访问 URL（需 Bucket/Object 读权限或后续改为签名 URL）。
     */
    public String upload(MultipartFile file, String userId) throws IOException {
        if (!ossProperties.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "文件上传未启用：请在 application-local.yml 中设置 aliyun.oss.enabled=true 并配置 AccessKey。");
        }
        if (ossClient == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "OSS 客户端未就绪，请检查启动日志中的 OSS 配置错误。");
        }
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "文件为空");
        }

        String prefix = normalizePrefix(ossProperties.getPrefix());
        String original = file.getOriginalFilename();
        String safeName = sanitizeFilename(original != null ? original : "file");
        String objectKey = prefix + userId + "/" + UUID.randomUUID() + "_" + safeName;

        ObjectMetadata meta = new ObjectMetadata();
        meta.setContentLength(file.getSize());
        String contentType = file.getContentType();
        meta.setContentType(StringUtils.hasText(contentType) ? contentType : "application/octet-stream");

        try (InputStream in = file.getInputStream()) {
            ossClient.putObject(ossProperties.getBucket(), objectKey, in, meta);
        } catch (OSSException e) {
            throw mapOssException(e);
        } catch (ClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "连接 OSS 失败，请检查网络与 endpoint 配置", e);
        }
        return buildPublicUrl(objectKey);
    }

    private static ResponseStatusException mapOssException(OSSException e) {
        String code = e.getErrorCode();
        if ("InvalidAccessKeyId".equals(code)
                || (e.getMessage() != null && e.getMessage().toLowerCase().contains("disabled"))) {
            return new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "OSS：当前 AccessKey 已禁用或无效。请到阿里云控制台（RAM 访问控制 → 用户 → 创建 AccessKey）新建一对密钥，"
                            + "更新 application-local.yml 中的 access-key-id / access-key-secret 后重启后端。",
                    e);
        }
        if ("AccessDenied".equals(code)) {
            return new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "OSS：权限不足。请为该 RAM 用户授权策略（至少包含目标 Bucket 的 oss:PutObject，建议前缀 " + "ugc/*）。",
                    e);
        }
        String detail = e.getErrorMessage() != null ? e.getErrorMessage() : e.getMessage();
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "OSS 上传失败：" + (code != null ? code + " — " : "") + detail, e);
    }

    private static String normalizePrefix(String prefix) {
        if (!StringUtils.hasText(prefix)) {
            return "";
        }
        String p = prefix.trim();
        if (!p.endsWith("/")) {
            p = p + "/";
        }
        return p.startsWith("/") ? p.substring(1) : p;
    }

    private static String sanitizeFilename(String name) {
        String base = name.replace('\\', '/');
        int slash = base.lastIndexOf('/');
        if (slash >= 0 && slash < base.length() - 1) {
            base = base.substring(slash + 1);
        }
        String safe = base.replaceAll("[^a-zA-Z0-9._-]", "_");
        return StringUtils.hasText(safe) ? safe : "file";
    }

    private String buildPublicUrl(String objectKey) {
        return "https://" + ossProperties.getBucket() + "." + ossProperties.getEndpointHost() + "/" + objectKey;
    }
}
