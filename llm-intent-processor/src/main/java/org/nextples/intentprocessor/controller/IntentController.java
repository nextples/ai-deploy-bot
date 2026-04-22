package org.nextples.intentprocessor.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.service.ProcessingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class IntentController {

    private final ProcessingService processingService;

    @PostMapping("/process")
    public ResponseEntity<ProcessingResponse> process(@Valid @RequestBody ProcessingRequest request) {
        return ResponseEntity.ok(processingService.process(request));
    }
}
