package com.readquest.controllers;

import com.readquest.dto.ApiDtos.BookDto;
import com.readquest.dto.ApiDtos.BookInput;
import com.readquest.services.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService service;
    public BookController(BookService service) { this.service = service; }
    @GetMapping public List<BookDto> findAll() { return service.findAll(); }
    @GetMapping("/{id}") public BookDto find(@PathVariable Long id) { return service.findById(id); }
    @PostMapping public ResponseEntity<BookDto> create(@Valid @RequestBody BookInput input) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(input)); }
    @PutMapping("/{id}") public BookDto update(@PathVariable Long id, @Valid @RequestBody BookInput input) { return service.update(id, input); }
    @DeleteMapping("/{id}") public Map<String, Long> delete(@PathVariable Long id) { return Map.of("deletedReadings", service.delete(id)); }
}