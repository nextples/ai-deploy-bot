package org.nextples.gitlabauthservice.domain.model;

public record GitlabUserProfile(
        Long id,
        String username,
        String name
) {
}
