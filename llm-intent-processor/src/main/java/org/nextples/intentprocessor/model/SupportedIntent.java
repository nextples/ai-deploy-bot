package org.nextples.intentprocessor.model;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum SupportedIntent {
    HELP,
    INITIATE_RELEASE,
    LINK_GITLAB,
    UNLINK_GITLAB,
    GET_RELEASE_STATUS;

    public static Optional<SupportedIntent> from(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return Optional.empty();
        }

        String normalized = rawValue.trim()
                .replace('-', '_')
                .replace(' ', '_')
                .toUpperCase(Locale.ROOT);

        return Arrays.stream(values())
                .filter(intent -> intent.name().equals(normalized))
                .findFirst();
    }
}
