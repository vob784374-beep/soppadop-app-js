package com.contentapp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tags")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 100)
    private String slug;

    @Column(length = 255)
    private String description;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private TagStatus status = TagStatus.DRAFT;

    @ManyToMany
    @JoinTable(
        name = "content_tags",
        joinColumns = @JoinColumn(name = "tag_id"),
        inverseJoinColumns = @JoinColumn(name = "content_id")
    )
    @Builder.Default
    private Set<Content> contents = new HashSet<>();

    public enum TagStatus {
        DRAFT,
        PUBLISHED,
        ARCHIVED
    }
}