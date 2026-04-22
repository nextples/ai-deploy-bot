package org.nextples.gitlabadapterservice.domain.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BuildManifest {

    String service;
    @JsonAlias("project_path")
    String projectPath;
    @JsonAlias("pipeline_id")
    Long pipelineId;
    @JsonAlias("job_id")
    Long jobId;
    @JsonAlias("job_name")
    String jobName;
    String ref;
    String sha;
    @JsonAlias("image_repository")
    String imageRepository;
    @JsonAlias("image_tag")
    String imageTag;
    @JsonAlias("image_digest")
    String imageDigest;
    @JsonAlias("image_ref")
    String imageRef;
    @JsonAlias("fallback_ref")
    String fallbackRef;
    @JsonAlias("built_at")
    Instant builtAt;
}
