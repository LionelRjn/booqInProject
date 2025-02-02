package fr.uge.jee.hibernate.entity.book;

import javax.persistence.*;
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
