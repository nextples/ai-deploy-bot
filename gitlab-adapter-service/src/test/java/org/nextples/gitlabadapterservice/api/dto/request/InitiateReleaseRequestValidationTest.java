package org.nextples.gitlabadapterservice.api.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InitiateReleaseRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void shouldRejectBlankRequiredFields() {
        InitiateReleaseRequest request = InitiateReleaseRequest.builder()
                .deployEnvironment(" ")
                .releaseId("")
                .releaseFingerprint("")
                .backendImageRef("")
                .frontendImageRef("")
                .neuralImageRef("")
                .build();

        Set<?> violations = validator.validate(request);

        assertThat(violations).hasSize(6);
    }

    @Test
    void shouldAllowRequestWithoutOptionalProjectAndRef() {
        InitiateReleaseRequest request = InitiateReleaseRequest.builder()
                .deployEnvironment("test")
                .releaseId("release-2026-04-11-001")
                .releaseFingerprint("fp-abc-001")
                .backendImageRef("registry/backend@sha256:1")
                .frontendImageRef("registry/frontend@sha256:2")
                .neuralImageRef("registry/neural@sha256:3")
                .build();

        Set<?> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }
}
