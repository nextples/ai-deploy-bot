package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.port.ReleaseVersionCounterPort;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReleaseVersionGeneratorService {

    private static final DateTimeFormatter RELEASE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    private final ReleaseVersionCounterPort releaseVersionCounterPort;
    private final Clock clock;

    public String generate() {
        LocalDate releaseDate = LocalDate.now(clock);
        int nextSequence = releaseVersionCounterPort.nextSequence(releaseDate);
        return "%s_%03d".formatted(RELEASE_DATE_FORMAT.format(releaseDate), nextSequence);
    }
}
