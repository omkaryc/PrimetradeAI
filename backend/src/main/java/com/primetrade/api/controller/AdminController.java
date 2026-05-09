package com.primetrade.api.controller;

import com.primetrade.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {
    private final UserRepository userRepository;

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return Map.of("totalUsers", userRepository.count(), "message", "Only ADMIN role can access this endpoint");
    }
}
