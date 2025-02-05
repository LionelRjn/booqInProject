package fr.uge.booqin.hibernate.entity.book;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "Categories")
@Getter
@Setter
@NoArgsConstructor
public class Category {
    @Id
    @GeneratedValue
    private Long id;
    @Column(nullable = false, unique = true)
    private String category;
    @ManyToMany
    private Set<Book> books;

    public Category(String category) {
        this.category = Objects.requireNonNull(category);
    }
}
