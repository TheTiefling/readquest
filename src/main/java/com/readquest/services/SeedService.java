package com.readquest.services;

import com.readquest.dto.ApiDtos.*;
import com.readquest.entities.*;
import com.readquest.repositories.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;
import java.io.InputStream;
import java.util.*;

@Service
public class SeedService {
    private final JsonMapper json;
    private final CountryRepository countries;
    private final ThemeRepository themes;
    private final AuthorRepository authors;
    private final BookRepository books;
    private final ReadingRepository readings;

    public SeedService(JsonMapper json, CountryRepository countries, ThemeRepository themes,
                       AuthorRepository authors, BookRepository books, ReadingRepository readings) {
        this.json = json; this.countries = countries; this.themes = themes;
        this.authors = authors; this.books = books; this.readings = readings;
    }

    @Transactional
    public void seedIfEmpty() {
        long total = countries.count() + themes.count() + authors.count() + books.count() + readings.count();
        if (total == 0) importSeed();
    }

    @Transactional
    public Map<String, Long> reset() {
        readings.deleteAllInBatch();
        books.deleteAll();
        books.flush();
        authors.deleteAllInBatch();
        themes.deleteAllInBatch();
        countries.deleteAllInBatch();
        importSeed();
        return Map.of("countries", countries.count(), "authors", authors.count(), "themes", themes.count(),
                      "books", books.count(), "readings", readings.count());
    }

    private void importSeed() {
        try (InputStream input = new ClassPathResource("static/data/seed.json").getInputStream()) {
            SeedData seed = json.readValue(input, SeedData.class);
            Map<Long, Country> countryMap = new HashMap<>();
            for (SeedCountry old : seed.countries()) {
                Country item = new Country(); item.setName(old.name());
                countryMap.put(old.id(), countries.saveAndFlush(item));
            }
            Map<Long, Theme> themeMap = new HashMap<>();
            for (SeedTheme old : seed.themes()) {
                Theme item = new Theme(); item.setName(old.name()); item.setNormalizedName(AuthorService.normalize(old.name()));
                themeMap.put(old.id(), themes.saveAndFlush(item));
            }
            Map<Long, Author> authorMap = new HashMap<>();
            for (SeedAuthor old : seed.authors()) {
                Author item = new Author(); item.setName(old.name()); item.setNormalizedName(AuthorService.normalize(old.name()));
                item.setBirthDate(old.birthDate()); item.setDeathDate(old.deathDate());
                item.setCountry(old.countryId() == null ? null : required(countryMap, old.countryId(), "country"));
                authorMap.put(old.id(), authors.saveAndFlush(item));
            }
            Map<Long, Book> bookMap = new HashMap<>();
            for (SeedBook old : seed.books()) {
                Book item = new Book(); item.setTitle(old.title()); item.setPublicationYear(old.publicationYear());
                item.setForm(old.form()); item.setMode(old.mode()); item.setContent(old.content());
                Set<Author> linkedAuthors = new HashSet<>();
                if (old.authorIds() != null) for (Long id : old.authorIds()) linkedAuthors.add(required(authorMap, id, "author"));
                Set<Theme> linkedThemes = new HashSet<>();
                if (old.themeIds() != null) for (Long id : old.themeIds()) linkedThemes.add(required(themeMap, id, "theme"));
                item.setAuthors(linkedAuthors); item.setThemes(linkedThemes);
                bookMap.put(old.id(), books.saveAndFlush(item));
            }
            for (SeedReading old : seed.readings()) {
                Reading item = new Reading(); item.setBook(required(bookMap, old.bookId(), "book"));
                item.setStatus(old.status()); item.setYearRead(old.yearRead()); item.setGrade(old.grade());
                item.setRecommendedBy(old.recommendedBy()); item.setPriority(old.priority()); item.setNotes(old.notes());
                readings.save(item);
            }
            readings.flush();
        } catch (Exception ex) {
            throw new IllegalStateException("Could not import src/main/resources/static/data/seed.json", ex);
        }
    }

    private static <T> T required(Map<Long, T> values, Long oldId, String kind) {
        T value = values.get(oldId);
        if (value == null) throw new IllegalStateException("Seed references an unknown " + kind + " ID: " + oldId);
        return value;
    }
}