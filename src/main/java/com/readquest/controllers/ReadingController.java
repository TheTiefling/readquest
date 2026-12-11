package com.readquest.controllers;

import com.readquest.dto.ApiDtos.ReadingDto;
import com.readquest.dto.ApiDtos.ReadingInput;
import com.readquest.services.ReadingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class ReadingController {
    private final ReadingService service;
    public ReadingController(ReadingService service) { this.service = service; }
    @GetMapping("/api/readings") public List<ReadingDto> findAll() { return service.findAll(); }
    @GetMapping("/api/books/{bookId}/readings") public List<ReadingDto> findForBook(@PathVariable Long bookId) { return service.findForBook(bookId); }
    @PostMapping("/api/books/{bookId}/readings") public ResponseEntity<ReadingDto> create(@PathVariable Long bookId, @Valid @RequestBody ReadingInput input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createForBook(bookId, input));
    }
    @PutMapping("/api/readings/{id}") public ReadingDto update(@PathVariable Long id, @Valid @RequestBody ReadingInput input) { return service.update(id, input); }
    @DeleteMapping("/api/readings/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}