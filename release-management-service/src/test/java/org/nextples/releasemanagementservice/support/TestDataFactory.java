package org.nextples.releasemanagementservice.support;

import org.nextples.releasemanagementservice.domain.model.BuildManifest;
import org.nextples.releasemanagementservice.domain.model.FailedJobLog;
import org.nextples.releasemanagementservice.domain.model.ReleaseItem;
import org.nextples.releasemanagementservice.domain.model.ServiceKey;
import java.net.URI;
import java.time.Instant;
import java.util.UUID;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static BuildManifest buildManifest(ServiceKey serviceKey, String imageRef) {
        return BuildManifest.builder()
                .serviceKey(serviceKey)
                .projectPath("group/" + serviceKey.getValue())
                .pipelineId(100L + serviceKey.ordinal())
                .jobId(200L + serviceKey.ordinal())
                .jobName("build-image")
                .ref("master")
                .sha("sha-" + serviceKey.getValue())
                .imageRepository("registry/" + serviceKey.getValue())
                .imageTag("latest")
                .imageDigest("sha256:" + serviceKey.getValue())
                .imageRef(imageRef)
                .fallbackRef("registry/" + serviceKey.getValue() + ":latest")
                .builtAt(Instant.parse("2026-04-13T10:15:30Z"))
                .build();
    }

    public static ReleaseItem releaseItem(ServiceKey serviceKey, String imageRef) {
        BuildManifest manifest = buildManifest(serviceKey, imageRef);
        return ReleaseItem.builder()
                .id(UUID.randomUUID())
                .releaseId(UUID.randomUUID())
                .serviceKey(serviceKey)
                .projectPath(manifest.getProjectPath())
                .pipelineId(manifest.getPipelineId())
                .jobId(manifest.getJobId())
                .jobName(manifest.getJobName())
                .ref(manifest.getRef())
                .sha(manifest.getSha())
                .imageRepository(manifest.getImageRepository())
                .imageTag(manifest.getImageTag())
                .imageDigest(manifest.getImageDigest())
                .imageRef(manifest.getImageRef())
                .fallbackRef(manifest.getFallbackRef())
                .builtAt(manifest.getBuiltAt())
                .build();
    }

    public static FailedJobLog failedJobLog(long jobId) {
        return FailedJobLog.builder()
                .jobId(jobId)
                .jobName("deploy")
                .stage("deploy")
                .status("failed")
                .allowFailure(false)
                .jobWebUrl(URI.create("https://gitlab.example/jobs/" + jobId))
                .traceAvailable(true)
                .trace("failure trace")
                .build();
    }
}
