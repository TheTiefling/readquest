package com.readquest.controllers;

import com.readquest.dto.ApiDtos.AuthorDto;
import com.readquest.dto.ApiDtos.AuthorInput;
import com.readquest.services.AuthorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {
    private final AuthorService service;
    public AuthorController(AuthorService service) { this.service = service; }
    @GetMapping public List<AuthorDto> findAll() { return service.findAll(); }
    @GetMapping("/{id}") public AuthorDto find(@PathVariable Long id) { return service.findById(id); }
    @PostMapping public ResponseEntity<AuthorDto> create(@Valid @RequestBody AuthorInput input) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(input)); }
    @PutMapping("/{id}") public AuthorDto update(@PathVariable Long id, @Valid @RequestBody AuthorInput input) { return service.update(id, input); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}