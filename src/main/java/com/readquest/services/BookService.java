package com.readquest.services;

import com.readquest.dto.ApiDtos.BookDto;
import com.readquest.dto.ApiDtos.BookInput;
import com.readquest.entities.*;
import com.readquest.repositories.*;
import com.readquest.exceptions.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Year;
import java.util.*;

@Service
public class BookService {
    private static final Set<String> FORMS = Set.of("Novel", "Novella", "Short Story", "Short Story Collection", "Play", "Essay", "Treatise", "Diary", "Graphic Novel");
    private static final Set<String> MODES = Set.of("Prose", "Drama", "Poetry", "Sequential Art");
    private static final Set<String> CONTENTS = Set.of("Fiction", "Non-fiction");
    private final BookRepository books;
    private final AuthorRepository authors;
    private final ThemeRepository themes;
    private final ReadingRepository readings;

    public BookService(BookRepository books, AuthorRepository authors, ThemeRepository themes, ReadingRepository readings) {
        this.books = books; this.authors = authors; this.themes = themes; this.readings = readings;
    }
    @Transactional(readOnly = true)
    public List<BookDto> findAll() {
        return books.findAll().stream().sorted(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER)).map(this::dto).toList();
    }
    @Transactional(readOnly = true)
    public BookDto findById(Long id) { return dto(require(id)); }
    @Transactional
    public BookDto create(BookInput input) { return save(new Book(), input); }
    @Transactional
    public BookDto update(Long id, BookInput input) { return save(require(id), input); }
    private BookDto save(Book book, BookInput input) {
        String title = input.title() == null ? "" : input.title().trim();
        if (title.isEmpty()) throw ApiException.field("title", "Book title is required.");
        Integer year = input.publicationYear();
        if (year != null && (year == 0 || year > Year.now().getValue()))
            throw ApiException.field("publicationYear", "Publication year cannot be zero or in the future.");
        checkOption("form", input.form(), FORMS);
        checkOption("mode", input.mode(), MODES);
        checkOption("content", input.content(), CONTENTS);

        List<Long> authorIds = distinct(input.authorIds());
        List<Author> authorList = authors.findAllById(authorIds);
        if (authorList.size() != authorIds.size()) throw ApiException.field("authorIds", "All selected authors must exist.");
        List<Long> themeIds = distinct(input.themeIds());
        List<Theme> themeList = themes.findAllById(themeIds);
        if (themeList.size() != themeIds.size()) throw ApiException.field("themeIds", "All selected themes must exist.");

        book.setTitle(title);
        book.setPublicationYear(year);
        book.setForm(blankToNull(input.form()));
        book.setMode(blankToNull(input.mode()));
        book.setContent(blankToNull(input.content()));
        book.setAuthors(new HashSet<>(authorList));
        book.setThemes(new HashSet<>(themeList));
        return dto(books.save(book));
    }
    @Transactional
    public long delete(Long id) {
        Book book = require(id);
        long count = readings.countByBook_Id(id);
        readings.deleteAllForBook(id);
        books.delete(book);
        return count;
    }
    private Book require(Long id) { return books.findById(id).orElseThrow(() -> ApiException.notFound("Book", id)); }
    private BookDto dto(Book b) {
        List<Long> authorIds = b.getAuthors().stream().map(Author::getId).sorted().toList();
        List<Long> themeIds = b.getThemes().stream().map(Theme::getId).sorted().toList();
        return new BookDto(b.getId(), b.getTitle(), authorIds, b.getPublicationYear(), b.getForm(), b.getMode(), b.getContent(), themeIds);
    }
    private static void checkOption(String field, String value, Set<String> allowed) {
        if (value != null && !value.isBlank() && !allowed.contains(value))
            throw ApiException.field(field, "Choose a valid " + field + ".");
    }
    private static String blankToNull(String value) { return value == null || value.isBlank() ? null : value; }
    private static List<Long> distinct(List<Long> ids) { return ids == null ? List.of() : new ArrayList<>(new LinkedHashSet<>(ids)); }
}