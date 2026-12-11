package com.readquest.services;

import com.readquest.dto.ApiDtos.CountryDto;
import com.readquest.entities.Country;
import com.readquest.repositories.CountryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CountryService {
    private final CountryRepository countries;
    public CountryService(CountryRepository countries) { this.countries = countries; }
    @Transactional(readOnly = true)
    public List<CountryDto> findAll() { return countries.findAll().stream().sorted((a,b) -> a.getName().compareToIgnoreCase(b.getName())).map(c -> new CountryDto(c.getId(), c.getName())).toList(); }
}