package org.nextples.gitlabauthservice.common.util;

import org.springframework.util.StringUtils;

public final class SecretMaskingUtils {

    private SecretMaskingUtils() {
    }

    public static String maskValue(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        if (value.length() <= 4) {
            return "****";
        }
        return value.substring(0, 2) + "****" + value.substring(value.length() - 2);
    }
}
