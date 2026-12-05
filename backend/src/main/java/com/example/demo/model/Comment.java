package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(length = 2000)
    private String text;

    private LocalDateTime dateCreated;
    private LocalDateTime dateModified;
    private boolean edited;
    private boolean removed;

    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    private User author;

    @ManyToOne(optional = false)
    @JoinColumn(name = "provider_id")
    private User provider;

    @ManyToOne
    @JoinColumn(name = "parent_id")
    @JsonIgnore
    private Comment parent;

    @JsonIgnore
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> replies = new ArrayList<>();

    public Comment(User author, User provider, Comment parent, String text) {
        this.author = author;
        this.provider = provider;
        this.parent = parent;
        this.text = text;
        this.dateCreated = LocalDateTime.now();
    }

    public Integer getParentId() {
        return parent != null ? parent.getId() : null;
    }

    @Override
    public String toString() {
        if (removed) return "[Komentaras pašalintas administratoriaus]";
        String date = dateCreated != null ? dateCreated.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "";
        return (author != null ? author.getUsername() : "?") + " (" + date + (edited ? ", redaguota" : "") + "): " + text;
    }
}
