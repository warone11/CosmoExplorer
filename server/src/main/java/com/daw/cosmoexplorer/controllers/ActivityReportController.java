package com.daw.cosmoexplorer.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.repositories.UserRepository;
import com.daw.cosmoexplorer.services.ActivitySummaryService;

@RestController
@RequestMapping("/api/reports")
public class ActivityReportController {

    private final ActivitySummaryService summaryService;
    private final UserRepository userRepository;

    public ActivityReportController(ActivitySummaryService summaryService, UserRepository userRepository) {
        this.summaryService = summaryService;
        this.userRepository = userRepository;
    }

    @PostMapping("/summary/send")
    public ResponseEntity<String> sendMySummary(
            @RequestParam(defaultValue = "7") int days,
            Authentication authentication
    ) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        summaryService.sendSummaryForUser(user, days);
        return ResponseEntity.ok("Resumen enviado a tu correo (" + user.email + ").");
    }
}
