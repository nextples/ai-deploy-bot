package org.nextples.intentprocessor.model;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum SourceMode {
    DEFAULT_BRANCHES;

    public static Optional<SourceMode> from(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return Optional.empty();
        }

        String normalized = rawValue.trim()
                .replace('-', '_')
                .replace(' ', '_')
                .toUpperCase(Locale.ROOT);

        return Arrays.stream(values())
                .filter(mode -> mode.name().equals(normalized))
                .findFirst();
    }
}
