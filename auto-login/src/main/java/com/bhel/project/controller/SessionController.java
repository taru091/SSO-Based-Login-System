package com.bhel.project.controller;

import com.bhel.project.dto.SessionLogRequest;
import com.bhel.project.service.EmailService;
import jakarta.validation.Valid;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Accepts logout/session summary payloads from the browser.
 */
@RestController
@RequestMapping("/session")
public class SessionController {

    private final EmailService emailService;

    public SessionController(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Normalizes the visited-page list before optionally emailing the activity report.
     */
    @PostMapping("/log")
    public ResponseEntity<Map<String, Object>> logSession(@Valid @RequestBody SessionLogRequest request) {
        request.setPagesVisited(normalizePages(request.getPagesVisited()));
        boolean emailSent = emailService.sendActivityReport(request);

        return ResponseEntity.ok(Map.of(
                "message", "Session activity recorded",
                "emailSent", emailSent,
                "pagesVisited", request.getPagesVisited()
        ));
    }

    /**
     * Removes duplicates while preserving the user's navigation order.
     */
    private List<String> normalizePages(List<String> pagesVisited) {
        if (pagesVisited == null || pagesVisited.isEmpty()) {
            return List.of("Dashboard");
        }

        return List.copyOf(new LinkedHashSet<>(pagesVisited));
    }
}
