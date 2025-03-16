package fr.uge.booqin.hibernate.entity.book;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/// Represents a category of books in the database.
///
/// ## Table Mapping
/// - **Table Name**: `Categories`
/// - **Primary Key**: `id` (auto-generated)
///
/// ### Fields
/// - `id` *(Long, primary key, auto-generated)*: The unique identifier of the category.
/// - `name` *(String, required, max 100 chars, unique)*: The name of the category.
/// - `books` *(Set<Book>)*: The set of books associated with this category.
/// - `version`: The version field for optimistic locking.
@Entity
@Table(name = "Categories")
@Getter
@Setter
@NoArgsConstructor
public class Category {
    /// Minimum category name length allowed.
    public static final int MIN_CATEGORY_NAME_LENGTH = 2;

    /// Maximum category name length allowed.
    public static final int MAX_CATEGORY_NAME_LENGTH = 100;

    @Id
    @GeneratedValue
    private Long id;

    @Column(length = MAX_CATEGORY_NAME_LENGTH, unique = true)
    private String name;

    @ManyToMany(mappedBy = "categories")
    private Set<Book> books = new HashSet<>();

    @Version
    private Long version;

    /// Creates a new `Category` instance with the given name trimmed and in upper case.
    ///
    /// @param name The name of the category.
    /// @throws NullPointerException if `name` is `null`.
    public Category(String name) {
        this.name = Objects.requireNonNull(name).trim().toUpperCase();
    }

    /// Determines equality based on the `id` field.
    ///
    /// @param o The object to compare.
    /// @return `true` if the objects are equal, otherwise `false`.
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Category category)) {
            return false;
        }
        if (id == null) {
            return false;
        }
        return id.equals(category.id);
    }

    /// Computes the hash code based on the `id` field.
    ///
    /// @return The hash code of the book.
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : super.hashCode();
    }
}
