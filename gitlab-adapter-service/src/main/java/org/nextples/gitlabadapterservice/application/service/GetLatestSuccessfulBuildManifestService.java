package org.nextples.gitlabadapterservice.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.common.util.MessageCatalog;
import org.nextples.gitlabadapterservice.domain.exception.ResourceNotFoundException;
import org.nextples.gitlabadapterservice.domain.model.BuildManifest;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.domain.port.GitLabPipelinePort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class GetLatestSuccessfulBuildManifestService {

    private final GitLabPipelinePort gitLabPipelinePort;
    private final ObjectMapper objectMapper;

    public BuildManifest get(
            String projectIdOrPath,
            String ref,
            String jobName,
            String artifactPath,
            GitLabRequestContext requestContext
    ) {
        String manifestJson = gitLabPipelinePort.getLatestSuccessfulJobArtifact(
                projectIdOrPath,
                ref,
                jobName,
                artifactPath,
                requestContext
        );
        try {
            BuildManifest manifest = normalizeManifest(objectMapper.readValue(manifestJson, BuildManifest.class));
            validateManifest(manifest);
            return manifest;
        } catch (JsonProcessingException exception) {
            throw new ResourceNotFoundException(
                    ErrorCodes.GITLAB_RESOURCE_NOT_FOUND,
                    MessageCatalog.BUILD_MANIFEST_INVALID,
                    exception.getOriginalMessage()
            );
        }
    }

    private BuildManifest normalizeManifest(BuildManifest manifest) {
        if (manifest == null) {
            return null;
        }

        String imageRef = manifest.getImageRef();
        if (!StringUtils.hasText(imageRef)) {
            if (StringUtils.hasText(manifest.getImageRepository()) && StringUtils.hasText(manifest.getImageDigest())) {
                imageRef = manifest.getImageRepository() + "@" + manifest.getImageDigest();
            } else if (StringUtils.hasText(manifest.getImageRepository()) && StringUtils.hasText(manifest.getImageTag())) {
                imageRef = manifest.getImageRepository() + ":" + manifest.getImageTag();
            }
        }

        String fallbackRef = manifest.getFallbackRef();
        if (!StringUtils.hasText(fallbackRef)
                && StringUtils.hasText(manifest.getImageRepository())
                && StringUtils.hasText(manifest.getImageTag())) {
            fallbackRef = manifest.getImageRepository() + ":" + manifest.getImageTag();
        }

        return BuildManifest.builder()
                .service(manifest.getService())
                .projectPath(manifest.getProjectPath())
                .pipelineId(manifest.getPipelineId())
                .jobId(manifest.getJobId())
                .jobName(manifest.getJobName())
                .ref(manifest.getRef())
                .sha(manifest.getSha())
                .imageRepository(manifest.getImageRepository())
                .imageTag(manifest.getImageTag())
                .imageDigest(manifest.getImageDigest())
                .imageRef(imageRef)
                .fallbackRef(fallbackRef)
                .builtAt(manifest.getBuiltAt())
                .build();
    }

    private void validateManifest(BuildManifest manifest) {
        if (manifest == null) {
            throw new ResourceNotFoundException(
                    ErrorCodes.GITLAB_RESOURCE_NOT_FOUND,
                    MessageCatalog.BUILD_MANIFEST_INVALID,
                    "Manifest payload is empty"
            );
        }

        List<String> missingFields = new ArrayList<>();
        if (!StringUtils.hasText(manifest.getProjectPath())) {
            missingFields.add("projectPath");
        }
        if (manifest.getPipelineId() == null) {
            missingFields.add("pipelineId");
        }
        if (manifest.getJobId() == null) {
            missingFields.add("jobId");
        }
        if (!StringUtils.hasText(manifest.getJobName())) {
            missingFields.add("jobName");
        }
        if (!StringUtils.hasText(manifest.getImageRef())) {
            missingFields.add("imageRef");
        }

        if (!missingFields.isEmpty()) {
            throw new ResourceNotFoundException(
                    ErrorCodes.GITLAB_RESOURCE_NOT_FOUND,
                    MessageCatalog.BUILD_MANIFEST_INVALID,
                    "Missing required manifest fields: " + String.join(", ", missingFields)
            );
        }
    }
}
