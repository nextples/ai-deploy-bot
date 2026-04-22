package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.model.ReleaseItem;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReleaseFingerprintService {

    public String generate(List<ReleaseItem> releaseItems) {
        String payload = releaseItems.stream()
                .sorted(Comparator.comparing(item -> item.getServiceKey().getValue()))
                .map(item -> item.getServiceKey().getValue() + "=" + item.getImageRef())
                .reduce((left, right) -> left + "\n" + right)
                .orElse("");
        return sha256(payload);
    }

    private String sha256(String payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm is not available", exception);
        }
    }
}
