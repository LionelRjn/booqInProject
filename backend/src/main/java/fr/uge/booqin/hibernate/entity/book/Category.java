package fr.uge.booqin.hibernate.entity.book;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;
import java.util.Set;

import static fr.uge.booqin.hibernate.entity.book.Book.MAX_CATEGORY_NAME_LENGTH;

@Entity
@Table(name = "Categories")
@Getter
@Setter
@NoArgsConstructor
public class Category {
    @Id
    @GeneratedValue
    private Long id;
    @Column(length = MAX_CATEGORY_NAME_LENGTH, unique = true)
    private String name;
    @ManyToMany(mappedBy = "categories")
    private Set<Book> books;

    public Category(String name) {
        this.name = Objects.requireNonNull(name);
    }


}
