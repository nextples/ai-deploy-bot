package org.nextples.intentprocessor.integration.gitlabauth.dto;

import java.util.Collections;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GitlabAuthClientResult {

    private String message;
    private String url;
    @Builder.Default
    private Map<String, Object> metadata = Collections.emptyMap();
}
