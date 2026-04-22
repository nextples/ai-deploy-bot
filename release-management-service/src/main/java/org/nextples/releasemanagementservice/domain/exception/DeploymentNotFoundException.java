package org.nextples.releasemanagementservice.domain.exception;

import org.nextples.releasemanagementservice.common.constants.ErrorCodes;

public class DeploymentNotFoundException extends DomainException {

    public DeploymentNotFoundException(String deploymentId) {
        super(
                ErrorCodes.DEPLOYMENT_NOT_FOUND,
                "Deployment not found",
                "Deployment with id %s was not found".formatted(deploymentId),
                404
        );
    }
}
