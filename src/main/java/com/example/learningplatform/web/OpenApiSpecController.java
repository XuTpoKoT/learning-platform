package com.example.learningplatform.web;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OpenApiSpecController {

    @GetMapping(value = "/openapi/learning-platform.yaml", produces = "application/yaml")
    public ResponseEntity<Resource> spec() {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/yaml"))
                .cacheControl(CacheControl.noCache())
                .body(new ClassPathResource("static/openapi/learning-platform.yaml"));
    }
}
