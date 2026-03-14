package com.org.airagagent.ugc.dto;

import lombok.Data;
import java.util.List;

@Data
public class ContentGenerateRequest {
    private List<String> fileIds;
    private String contentType;
    private String editStyle;
    private boolean enableSceneAnnotation;
}
