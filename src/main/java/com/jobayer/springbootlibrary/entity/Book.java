package com.jobayer.springbootlibrary.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "book")
@Data
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "author", nullable = false)
    private String author;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "copies", nullable = false)
    private int copies;

    @Column(name = "copies_available", nullable = false)
    private int copiesAvailable;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "img", columnDefinition = "text")
    private String img;

    /** Optimistic locking: two concurrent checkouts of the last copy cannot both succeed. */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
