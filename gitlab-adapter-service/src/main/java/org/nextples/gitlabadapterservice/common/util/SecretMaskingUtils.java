package org.nextples.gitlabadapterservice.common.util;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecretMaskingUtils {

    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "token",
            "secret",
            "authorization",
            "private-token"
    );

    public static String maskValue(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        if (value.length() <= 4) {
            return "****";
        }
        return value.substring(0, 2) + "****" + value.substring(value.length() - 2);
    }

    public static Map<String, Object> maskByKey(Map<String, ?> source) {
        Map<String, Object> sanitized = new LinkedHashMap<>();
        source.forEach((key, value) -> sanitized.put(key, isSensitiveKey(key) ? maskValue(String.valueOf(value)) : value));
        return sanitized;
    }

    public static boolean isSensitiveKey(String key) {
        return StringUtils.hasText(key) && SENSITIVE_KEYS.contains(key.toLowerCase(Locale.ROOT));
    }
}
