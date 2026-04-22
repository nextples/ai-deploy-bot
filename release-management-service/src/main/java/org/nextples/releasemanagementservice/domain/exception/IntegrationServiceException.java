package org.nextples.releasemanagementservice.domain.exception;

import org.nextples.releasemanagementservice.common.constants.ErrorCodes;

public class IntegrationServiceException extends DomainException {

    public IntegrationServiceException(String message, String details, int statusCode) {
        super(ErrorCodes.INTEGRATION_SERVICE_ERROR, message, details, statusCode);
    }
}
