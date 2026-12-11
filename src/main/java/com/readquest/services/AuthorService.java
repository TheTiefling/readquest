package com.readquest.services;

import com.readquest.dto.ApiDtos.AuthorDto;
import com.readquest.dto.ApiDtos.AuthorInput;
import com.readquest.entities.*;
import com.readquest.repositories.*;
import com.readquest.exceptions.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class AuthorService {
    private final AuthorRepository authors;
    private final CountryRepository countries;
    private final BookRepository books;

    public AuthorService(AuthorRepository authors, CountryRepository countries, BookRepository books) {
        this.authors = authors; this.countries = countries; this.books = books;
    }
    @Transactional(readOnly = true)
    public List<AuthorDto> findAll() {
        return authors.findAll().stream().sorted((a,b) -> a.getName().compareToIgnoreCase(b.getName())).map(this::dto).toList();
    }
    @Transactional(readOnly = true)
    public AuthorDto findById(Long id) { return dto(require(id)); }
    @Transactional
    public AuthorDto create(AuthorInput input) { return save(new Author(), input); }
    @Transactional
    public AuthorDto update(Long id, AuthorInput input) { return save(require(id), input); }
    private AuthorDto save(Author author, AuthorInput input) {
        String name = input.name() == null ? "" : input.name().trim();
        if (name.isEmpty()) throw ApiException.field("name", "Author name is required.");
        String normalized = normalize(name);
        boolean duplicate = author.getId() == null ? authors.existsByNormalizedName(normalized)
            : authors.existsByNormalizedNameAndIdNot(normalized, author.getId());
        if (duplicate) throw ApiException.conflict("An author with this name already exists.");
        if (input.birthDate() != null && input.birthDate().isAfter(LocalDate.now()))
            throw ApiException.field("birthDate", "Birth date cannot be in the future.");
        if (input.deathDate() != null && input.deathDate().isAfter(LocalDate.now()))
            throw ApiException.field("deathDate", "Death date cannot be in the future.");
        if (input.birthDate() != null && input.deathDate() != null && !input.deathDate().isAfter(input.birthDate()))
            throw ApiException.field("deathDate", "Death date must be after birth date.");
        author.setName(name);
        author.setNormalizedName(normalized);
        author.setBirthDate(input.birthDate());
        author.setDeathDate(input.deathDate());
        if (input.countryId() == null) author.setCountry(null);
        else author.setCountry(countries.findById(input.countryId())
            .orElseThrow(() -> ApiException.field("countryId", "Choose an existing country.")));
        return dto(authors.save(author));
    }
    @Transactional
    public void delete(Long id) {
        Author author = require(id);
        List<String> linked = books.findAllByAuthors_Id(id).stream().map(Book::getTitle).sorted().toList();
        if (!linked.isEmpty()) {
            throw new ApiException(org.springframework.http.HttpStatus.CONFLICT,
                "This author is linked to one or more books and cannot be deleted.", java.util.Map.of(), linked);
        }
        authors.delete(author);
    }
    private Author require(Long id) { return authors.findById(id).orElseThrow(() -> ApiException.notFound("Author", id)); }
    private AuthorDto dto(Author a) {
        return new AuthorDto(a.getId(), a.getName(), a.getCountry() == null ? null : a.getCountry().getId(), a.getBirthDate(), a.getDeathDate());
    }
    static String normalize(String value) { return value.trim().toLowerCase(Locale.ROOT); }
}