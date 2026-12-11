package com.readquest.repositories;

import com.readquest.entities.Reading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ReadingRepository extends JpaRepository<Reading, Long> {
    List<Reading> findAllByBook_IdOrderByIdAsc(Long bookId);
    long countByBook_Id(Long bookId);
    @Modifying
    @Query("delete from Reading r where r.book.id = :bookId")
    int deleteAllForBook(@Param("bookId") Long bookId);
}