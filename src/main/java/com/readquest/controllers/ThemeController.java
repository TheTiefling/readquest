package com.readquest.controllers;

import com.readquest.dto.ApiDtos.ThemeDto;
import com.readquest.dto.ApiDtos.ThemeInput;
import com.readquest.services.ThemeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/themes")
public class ThemeController {
    private final ThemeService service;
    public ThemeController(ThemeService service) { this.service = service; }
    @GetMapping public List<ThemeDto> findAll() { return service.findAll(); }
    @PostMapping public ResponseEntity<ThemeDto> create(@Valid @RequestBody ThemeInput input) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(input)); }
}