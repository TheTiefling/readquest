package com.readquest;

import com.readquest.dto.ApiDtos.*;
import com.readquest.entities.*;
import com.readquest.repositories.*;
import com.readquest.services.*;
import com.readquest.exceptions.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.test.web.servlet.client.RestTestClient;
import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:readquest-tests;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureRestTestClient
class ReadQuestIntegrationTests {
    @Autowired CountryRepository countries;
    @Autowired ThemeRepository themes;
    @Autowired AuthorRepository authors;
    @Autowired BookRepository books;
    @Autowired ReadingRepository readings;
    @Autowired AuthorService authorService;
    @Autowired ThemeService themeService;
    @Autowired BookService bookService;
    @Autowired ReadingService readingService;
    @Autowired SeedService seedService;
    @Autowired RestTestClient http;

    @Test
    void seedMustImportAllFiveCollections() {
        assertEquals(27, countries.count());
        assertEquals(101, authors.count());
        assertEquals(135, themes.count());
        assertEquals(143, books.count());
        assertEquals(143, readings.count());
    }

    @Test
    void requiredGetEndpointsMustRespondOverHttp() {
        http.get().uri("/api/countries").exchange().expectStatus().isOk();
        http.get().uri("/api/authors").exchange().expectStatus().isOk();
        http.get().uri("/api/books").exchange().expectStatus().isOk();
        http.get().uri("/api/themes").exchange().expectStatus().isOk();
        http.get().uri("/api/readings").exchange().expectStatus().isOk();
    }

    @Test
    void duplicateAuthorIsAConflictAndInvalidAuthorHasFieldErrors() {
        String existingName = authors.findAll().get(0).getName();
        http.post().uri("/api/authors")
            .body(new AuthorInput(existingName.toUpperCase(), null, null, null))
            .exchange().expectStatus().isEqualTo(409);
        http.post().uri("/api/authors")
            .body(new AuthorInput("   ", null, null, null))
            .exchange().expectStatus().isBadRequest()
            .expectBody().jsonPath("$.message").isEqualTo("Validation failed")
            .jsonPath("$.errors[0].field").isEqualTo("name");
    }

    @Test
    void linkedAuthorCannotBeDeletedAndReturnsLinkedBookTitles() {
        BookDto book = bookService.findAll().stream().filter(item -> !item.authorIds().isEmpty()).findFirst().orElseThrow();
        Long authorId = book.authorIds().get(0);
        http.delete().uri("/api/authors/{id}", authorId).exchange()
            .expectStatus().isEqualTo(409)
            .expectBody().jsonPath("$.linkedBooks").isArray();
    }

    @Test
    void authorPostGetPutDeleteMustWork() {
        String name = "API author " + UUID.randomUUID();
        AuthorDto created = http.post().uri("/api/authors")
            .body(new AuthorInput(name, null, null, null))
            .exchange().expectStatus().isCreated()
            .expectBody(AuthorDto.class).returnResult().getResponseBody();
        assertNotNull(created);
        http.get().uri("/api/authors/{id}", created.id()).exchange()
            .expectStatus().isOk().expectBody().jsonPath("$.name").isEqualTo(name);
        http.put().uri("/api/authors/{id}", created.id())
            .body(new AuthorInput(name + " Updated", null, null, null))
            .exchange().expectStatus().isOk();
        http.delete().uri("/api/authors/{id}", created.id()).exchange().expectStatus().isNoContent();
    }

    @Test
    void themePostMustCreateAndDuplicateMustConflict() {
        String name = "API theme " + UUID.randomUUID();
        ThemeDto created = http.post().uri("/api/themes").body(new ThemeInput(name))
            .exchange().expectStatus().isCreated()
            .expectBody(ThemeDto.class).returnResult().getResponseBody();
        assertNotNull(created);
        http.post().uri("/api/themes").body(new ThemeInput(name.toUpperCase())).exchange().expectStatus().isEqualTo(409);
        themes.deleteById(created.id());
    }

    @Test
    void readStatusRequiresYear() {
        Long bookId = books.findAll().get(0).getId();
        ApiException error = assertThrows(ApiException.class, () ->
            readingService.createForBook(bookId, new ReadingInput(bookId, "Read", null, null, null, null, null)));
        assertEquals(400, error.getStatus().value());
        assertTrue(error.getErrors().containsKey("yearRead"));
    }

    @Test
    void bookPublicationYearAndReadingGradeRulesAreValidatedOnServer() {
        Long bookId = books.findAll().get(0).getId();
        ApiException invalidGrade = assertThrows(ApiException.class, () ->
            readingService.createForBook(bookId, new ReadingInput(bookId, "Read", Year.now().getValue(),
                new BigDecimal("8.2"), null, null, null)));
        assertTrue(invalidGrade.getErrors().containsKey("grade"));
        ApiException futurePublication = assertThrows(ApiException.class, () ->
            bookService.create(new BookInput("Future publication " + UUID.randomUUID(), List.of(),
                Year.now().getValue() + 1, null, null, null, List.of())));
        assertTrue(futurePublication.getErrors().containsKey("publicationYear"));
    }

    @Test
    void bookAndReadingEndpointsMustCreateUpdateListAndDelete() {
        BookDto book = http.post().uri("/api/books")
            .body(new BookInput("HTTP Book " + UUID.randomUUID(), List.of(), null, null, null, null, List.of()))
            .exchange().expectStatus().isCreated()
            .expectBody(BookDto.class).returnResult().getResponseBody();
        assertNotNull(book);
        ReadingDto reading = http.post().uri("/api/books/{id}/readings", book.id())
            .body(new ReadingInput(book.id(), "Read", Year.now().getValue(), new BigDecimal("8.5"), "API test", null, "API notes"))
            .exchange().expectStatus().isCreated()
            .expectBody(ReadingDto.class).returnResult().getResponseBody();
        assertNotNull(reading);
        http.get().uri("/api/books/{id}", book.id()).exchange().expectStatus().isOk();
        http.put().uri("/api/books/{id}", book.id())
            .body(new BookInput(book.title() + " Updated", List.of(), null, null, null, null, List.of()))
            .exchange().expectStatus().isOk();
        http.get().uri("/api/books/{id}/readings", book.id()).exchange().expectStatus().isOk();
        http.put().uri("/api/readings/{id}", reading.id())
            .body(new ReadingInput(book.id(), "Abandoned", null, new BigDecimal("7.0"), "API test", null, "Updated notes"))
            .exchange().expectStatus().isOk();
        ReadingDto secondReading = http.post().uri("/api/books/{id}/readings", book.id())
            .body(new ReadingInput(book.id(), "Reading", null, null, "Keep this note", null, "Second record"))
            .exchange().expectStatus().isCreated()
            .expectBody(ReadingDto.class).returnResult().getResponseBody();
        assertNotNull(secondReading);
        http.delete().uri("/api/readings/{id}", secondReading.id()).exchange().expectStatus().isNoContent();
        http.delete().uri("/api/books/{id}", book.id()).exchange().expectStatus().isOk()
            .expectBody().jsonPath("$.deletedReadings").isEqualTo(1);
        assertFalse(books.existsById(book.id()));
    }

    @Test
    void resetRestoresSeedCounts() {
        http.post().uri("/api/reset").exchange().expectStatus().isOk()
            .expectBody().jsonPath("$.countries").isEqualTo(27)
            .jsonPath("$.authors").isEqualTo(101)
            .jsonPath("$.themes").isEqualTo(135)
            .jsonPath("$.books").isEqualTo(143)
            .jsonPath("$.readings").isEqualTo(143);
    }
}