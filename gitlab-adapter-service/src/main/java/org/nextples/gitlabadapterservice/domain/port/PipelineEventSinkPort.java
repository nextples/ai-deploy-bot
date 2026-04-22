package org.nextples.gitlabadapterservice.domain.port;

import org.nextples.gitlabadapterservice.domain.model.PipelineEvent;

public interface PipelineEventSinkPort {

    void accept(PipelineEvent event);
}
