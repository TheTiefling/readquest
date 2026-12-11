package com.readquest.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "themes", uniqueConstraints = @UniqueConstraint(name = "uk_theme_normalized_name", columnNames = "normalized_name"))
@Getter @Setter @NoArgsConstructor
public class Theme {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(name = "normalized_name", nullable = false)
    private String normalizedName;
}