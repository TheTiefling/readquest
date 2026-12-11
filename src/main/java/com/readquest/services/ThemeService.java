package com.readquest.services;

import com.readquest.dto.ApiDtos.ThemeDto;
import com.readquest.dto.ApiDtos.ThemeInput;
import com.readquest.entities.Theme;
import com.readquest.repositories.ThemeRepository;
import com.readquest.exceptions.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ThemeService {
    private final ThemeRepository themes;
    public ThemeService(ThemeRepository themes) { this.themes = themes; }
    @Transactional(readOnly = true)
    public List<ThemeDto> findAll() { return themes.findAll().stream().sorted((a,b) -> a.getName().compareToIgnoreCase(b.getName())).map(t -> new ThemeDto(t.getId(), t.getName())).toList(); }
    @Transactional
    public ThemeDto create(ThemeInput input) {
        String name = input.name() == null ? "" : input.name().trim();
        if (name.isEmpty()) throw ApiException.field("name", "Theme name is required.");
        String normalized = AuthorService.normalize(name);
        if (themes.existsByNormalizedName(normalized)) throw ApiException.conflict("A theme with this name already exists.");
        Theme theme = new Theme(); theme.setName(name); theme.setNormalizedName(normalized);
        theme = themes.save(theme);
        return new ThemeDto(theme.getId(), theme.getName());
    }
}