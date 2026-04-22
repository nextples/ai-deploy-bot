package org.nextples.gitlabadapterservice.domain.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ReleasePipelineCommand {

    String projectIdOrPath;
    String ref;
    ReleasePipelineVariables variables;
    GitLabRequestContext requestContext;
}
