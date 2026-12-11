package com.readquest.repositories;

import com.readquest.entities.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findAllByAuthors_Id(Long authorId);
}