package org.nextples.intentprocessor.integration.releasemanagement.dto;

import java.util.List;
import lombok.Data;

@Data
public class ReleaseStatusManagementResponse {

    private String releaseId;
    private String releaseVersion;
    private String environment;
    private String status;
    private String failureReason;
    private DeploymentSummary deployment;
    private List<FailedJobSummary> failedJobs;

    @Data
    public static class DeploymentSummary {
        private String deploymentId;
        private Long pipelineId;
        private String status;
        private String failureReason;
    }

    @Data
    public static class FailedJobSummary {
        private Long jobId;
        private String jobName;
        private String stage;
        private String status;
        private String webUrl;
        private Boolean traceAvailable;
        private String trace;
        private String traceErrorMessage;
    }
}
