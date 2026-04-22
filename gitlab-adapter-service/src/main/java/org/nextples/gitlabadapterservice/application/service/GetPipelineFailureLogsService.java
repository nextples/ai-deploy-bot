package org.nextples.gitlabadapterservice.application.service;

import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.common.util.MessageCatalog;
import org.nextples.gitlabadapterservice.config.GitLabProperties;
import org.nextples.gitlabadapterservice.domain.exception.GitLabClientException;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.domain.model.JobInfo;
import org.nextples.gitlabadapterservice.domain.model.PipelineFailureLogs;
import org.nextples.gitlabadapterservice.domain.model.PipelineInfo;
import org.nextples.gitlabadapterservice.domain.model.PipelineJobLog;
import org.nextples.gitlabadapterservice.domain.port.GitLabPipelinePort;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetPipelineFailureLogsService {

    private static final String FAILED_JOB_STATUS = "failed";

    private final GitLabPipelinePort gitLabPipelinePort;
    private final GitLabProperties gitLabProperties;

    public PipelineFailureLogs getByPipelineId(
            long pipelineId,
            String projectIdOrPath,
            boolean includeSuccessfulJobs,
            GitLabRequestContext requestContext
    ) {
        String resolvedProjectIdOrPath = resolveProjectIdOrPath(projectIdOrPath);
        PipelineInfo pipelineInfo = gitLabPipelinePort.getPipeline(resolvedProjectIdOrPath, pipelineId, requestContext);
        List<JobInfo> pipelineJobs = getPipelineJobsSafely(resolvedProjectIdOrPath, pipelineId, requestContext);
        List<JobInfo> selectedJobs = pipelineJobs.stream()
                .filter(job -> includeSuccessfulJobs || isFailed(job))
                .toList();

        return PipelineFailureLogs.builder()
                .pipelineId(pipelineInfo.getId())
                .projectId(pipelineInfo.getProjectId())
                .status(pipelineInfo.getStatus())
                .jobs(selectedJobs.stream()
                        .map(job -> enrichWithTrace(resolvedProjectIdOrPath, pipelineId, job, requestContext))
                        .toList())
                .build();
    }

    private List<JobInfo> getPipelineJobsSafely(
            String projectIdOrPath,
            long pipelineId,
            GitLabRequestContext requestContext
    ) {
        try {
            return gitLabPipelinePort.getPipelineJobs(projectIdOrPath, pipelineId, requestContext);
        } catch (GitLabClientException exception) {
            if (ErrorCodes.GITLAB_RESOURCE_NOT_FOUND.equals(exception.getErrorCode())) {
                log.info("GitLab pipeline jobs not found, returning empty result: pipelineId={}", pipelineId);
                return List.of();
            }
            throw exception;
        }
    }

    private PipelineJobLog enrichWithTrace(
            String projectIdOrPath,
            long pipelineId,
            JobInfo job,
            GitLabRequestContext requestContext
    ) {
        try {
            String trace = gitLabPipelinePort.getJobTrace(projectIdOrPath, job.getId(), requestContext);
            int traceLength = trace != null ? trace.length() : 0;
            log.info(
                    "GitLab job trace retrieved: pipelineId={}, jobId={}, traceLength={}",
                    pipelineId,
                    job.getId(),
                    traceLength
            );
            return buildPipelineJobLog(job, trace != null, trace, null);
        } catch (GitLabClientException exception) {
            log.warn(
                    "GitLab job trace retrieval failed: pipelineId={}, jobId={}, errorCode={}, details={}",
                    pipelineId,
                    job.getId(),
                    exception.getErrorCode(),
                    exception.getDetails()
            );
            return buildPipelineJobLog(job, false, null, formatTraceErrorMessage(exception));
        }
    }

    private PipelineJobLog buildPipelineJobLog(JobInfo job, boolean traceAvailable, String trace, String traceErrorMessage) {
        return PipelineJobLog.builder()
                .jobId(job.getId())
                .name(job.getName())
                .stage(job.getStage())
                .status(job.getStatus())
                .allowFailure(job.isAllowFailure())
                .webUrl(job.getWebUrl())
                .startedAt(job.getStartedAt())
                .finishedAt(job.getFinishedAt())
                .traceAvailable(traceAvailable)
                .trace(trace)
                .traceErrorMessage(traceErrorMessage)
                .build();
    }

    private boolean isFailed(JobInfo job) {
        return FAILED_JOB_STATUS.equalsIgnoreCase(job.getStatus());
    }

    private String resolveProjectIdOrPath(String projectIdOrPath) {
        if (StringUtils.hasText(projectIdOrPath)) {
            return projectIdOrPath;
        }
        return gitLabProperties.getInfrastructureProjectIdOrPath();
    }

    private String formatTraceErrorMessage(GitLabClientException exception) {
        String reason = StringUtils.hasText(exception.getDetails()) ? exception.getDetails() : exception.getMessage();
        return MessageCatalog.JOB_TRACE_RETRIEVAL_FAILED
                + " ["
                + ErrorCodes.JOB_TRACE_RETRIEVAL_FAILED
                + "]: "
                + reason;
    }
}
