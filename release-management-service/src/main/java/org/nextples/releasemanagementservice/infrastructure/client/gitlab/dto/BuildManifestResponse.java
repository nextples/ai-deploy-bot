package org.nextples.releasemanagementservice.infrastructure.client.gitlab.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class BuildManifestResponse {

    private String service;
    @JsonAlias("project_path")
    private String projectPath;
    @JsonAlias("pipeline_id")
    private Long pipelineId;
    @JsonAlias("job_id")
    private Long jobId;
    @JsonAlias("job_name")
    private String jobName;
    private String ref;
    private String sha;
    @JsonAlias("image_repository")
    private String imageRepository;
    @JsonAlias("image_tag")
    private String imageTag;
    @JsonAlias("image_digest")
    private String imageDigest;
    @JsonAlias("image_ref")
    private String imageRef;
    @JsonAlias("fallback_ref")
    private String fallbackRef;
    @JsonAlias("built_at")
    private Instant builtAt;
}
