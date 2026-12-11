package com.readquest.controllers;

import com.readquest.dto.ApiDtos.CountryDto;
import com.readquest.services.CountryService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/countries")
public class CountryController {
    private final CountryService service;
    public CountryController(CountryService service) { this.service = service; }
    @GetMapping public List<CountryDto> findAll() { return service.findAll(); }
}