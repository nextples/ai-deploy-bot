package org.nextples.intentprocessor.integration.releasemanagement;

import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementClientResult;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseStatusClientResult;
import org.nextples.intentprocessor.service.pipeline.commands.release.GetReleaseStatusCommand;
import org.nextples.intentprocessor.service.pipeline.commands.release.InitiateReleaseCommand;

public interface ReleaseManagementServiceClient {
    ReleaseManagementClientResult initiateRelease(InitiateReleaseCommand command);
    ReleaseStatusClientResult getReleaseStatus(GetReleaseStatusCommand command);
}
