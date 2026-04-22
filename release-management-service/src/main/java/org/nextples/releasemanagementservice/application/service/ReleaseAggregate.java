package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.Release;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ReleaseAggregate {

    Release release;
    Deployment deployment;
}
