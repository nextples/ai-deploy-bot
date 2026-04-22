package org.nextples.releasemanagementservice.infrastructure.persistence.adapter;

import org.nextples.releasemanagementservice.domain.port.ReleaseVersionCounterPort;
import java.sql.Date;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReleaseVersionCounterAdapter implements ReleaseVersionCounterPort {

    private static final String UPSERT_SQL = """
            insert into release_version_counters(release_date, counter, updated_at)
            values (?, 1, now())
            on conflict (release_date)
            do update set counter = release_version_counters.counter + 1, updated_at = now()
            returning counter
            """;

    private final JdbcTemplate jdbcTemplate;

    @Override
    public int nextSequence(LocalDate releaseDate) {
        Integer counter = jdbcTemplate.queryForObject(UPSERT_SQL, Integer.class, Date.valueOf(releaseDate));
        if (counter == null) {
            throw new IllegalStateException("Failed to generate release version sequence");
        }
        return counter;
    }
}
