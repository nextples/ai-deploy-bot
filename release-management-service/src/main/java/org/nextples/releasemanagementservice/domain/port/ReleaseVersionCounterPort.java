package org.nextples.releasemanagementservice.domain.port;

import java.time.LocalDate;

public interface ReleaseVersionCounterPort {

    int nextSequence(LocalDate releaseDate);
}
