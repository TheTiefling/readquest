package com.readquest.controllers;

import com.readquest.services.SeedService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/reset")
public class ResetController {
    private final SeedService service;
    public ResetController(SeedService service) { this.service = service; }
    @PostMapping public Map<String, Long> reset() { return service.reset(); }
}