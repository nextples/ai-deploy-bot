package org.nextples.releasemanagementservice.domain.port;

import org.nextples.releasemanagementservice.domain.model.ActorContext;
import org.nextples.releasemanagementservice.domain.model.BuildManifest;
import org.nextples.releasemanagementservice.domain.model.FailedJobLog;
import org.nextples.releasemanagementservice.domain.model.PipelineState;
import org.nextples.releasemanagementservice.domain.model.ServiceKey;
import java.util.List;
import java.util.Optional;

public interface GitLabIntegrationPort {

    Optional<BuildManifest> getLatestSuccessfulBuildManifest(
            String projectIdOrPath,
            String ref,
            String jobName,
            ServiceKey serviceKey,
            ActorContext actorContext
    );

    PipelineState createDeployPipeline(
            String environment,
            String releaseVersion,
            String releaseFingerprint,
            String backendImageRef,
            String frontendImageRef,
            String neuralImageRef,
            String deployRef,
            ActorContext actorContext
    );

    PipelineState getPipeline(long pipelineId, ActorContext actorContext);

    List<FailedJobLog> getPipelineFailureLogs(long pipelineId, ActorContext actorContext);
}
