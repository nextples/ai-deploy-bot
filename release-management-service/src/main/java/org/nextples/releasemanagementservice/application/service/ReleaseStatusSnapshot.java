package org.nextples.releasemanagementservice.application.service;

import java.util.List;
import lombok.Builder;
import lombok.Value;
import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.FailedJobLog;
import org.nextples.releasemanagementservice.domain.model.Release;

@Value
@Builder
public class ReleaseStatusSnapshot {

    Release release;
    Deployment deployment;
    List<FailedJobLog> failedJobLogs;
}
