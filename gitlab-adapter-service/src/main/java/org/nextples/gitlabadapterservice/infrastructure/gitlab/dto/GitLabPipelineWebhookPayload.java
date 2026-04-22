package org.nextples.gitlabadapterservice.infrastructure.gitlab.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class GitLabPipelineWebhookPayload {

    private String objectKind;
    private Long projectId;
    private Project project;
    private ObjectAttributes objectAttributes;

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Project {
        private Long id;
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class ObjectAttributes {

        private Long id;
        private String status;
        private String ref;
        private String sha;
        private String createdAt;
        private String finishedAt;
    }
}
