package com.example.base_project.common.logging;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "http-logging")
@Getter
@Setter
public class HttpLoggingProperties {
    // 활성화 여부
    private boolean enabledLogging = true;

    // 로깅 제외 URI
    private List<String> excludeUris = new ArrayList<>();
}
