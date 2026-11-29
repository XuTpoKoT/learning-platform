package com.example.learningplatform.web;

import com.example.learningplatform.api.model.LazyDemoResponse;
import com.example.learningplatform.service.LazyLoadingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo/lazy")
@RequiredArgsConstructor
public class LazyDemoController {

    private final LazyLoadingService lazyLoadingService;

    @GetMapping("/{courseId}/inside")
    public LazyDemoResponse insideTransaction(@PathVariable Long courseId) {
        return new LazyDemoResponse(
                "inside-transaction",
                lazyLoadingService.moduleTitlesInsideTransaction(courseId)
        );
    }

    @GetMapping("/{courseId}/outside")
    public LazyDemoResponse outsideTransaction(@PathVariable Long courseId) {
        return new LazyDemoResponse(
                "outside-transaction",
                lazyLoadingService.moduleTitlesOutsideTransaction(courseId)
        );
    }

    @GetMapping("/{courseId}/entity-graph")
    public LazyDemoResponse entityGraph(@PathVariable Long courseId) {
        return new LazyDemoResponse(
                "entity-graph",
                lazyLoadingService.moduleTitlesWithEntityGraph(courseId)
        );
    }
}
