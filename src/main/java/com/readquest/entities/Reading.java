package com.readquest.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "readings")
@Getter @Setter @NoArgsConstructor
public class Reading {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;
    @Column(nullable = false)
    private String status;
    private Integer yearRead;
    @Column(precision = 4, scale = 2)
    private BigDecimal grade;
    @Lob
    private String recommendedBy;
    private String priority;
    @Lob
    private String notes;
}