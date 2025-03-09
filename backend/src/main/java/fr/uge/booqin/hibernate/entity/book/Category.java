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
@Entity
@Table(name = "Categories")
@Getter
@Setter
@NoArgsConstructor
public class Category {
    /// Minimum category name length allowed.
    public static final int MIN_CATEGORY_NAME_LENGTH = 3;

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
}
