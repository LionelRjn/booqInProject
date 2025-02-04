package fr.uge.booqin.hibernate.entity.book;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "Categories")
public class Category {
    @Id
    @GeneratedValue
    private Long id;
    @Column(nullable = false, unique = true)
    private String category;

    public Category() {

    }

    public Category(String category) {
        this.category = Objects.requireNonNull(category);
    }
}
