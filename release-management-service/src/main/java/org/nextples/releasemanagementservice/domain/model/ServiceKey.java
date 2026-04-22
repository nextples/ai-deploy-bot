package org.nextples.releasemanagementservice.domain.model;

import java.util.Arrays;
import lombok.Getter;

@Getter
public enum ServiceKey {
    BACKEND("backend"),
    FRONTEND("frontend"),
    NEURAL("neural");

    private final String value;

    ServiceKey(String value) {
        this.value = value;
    }

    public static ServiceKey fromValue(String value) {
        return Arrays.stream(values())
                .filter(serviceKey -> serviceKey.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported service key: " + value));
    }
}
