package com.readquest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ApiDtos {
    private ApiDtos() {}

    public record AuthorInput(
        @NotBlank(message = "Author name is required.") String name,
        Long countryId,
        @PastOrPresent(message = "Birth date cannot be in the future.") LocalDate birthDate,
        LocalDate deathDate
    ) {}
    public record AuthorDto(Long id, String name, Long countryId, LocalDate birthDate, LocalDate deathDate) {}

    public record BookInput(
        @NotBlank(message = "Book title is required.") String title,
        List<Long> authorIds,
        Integer publicationYear,
        String form,
        String mode,
        String content,
        List<Long> themeIds
    ) {}
    public record BookDto(Long id, String title, List<Long> authorIds, Integer publicationYear,
                          String form, String mode, String content, List<Long> themeIds) {}

    public record ReadingInput(Long bookId, @NotBlank(message = "Reading status is required.") String status,
                               Integer yearRead, BigDecimal grade, String recommendedBy,
                               String priority, String notes) {}
    public record ReadingDto(Long id, Long bookId, String status, Integer yearRead,
                             BigDecimal grade, String recommendedBy, String priority, String notes) {}

    public record ThemeInput(@NotBlank(message = "Theme name is required.") String name) {}
    public record ThemeDto(Long id, String name) {}
    public record CountryDto(Long id, String name) {}

    public record SeedData(List<SeedCountry> countries, List<SeedAuthor> authors,
                           List<SeedTheme> themes, List<SeedBook> books, List<SeedReading> readings) {}
    public record SeedCountry(Long id, String name) {}
    public record SeedAuthor(Long id, String name, Long countryId, LocalDate birthDate, LocalDate deathDate) {}
    public record SeedTheme(Long id, String name) {}
    public record SeedBook(Long id, String title, List<Long> authorIds, Integer publicationYear,
                           String form, String mode, String content, List<Long> themeIds) {}
    public record SeedReading(Long id, Long bookId, String status, Integer yearRead,
                              BigDecimal grade, String recommendedBy, String priority, String notes) {}
}