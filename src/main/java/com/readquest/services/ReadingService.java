package com.readquest.services;

import com.readquest.dto.ApiDtos.ReadingDto;
import com.readquest.dto.ApiDtos.ReadingInput;
import com.readquest.entities.*;
import com.readquest.repositories.*;
import com.readquest.exceptions.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Year;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
public class ReadingService {
    private static final Set<String> STATUSES = Set.of("Want to read", "Reading", "Paused", "Read", "Abandoned");
    private static final Set<String> PRIORITIES = Set.of("Low", "Medium", "High");
    private final ReadingRepository readings;
    private final BookRepository books;
    public ReadingService(ReadingRepository readings, BookRepository books) { this.readings = readings; this.books = books; }

    @Transactional(readOnly = true)
    public List<ReadingDto> findAll() {
        return readings.findAll().stream()
            .sorted(Comparator.<Reading, Integer>comparing(Reading::getYearRead, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(Reading::getId))
            .map(this::dto).toList();
    }
    @Transactional(readOnly = true)
    public List<ReadingDto> findForBook(Long bookId) {
        if (!books.existsById(bookId)) throw ApiException.notFound("Book", bookId);
        return readings.findAllByBook_IdOrderByIdAsc(bookId).stream().map(this::dto).toList();
    }
    @Transactional
    public ReadingDto createForBook(Long bookId, ReadingInput input) {
        Book book = books.findById(bookId).orElseThrow(() -> ApiException.notFound("Book", bookId));
        validate(input, book);
        Reading reading = new Reading();
        apply(reading, book, input);
        return dto(readings.save(reading));
    }
    @Transactional
    public ReadingDto update(Long id, ReadingInput input) {
        Reading reading = readings.findById(id).orElseThrow(() -> ApiException.notFound("Reading", id));
        if (input.bookId() == null) throw ApiException.field("bookId", "Book is required.");
        Book book = books.findById(input.bookId()).orElseThrow(() -> ApiException.field("bookId", "Choose an existing book."));
        validate(input, book);
        apply(reading, book, input);
        return dto(readings.save(reading));
    }
    @Transactional
    public void delete(Long id) {
        Reading reading = readings.findById(id).orElseThrow(() -> ApiException.notFound("Reading", id));
        readings.delete(reading);
    }
    private void validate(ReadingInput input, Book book) {
        String status = input.status();
        if (status == null || !STATUSES.contains(status)) throw ApiException.field("status", "Choose a valid reading status.");
        Integer year = input.yearRead();
        boolean yearAllowed = "Read".equals(status) || "Abandoned".equals(status);
        if ("Read".equals(status) && year == null) throw ApiException.field("yearRead", "Year is required when status is Read.");
        if (year != null && !yearAllowed) throw ApiException.field("yearRead", "Year is only allowed for Read or Abandoned.");
        if (year != null && year > Year.now().getValue()) throw ApiException.field("yearRead", "Reading year cannot be in the future.");
        if (year != null && book.getPublicationYear() != null && year < book.getPublicationYear())
            throw ApiException.field("yearRead", "Reading year cannot be before publication year.");
        BigDecimal grade = input.grade();
        if (grade != null) {
            if (!yearAllowed) throw ApiException.field("grade", "A grade is only allowed for Read or Abandoned.");
            if (grade.compareTo(BigDecimal.ZERO) < 0 || grade.compareTo(BigDecimal.TEN) > 0 ||
                grade.remainder(new BigDecimal("0.5")).compareTo(BigDecimal.ZERO) != 0)
                throw ApiException.field("grade", "Grade must be from 0 to 10 in increments of 0.5.");
        }
        String priority = input.priority();
        if (priority != null && !priority.isBlank()) {
            if (!PRIORITIES.contains(priority)) throw ApiException.field("priority", "Choose Low, Medium or High.");
            if (!"Want to read".equals(status)) throw ApiException.field("priority", "Priority is only allowed for Want to read.");
        }
    }
    private void apply(Reading reading, Book book, ReadingInput input) {
        reading.setBook(book);
        reading.setStatus(input.status());
        reading.setYearRead(input.yearRead());
        reading.setGrade(input.grade());
        reading.setRecommendedBy(blankToNull(input.recommendedBy()));
        reading.setPriority("Want to read".equals(input.status()) ? blankToNull(input.priority()) : null);
        reading.setNotes(blankToNull(input.notes()));
    }
    private ReadingDto dto(Reading r) {
        return new ReadingDto(r.getId(), r.getBook().getId(), r.getStatus(), r.getYearRead(), r.getGrade(),
            r.getRecommendedBy(), r.getPriority(), r.getNotes());
    }
    private static String blankToNull(String value) { return value == null || value.isBlank() ? null : value; }
}