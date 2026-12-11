package com.readquest.repositories;

import com.readquest.entities.Theme;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ThemeRepository extends JpaRepository<Theme, Long> {
    boolean existsByNormalizedName(String normalizedName);
    Optional<Theme> findByNormalizedName(String normalizedName);
}